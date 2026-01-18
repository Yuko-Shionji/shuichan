import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import DataLoader, Dataset, TensorDataset
import numpy as np
import pandas as pd
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score, roc_auc_score
import os
import time
from loguru import logger

class DiseasePredictionDataset(Dataset):
    """病害预测数据集类"""
    def __init__(self, data, labels, seq_length=7):
        """
        Args:
            data: 输入特征数据 (numpy array)
            labels: 标签数据 (numpy array)
            seq_length: 时间序列长度
        """
        self.data = data
        self.labels = labels
        self.seq_length = seq_length
        
    def __len__(self):
        return len(self.data) - self.seq_length + 1
    
    def __getitem__(self, idx):
        # 获取时间序列数据
        seq_data = self.data[idx:idx+self.seq_length]
        seq_label = self.labels[idx+self.seq_length-1]  # 使用序列最后一个时间点的标签
        
        return torch.tensor(seq_data, dtype=torch.float32), torch.tensor(seq_label, dtype=torch.float32)

class LSTMDiseasePredictor(nn.Module):
    """LSTM病害预测模型"""
    def __init__(self, input_size, hidden_size, num_layers, output_size, dropout=0.3):
        super(LSTMDiseasePredictor, self).__init__()
        
        # LSTM层
        self.lstm = nn.LSTM(
            input_size=input_size,
            hidden_size=hidden_size,
            num_layers=num_layers,
            batch_first=True,
            dropout=dropout if num_layers > 1 else 0
        )
        
        # 全连接层
        self.fc1 = nn.Linear(hidden_size, hidden_size // 2)
        self.relu = nn.ReLU()
        self.dropout = nn.Dropout(dropout)
        self.fc2 = nn.Linear(hidden_size // 2, output_size)
        self.sigmoid = nn.Sigmoid()
    
    def forward(self, x):
        # LSTM前向传播
        lstm_out, (hn, cn) = self.lstm(x)
        
        # 使用最后一个时间步的输出
        out = lstm_out[:, -1, :]
        
        # 全连接层
        out = self.fc1(out)
        out = self.relu(out)
        out = self.dropout(out)
        out = self.fc2(out)
        out = self.sigmoid(out)
        
        return out

class DiseasePredictionModel:
    """病害预测模型类"""
    def __init__(self, hidden_size=64, num_layers=2, seq_length=7, dropout=0.3, device=None):
        self.hidden_size = hidden_size
        self.num_layers = num_layers
        self.seq_length = seq_length
        self.dropout = dropout
        self.device = device if device else torch.device("cuda" if torch.cuda.is_available() else "cpu")
        
        # 数据预处理工具
        self.scaler = StandardScaler()
        self.label_encoder = LabelEncoder()
        
        # 模型相关
        self.model = None
        self.input_size = None
        self.output_size = 1  # 二分类问题
        self.criterion = nn.BCELoss()  # 二元交叉熵损失
    
    def prepare_data(self, csv_path, test_size=0.2, val_size=0.1):
        """准备训练数据"""
        logger.info(f"Loading data from: {csv_path}")
        
        # 加载数据
        df = pd.read_csv(csv_path)
        
        # 数据预处理
        df = self._preprocess_data(df)
        
        # 特征选择
        feature_cols = ['water_temperature', 'density', 'dissolved_oxygen', 'ph_value', 
                       'salinity', 'season_encoded', 'previous_disease_encoded']
        target_col = 'is_diseased'
        
        X = df[feature_cols].values
        y = df[target_col].values
        
        # 数据标准化
        X_scaled = self.scaler.fit_transform(X)
        
        # 划分训练集、验证集和测试集
        X_train, X_test, y_train, y_test = train_test_split(
            X_scaled, y, test_size=test_size, random_state=42, shuffle=False
        )
        
        X_train, X_val, y_train, y_val = train_test_split(
            X_train, y_train, test_size=val_size, random_state=42, shuffle=False
        )
        
        # 创建数据集
        train_dataset = DiseasePredictionDataset(X_train, y_train, self.seq_length)
        val_dataset = DiseasePredictionDataset(X_val, y_val, self.seq_length)
        test_dataset = DiseasePredictionDataset(X_test, y_test, self.seq_length)
        
        logger.info(f"Data prepared successfully:")
        logger.info(f"  Training samples: {len(train_dataset)}")
        logger.info(f"  Validation samples: {len(val_dataset)}")
        logger.info(f"  Test samples: {len(test_dataset)}")
        logger.info(f"  Input features: {feature_cols}")
        
        return train_dataset, val_dataset, test_dataset
    
    def _preprocess_data(self, df):
        """数据预处理"""
        logger.info("Preprocessing data...")
        
        # 处理缺失值
        df = df.fillna({
            'water_temperature': df['water_temperature'].mean(),
            'density': df['density'].mean(),
            'dissolved_oxygen': df['dissolved_oxygen'].mean(),
            'ph_value': df['ph_value'].mean(),
            'salinity': df['salinity'].mean(),
            'previous_disease': 0,
            'season': 'spring'
        })
        
        # 编码分类特征
        df['season_encoded'] = self.label_encoder.fit_transform(df['season'])
        df['previous_disease_encoded'] = df['previous_disease'].astype(int)
        
        # 确保目标变量是0/1
        df['is_diseased'] = df['is_diseased'].astype(int)
        
        return df
    
    def build_model(self, input_size):
        """构建LSTM模型"""
        self.input_size = input_size
        
        logger.info(f"Building LSTM model with input_size={input_size}, hidden_size={self.hidden_size}, num_layers={self.num_layers}")
        
        self.model = LSTMDiseasePredictor(
            input_size=input_size,
            hidden_size=self.hidden_size,
            num_layers=self.num_layers,
            output_size=self.output_size,
            dropout=self.dropout
        )
        
        self.model.to(self.device)
        logger.info(f"Model built and moved to device: {self.device}")
    
    def train(self, train_dataset, val_dataset, batch_size=32, epochs=100, lr=0.001, weight_decay=1e-4):
        """训练模型"""
        logger.info("Starting model training...")
        
        # 检查模型是否已构建
        if self.model is None:
            # 获取输入特征数量
            sample_input, _ = train_dataset[0]
            input_size = sample_input.shape[1]
            self.build_model(input_size)
        
        # 创建数据加载器
        train_loader = DataLoader(train_dataset, batch_size=batch_size, shuffle=False, num_workers=4)
        val_loader = DataLoader(val_dataset, batch_size=batch_size, shuffle=False, num_workers=4)
        
        # 初始化优化器
        optimizer = optim.Adam(self.model.parameters(), lr=lr, weight_decay=weight_decay)
        scheduler = optim.lr_scheduler.ReduceLROnPlateau(optimizer, 'max', patience=10, factor=0.1, min_lr=1e-6)
        
        best_auc = 0.0
        best_model_state = None
        
        for epoch in range(epochs):
            start_time = time.time()
            logger.info(f"Epoch {epoch+1}/{epochs}")
            
            # 训练阶段
            self.model.train()
            train_loss = 0.0
            train_preds = []
            train_labels = []
            
            for inputs, labels in train_loader:
                inputs = inputs.to(self.device)
                labels = labels.to(self.device).unsqueeze(1)  # 增加维度
                
                # 前向传播
                outputs = self.model(inputs)
                loss = self.criterion(outputs, labels)
                
                # 反向传播和优化
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
                
                # 记录损失和预测结果
                train_loss += loss.item() * inputs.size(0)
                train_preds.extend(outputs.cpu().detach().numpy())
                train_labels.extend(labels.cpu().numpy())
            
            # 计算训练指标
            train_loss = train_loss / len(train_dataset)
            train_preds = np.array(train_preds).flatten()
            train_labels = np.array(train_labels).flatten()
            train_auc = roc_auc_score(train_labels, train_preds)
            train_acc = accuracy_score(train_labels >= 0.5, train_preds >= 0.5)
            
            # 验证阶段
            val_loss, val_auc, val_acc, val_prec, val_rec, val_f1 = self.evaluate(val_loader)
            
            # 更新学习率
            scheduler.step(val_auc)
            
            # 保存最佳模型
            if val_auc > best_auc:
                best_auc = val_auc
                best_model_state = self.model.state_dict()
                logger.info(f"New best model found with AUC: {best_auc:.4f}")
            
            epoch_time = time.time() - start_time
            
            logger.info(f"Train Loss: {train_loss:.4f} Acc: {train_acc:.4f} AUC: {train_auc:.4f}")
            logger.info(f"Val Loss: {val_loss:.4f} Acc: {val_acc:.4f} AUC: {val_auc:.4f}")
            logger.info(f"Val Prec: {val_prec:.4f} Rec: {val_rec:.4f} F1: {val_f1:.4f}")
            logger.info(f"Epoch Time: {epoch_time:.2f}s, LR: {optimizer.param_groups[0]['lr']:.6f}")
            
            # 检查是否达到目标准确率
            if best_auc >= 0.95:  # AUC ≥ 0.95 对应准确率约 ≥ 85%
                logger.success("Target performance achieved! Early stopping...")
                break
        
        # 加载最佳模型
        if best_model_state is not None:
            self.model.load_state_dict(best_model_state)
            logger.info(f"Final best model loaded with AUC: {best_auc:.4f}")
        
        return best_auc
    
    def evaluate(self, data_loader):
        """评估模型"""
        self.model.eval()
        val_loss = 0.0
        val_preds = []
        val_labels = []
        
        with torch.no_grad():
            for inputs, labels in data_loader:
                inputs = inputs.to(self.device)
                labels = labels.to(self.device).unsqueeze(1)
                
                outputs = self.model(inputs)
                loss = self.criterion(outputs, labels)
                
                val_loss += loss.item() * inputs.size(0)
                val_preds.extend(outputs.cpu().numpy())
                val_labels.extend(labels.cpu().numpy())
        
        val_loss = val_loss / len(data_loader.dataset)
        
        # 转换预测结果
        val_preds = np.array(val_preds).flatten()
        val_labels = np.array(val_labels).flatten()
        
        # 计算评估指标
        val_auc = roc_auc_score(val_labels, val_preds)
        val_preds_binary = (val_preds >= 0.5).astype(int)
        val_acc = accuracy_score(val_labels, val_preds_binary)
        val_prec = precision_score(val_labels, val_preds_binary)
        val_rec = recall_score(val_labels, val_preds_binary)
        val_f1 = f1_score(val_labels, val_preds_binary)
        
        return val_loss, val_auc, val_acc, val_prec, val_rec, val_f1
    
    def predict(self, input_data):
        """预测病害风险"""
        """
        预测病害风险
        
        Args:
            input_data: 输入数据，可以是单个样本或时间序列
                格式：{
                    'water_temperature': float,
                    'density': float,
                    'dissolved_oxygen': float,
                    'ph_value': float,
                    'salinity': float,
                    'season': str,  # 'spring', 'summer', 'autumn', 'winter'
                    'previous_disease': bool
                }
        """
        self.model.eval()
        
        try:
            # 处理单个样本
            if isinstance(input_data, dict):
                # 转换为DataFrame
                df = pd.DataFrame([input_data])
                
                # 预处理
                df = self._preprocess_single_sample(df)
                
                # 特征选择和标准化
                feature_cols = ['water_temperature', 'density', 'dissolved_oxygen', 'ph_value', 
                               'salinity', 'season_encoded', 'previous_disease_encoded']
                X = df[feature_cols].values
                X_scaled = self.scaler.transform(X)
                
                # 构建时间序列（复制样本以满足seq_length要求）
                X_seq = np.repeat(X_scaled, self.seq_length, axis=0).reshape(1, self.seq_length, -1)
                
                # 模型预测
                with torch.no_grad():
                    inputs = torch.tensor(X_seq, dtype=torch.float32).to(self.device)
                    output = self.model(inputs)
                    probability = output.cpu().numpy()[0][0]
                
                # 确定风险等级
                if probability < 0.3:
                    risk_level = "low"
                elif probability < 0.7:
                    risk_level = "medium"
                else:
                    risk_level = "high"
                
                return {
                    "risk_level": risk_level,
                    "probability": float(probability),
                    "timestamp": time.time()
                }
            
            # 处理时间序列数据
            elif isinstance(input_data, list):
                # 转换为DataFrame
                df = pd.DataFrame(input_data)
                
                # 预处理
                df = self._preprocess_single_sample(df)
                
                # 特征选择和标准化
                feature_cols = ['water_temperature', 'density', 'dissolved_oxygen', 'ph_value', 
                               'salinity', 'season_encoded', 'previous_disease_encoded']
                X = df[feature_cols].values
                X_scaled = self.scaler.transform(X)
                
                # 模型预测
                predictions = []
                for i in range(len(X_scaled) - self.seq_length + 1):
                    X_seq = X_scaled[i:i+self.seq_length].reshape(1, self.seq_length, -1)
                    
                    with torch.no_grad():
                        inputs = torch.tensor(X_seq, dtype=torch.float32).to(self.device)
                        output = self.model(inputs)
                        probability = output.cpu().numpy()[0][0]
                    
                    predictions.append(float(probability))
                
                return {
                    "predictions": predictions,
                    "seq_length": self.seq_length,
                    "timestamp": time.time()
                }
            
            else:
                raise ValueError("Input data must be a dict or list of dicts")
                
        except Exception as e:
            logger.error(f"Prediction error: {e}")
            raise
    
    def _preprocess_single_sample(self, df):
        """预处理单个样本"""
        # 填充缺失值
        df = df.fillna({
            'water_temperature': 22.0,  # 默认水温
            'density': 15.0,  # 默认密度
            'dissolved_oxygen': 6.0,  # 默认溶解氧
            'ph_value': 8.0,  # 默认pH值
            'salinity': 28.0,  # 默认盐度
            'season': 'spring',  # 默认季节
            'previous_disease': False  # 默认无历史发病
        })
        
        # 编码分类特征
        df['season_encoded'] = self.label_encoder.transform(df['season'])
        df['previous_disease_encoded'] = df['previous_disease'].astype(int)
        
        return df
    
    def save_model(self, path):
        """保存模型"""
        # 确保目录存在
        os.makedirs(os.path.dirname(path), exist_ok=True)
        
        # 保存模型状态和相关配置
        torch.save({
            'model_state_dict': self.model.state_dict(),
            'input_size': self.input_size,
            'hidden_size': self.hidden_size,
            'num_layers': self.num_layers,
            'output_size': self.output_size,
            'dropout': self.dropout,
            'seq_length': self.seq_length,
            'scaler_mean': self.scaler.mean_,
            'scaler_scale': self.scaler.scale_,
            'label_encoder_classes': self.label_encoder.classes_
        }, path)
        
        logger.info(f"Model saved to: {path}")
    
    def load_model(self, path):
        """加载模型"""
        logger.info(f"Loading model from: {path}")
        
        # 加载模型状态
        checkpoint = torch.load(path, map_location=self.device)
        
        # 恢复模型配置
        self.input_size = checkpoint['input_size']
        self.hidden_size = checkpoint['hidden_size']
        self.num_layers = checkpoint['num_layers']
        self.output_size = checkpoint['output_size']
        self.dropout = checkpoint['dropout']
        self.seq_length = checkpoint['seq_length']
        
        # 恢复数据预处理工具
        self.scaler.mean_ = checkpoint['scaler_mean']
        self.scaler.scale_ = checkpoint['scaler_scale']
        self.label_encoder.classes_ = checkpoint['label_encoder_classes']
        
        # 重建模型
        self.build_model(self.input_size)
        self.model.load_state_dict(checkpoint['model_state_dict'])
        self.model.to(self.device)
        self.model.eval()
        
        logger.info("Model loaded successfully")

if __name__ == "__main__":
    # 示例用法
    model = DiseasePredictionModel(hidden_size=64, num_layers=2, seq_length=7)
    
    # 训练模型（需要准备好训练数据）
    # data_path = "data/disease_prediction.csv"
    # train_dataset, val_dataset, test_dataset = model.prepare_data(data_path)
    # model.train(train_dataset, val_dataset, batch_size=32, epochs=100)
    
    # 保存模型
    # model.save_model("models/disease_prediction_lstm_best.pth")
    
    # 加载模型
    # model.load_model("models/disease_prediction_lstm_best.pth")
    
    # 预测示例
    # input_data = {
    #     "water_temperature": 23.5,
    #     "density": 18.0,
    #     "dissolved_oxygen": 5.8,
    #     "ph_value": 8.2,
    #     "salinity": 29.0,
    #     "season": "summer",
    #     "previous_disease": False
    # }
    # result = model.predict(input_data)
    # logger.info(f"Prediction result: {result}")
    
    logger.info("Disease prediction model initialized successfully!")