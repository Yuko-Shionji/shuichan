import torch
import torch.nn as nn
import torch.optim as optim
from torchvision import models, transforms
from torch.utils.data import DataLoader, Dataset
from PIL import Image
import os
import numpy as np
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from loguru import logger

class IllegalBreedingDataset(Dataset):
    """违规养殖识别数据集类"""
    def __init__(self, data_dir, transform=None):
        self.data_dir = data_dir
        self.transform = transform
        self.image_paths = []
        self.labels = []
        
        # 加载图像路径和标签
        for label, class_dir in enumerate(['legal', 'illegal']):
            class_path = os.path.join(data_dir, class_dir)
            if os.path.exists(class_path):
                for image_name in os.listdir(class_path):
                    image_path = os.path.join(class_path, image_name)
                    self.image_paths.append(image_path)
                    self.labels.append(label)
        
        logger.info(f"Loaded {len(self.image_paths)} images from {data_dir}")
    
    def __len__(self):
        return len(self.image_paths)
    
    def __getitem__(self, idx):
        image_path = self.image_paths[idx]
        label = self.labels[idx]
        
        try:
            image = Image.open(image_path).convert('RGB')
            if self.transform:
                image = self.transform(image)
            return image, label
        except Exception as e:
            logger.error(f"Error loading image {image_path}: {e}")
            # 返回一个空白图像和默认标签
            return torch.zeros((3, 224, 224)), label

class IllegalBreedingModel:
    """违规养殖识别模型类"""
    def __init__(self, num_classes=2, pretrained=True, device=None):
        self.num_classes = num_classes
        self.pretrained = pretrained
        self.device = device if device else torch.device("cuda" if torch.cuda.is_available() else "cpu")
        self.model = self._build_model()
        self.criterion = nn.CrossEntropyLoss()
        
    def _build_model(self):
        """构建ResNet50模型"""
        logger.info(f"Building ResNet50 model on device: {self.device}")
        
        # 加载预训练的ResNet50模型
        model = models.resnet50(pretrained=self.pretrained)
        
        # 冻结前几层
        for param in model.parameters():
            param.requires_grad = False
        
        # 修改最后一层全连接层
        num_ftrs = model.fc.in_features
        model.fc = nn.Sequential(
            nn.Linear(num_ftrs, 512),
            nn.ReLU(),
            nn.Dropout(0.5),
            nn.Linear(512, self.num_classes)
        )
        
        # 将模型移动到指定设备
        model.to(self.device)
        
        return model
    
    def get_transforms(self):
        """获取数据转换"""
        train_transforms = transforms.Compose([
            transforms.Resize((224, 224)),
            transforms.RandomHorizontalFlip(),
            transforms.RandomVerticalFlip(),
            transforms.RandomRotation(30),
            transforms.ColorJitter(brightness=0.2, contrast=0.2, saturation=0.2, hue=0.1),
            transforms.ToTensor(),
            transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
        ])
        
        val_transforms = transforms.Compose([
            transforms.Resize((224, 224)),
            transforms.ToTensor(),
            transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
        ])
        
        return train_transforms, val_transforms
    
    def train(self, train_dir, val_dir, batch_size=32, epochs=50, lr=0.001, weight_decay=1e-4):
        """训练模型"""
        logger.info("Starting model training...")
        
        # 获取数据转换
        train_transforms, val_transforms = self.get_transforms()
        
        # 创建数据集
        train_dataset = IllegalBreedingDataset(train_dir, transform=train_transforms)
        val_dataset = IllegalBreedingDataset(val_dir, transform=val_transforms)
        
        # 创建数据加载器
        train_loader = DataLoader(train_dataset, batch_size=batch_size, shuffle=True, num_workers=4)
        val_loader = DataLoader(val_dataset, batch_size=batch_size, shuffle=False, num_workers=4)
        
        # 初始化优化器
        optimizer = optim.Adam(self.model.fc.parameters(), lr=lr, weight_decay=weight_decay)
        scheduler = optim.lr_scheduler.ReduceLROnPlateau(optimizer, 'max', patience=5, factor=0.1)
        
        best_acc = 0.0
        
        for epoch in range(epochs):
            logger.info(f"Epoch {epoch+1}/{epochs}")
            
            # 训练阶段
            self.model.train()
            train_loss = 0.0
            train_preds = []
            train_labels = []
            
            for images, labels in train_loader:
                images = images.to(self.device)
                labels = labels.to(self.device)
                
                # 前向传播
                outputs = self.model(images)
                loss = self.criterion(outputs, labels)
                
                # 反向传播和优化
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
                
                # 记录损失和预测结果
                train_loss += loss.item() * images.size(0)
                _, preds = torch.max(outputs, 1)
                train_preds.extend(preds.cpu().numpy())
                train_labels.extend(labels.cpu().numpy())
            
            # 计算训练指标
            train_loss = train_loss / len(train_dataset)
            train_acc = accuracy_score(train_labels, train_preds)
            
            # 验证阶段
            val_loss, val_acc, val_prec, val_rec, val_f1 = self.evaluate(val_loader)
            
            logger.info(f"Train Loss: {train_loss:.4f} Acc: {train_acc:.4f}")
            logger.info(f"Val Loss: {val_loss:.4f} Acc: {val_acc:.4f} Prec: {val_prec:.4f} Rec: {val_rec:.4f} F1: {val_f1:.4f}")
            
            # 更新学习率
            scheduler.step(val_acc)
            
            # 保存最佳模型
            if val_acc > best_acc:
                best_acc = val_acc
                self.save_model(f"models/illegal_breeding_best.pth")
                logger.info(f"Saved best model with accuracy: {best_acc:.4f}")
            
            # 保存每个epoch的模型
            if (epoch + 1) % 10 == 0:
                self.save_model(f"models/illegal_breeding_epoch_{epoch+1}.pth")
            
            # 如果准确率达到92%，提前结束训练
            if best_acc >= 0.92:
                logger.info(f"Target accuracy (92%) achieved! Training completed.")
                break
        
        logger.info(f"Training finished. Best validation accuracy: {best_acc:.4f}")
        return best_acc
    
    def evaluate(self, data_loader):
        """评估模型"""
        self.model.eval()
        val_loss = 0.0
        val_preds = []
        val_labels = []
        
        with torch.no_grad():
            for images, labels in data_loader:
                images = images.to(self.device)
                labels = labels.to(self.device)
                
                outputs = self.model(images)
                loss = self.criterion(outputs, labels)
                
                val_loss += loss.item() * images.size(0)
                _, preds = torch.max(outputs, 1)
                val_preds.extend(preds.cpu().numpy())
                val_labels.extend(labels.cpu().numpy())
        
        val_loss = val_loss / len(data_loader.dataset)
        val_acc = accuracy_score(val_labels, val_preds)
        val_prec = precision_score(val_labels, val_preds, average='macro')
        val_rec = recall_score(val_labels, val_preds, average='macro')
        val_f1 = f1_score(val_labels, val_preds, average='macro')
        
        return val_loss, val_acc, val_prec, val_rec, val_f1
    
    def predict(self, image_path):
        """预测单张图像"""
        self.model.eval()
        
        # 加载和预处理图像
        image = Image.open(image_path).convert('RGB')
        _, val_transforms = self.get_transforms()
        image = val_transforms(image).unsqueeze(0).to(self.device)
        
        with torch.no_grad():
            output = self.model(image)
            _, pred = torch.max(output, 1)
            confidence = torch.softmax(output, dim=1)[0][pred].item()
        
        return pred.item(), confidence
    
    def save_model(self, path):
        """保存模型"""
        # 确保目录存在
        os.makedirs(os.path.dirname(path), exist_ok=True)
        torch.save({
            'model_state_dict': self.model.state_dict(),
            'num_classes': self.num_classes
        }, path)
        logger.info(f"Model saved to {path}")
    
    def load_model(self, path):
        """加载模型"""
        checkpoint = torch.load(path, map_location=self.device)
        self.num_classes = checkpoint['num_classes']
        self.model = self._build_model()
        self.model.load_state_dict(checkpoint['model_state_dict'])
        self.model.to(self.device)
        logger.info(f"Model loaded from {path}")

if __name__ == "__main__":
    # 示例用法
    model = IllegalBreedingModel(num_classes=2)
    
    # 训练模型（需要准备好训练数据）
    # train_dir = "data/train"
    # val_dir = "data/val"
    # model.train(train_dir, val_dir, batch_size=32, epochs=50)
    
    # 预测图像
    # image_path = "data/test/image.jpg"
    # pred, conf = model.predict(image_path)
    # logger.info(f"Prediction: {'illegal' if pred == 1 else 'legal'}, Confidence: {conf:.4f}")
    
    logger.info("Illegal breeding detection model initialized successfully!")