#!/usr/bin/env python3
"""
大黄鱼白点病预测模型优化脚本
实现多种优化策略以提高模型预测准确率至≥85%
"""
import argparse
import os
import torch
import numpy as np
import pandas as pd
from sklearn.model_selection import TimeSeriesSplit, ParameterGrid
from sklearn.metrics import roc_auc_score, accuracy_score
from loguru import logger
import time
import json
from collections import defaultdict

# 添加项目根目录到Python路径
import sys
sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), '../')))

from src.models.disease_prediction_model import DiseasePredictionModel, DiseasePredictionDataset

def parse_args():
    """解析命令行参数"""
    parser = argparse.ArgumentParser(description='Optimize disease prediction model')
    parser.add_argument('--data_path', type=str, required=True, help='Path to training data CSV file')
    parser.add_argument('--output_dir', type=str, default='models/optimized', help='Directory to save optimized models')
    parser.add_argument('--strategy', type=str, default='all', choices=['all', 'hyperparameter', 'feature_engineering', 'model_architecture', 'ensemble'], help='Optimization strategy')
    parser.add_argument('--gpu', type=int, default=0, help='GPU device index')
    parser.add_argument('--n_trials', type=int, default=20, help='Number of hyperparameter trials for random search')
    parser.add_argument('--batch_size', type=int, default=32, help='Base batch size')
    parser.add_argument('--epochs', type=int, default=100, help='Number of epochs per trial')
    parser.add_argument('--test_size', type=float, default=0.2, help='Test set size')
    parser.add_argument('--val_size', type=float, default=0.1, help='Validation set size')
    return parser.parse_args()

def get_enhanced_features(df):
    """添加增强特征"""
    logger.info("Adding enhanced features...")
    
    # 温度相关特征
    df['temp_squared'] = df['water_temperature'] ** 2
    df['temp_diff'] = df['water_temperature'].diff().fillna(0)  # 温度变化率
    
    # 密度相关特征
    df['density_squared'] = df['density'] ** 2
    df['density_temp_interaction'] = df['density'] * df['water_temperature']  # 密度-温度交互项
    
    # 滞后特征（7天）
    for feature in ['water_temperature', 'density', 'dissolved_oxygen', 'ph_value', 'salinity']:
        for lag in [1, 3, 7]:
            df[f'{feature}_lag_{lag}'] = df[feature].shift(lag).fillna(df[feature].mean())
    
    # 移动平均特征
    for feature in ['water_temperature', 'density', 'dissolved_oxygen']:
        df[f'{feature}_ma_7'] = df[feature].rolling(window=7).mean().fillna(df[feature].mean())
        df[f'{feature}_ma_14'] = df[feature].rolling(window=14).mean().fillna(df[feature].mean())
    
    # 季节性特征
    df['is_summer'] = (df['season'] == 'summer').astype(int)
    df['is_winter'] = (df['season'] == 'winter').astype(int)
    
    return df

def hyperparameter_search(train_data, val_data, param_grid, args):
    """超参数搜索"""
    logger.info("Starting hyperparameter search...")
    
    best_params = None
    best_auc = 0.0
    results = []
    
    # 生成参数组合
    param_combinations = list(ParameterGrid(param_grid))
    logger.info(f"Total hyperparameter combinations: {len(param_combinations)}")
    
    # 如果组合太多，随机选择n_trials个
    if len(param_combinations) > args.n_trials:
        np.random.seed(42)
        param_combinations = np.random.choice(param_combinations, args.n_trials, replace=False)
    
    for i, params in enumerate(param_combinations):
        logger.info(f"Trial {i+1}/{len(param_combinations)}: {params}")
        
        try:
            # 创建模型实例
            model = DiseasePredictionModel(
                hidden_size=params['hidden_size'],
                num_layers=params['num_layers'],
                seq_length=params['seq_length'],
                dropout=params['dropout'],
                device=torch.device(f"cuda:{args.gpu}" if torch.cuda.is_available() else "cpu")
            )
            
            # 训练模型
            auc = model.train(train_data, val_data, 
                             batch_size=args.batch_size, 
                             epochs=args.epochs, 
                             lr=params['lr'], 
                             weight_decay=params['weight_decay'])
            
            # 记录结果
            result = {
                'params': params,
                'auc': float(auc)
            }
            results.append(result)
            
            logger.info(f"Trial {i+1} completed with AUC: {auc:.4f}")
            
            # 更新最佳参数
            if auc > best_auc:
                best_auc = auc
                best_params = params
                logger.info(f"New best AUC: {best_auc:.4f} with params: {best_params}")
                
                # 保存当前最佳模型
                model_path = os.path.join(args.output_dir, f"disease_prediction_hyperopt_best.pth")
                model.save_model(model_path)
                logger.info(f"Saved best model to: {model_path}")
                
            # 如果达到目标性能，提前结束
            if best_auc >= 0.95:  # AUC ≥ 0.95 对应准确率约 ≥ 85%
                logger.success("Target performance achieved! Stopping hyperparameter search.")
                break
                
        except Exception as e:
            logger.error(f"Error in trial {i+1}: {e}")
            continue
    
    # 保存搜索结果
    results_path = os.path.join(args.output_dir, "hyperparameter_search_results.json")
    with open(results_path, 'w') as f:
        json.dump(results, f, indent=2)
    
    logger.info(f"Hyperparameter search completed. Best AUC: {best_auc:.4f}")
    logger.info(f"Best parameters: {best_params}")
    logger.info(f"Results saved to: {results_path}")
    
    return best_params, best_auc

def model_architecture_search(train_data, val_data, args):
    """模型架构搜索"""
    logger.info("Starting model architecture search...")
    
    architectures = [
        {'hidden_size': 32, 'num_layers': 1, 'seq_length': 7},  # 小型模型
        {'hidden_size': 64, 'num_layers': 1, 'seq_length': 14},  # 中等模型
        {'hidden_size': 64, 'num_layers': 2, 'seq_length': 7},  # 标准模型
        {'hidden_size': 128, 'num_layers': 2, 'seq_length': 14},  # 大型模型
        {'hidden_size': 128, 'num_layers': 3, 'seq_length': 7},  # 深层模型
        {'hidden_size': 256, 'num_layers': 2, 'seq_length': 14},  # 超大型模型
        {'hidden_size': 64, 'num_layers': 2, 'seq_length': 21},  # 长序列模型
    ]
    
    best_architecture = None
    best_auc = 0.0
    
    for i, arch in enumerate(architectures):
        logger.info(f"Architecture {i+1}/{len(architectures)}: {arch}")
        
        try:
            # 创建模型实例
            model = DiseasePredictionModel(
                hidden_size=arch['hidden_size'],
                num_layers=arch['num_layers'],
                seq_length=arch['seq_length'],
                device=torch.device(f"cuda:{args.gpu}" if torch.cuda.is_available() else "cpu")
            )
            
            # 训练模型
            auc = model.train(train_data, val_data, 
                             batch_size=args.batch_size, 
                             epochs=args.epochs)
            
            logger.info(f"Architecture {i+1} completed with AUC: {auc:.4f}")
            
            # 更新最佳架构
            if auc > best_auc:
                best_auc = auc
                best_architecture = arch
                logger.info(f"New best architecture: {best_architecture} with AUC: {best_auc:.4f}")
                
                # 保存当前最佳模型
                model_path = os.path.join(args.output_dir, f"disease_prediction_archopt_best.pth")
                model.save_model(model_path)
            
        except Exception as e:
            logger.error(f"Error in architecture {i+1}: {e}")
            continue
    
    logger.info(f"Model architecture search completed. Best AUC: {best_auc:.4f}")
    logger.info(f"Best architecture: {best_architecture}")
    
    return best_architecture, best_auc

def create_ensemble_model(models, data_loader, device):
    """创建集成模型"""
    logger.info("Creating ensemble model...")
    
    all_predictions = []
    all_labels = []
    
    with torch.no_grad():
        for inputs, labels in data_loader:
            inputs = inputs.to(device)
            
            # 收集所有模型的预测
            predictions = []
            for model in models:
                outputs = model(inputs)
                predictions.append(outputs.cpu().numpy())
            
            # 平均预测结果
            ensemble_pred = np.mean(predictions, axis=0)
            all_predictions.extend(ensemble_pred.flatten())
            all_labels.extend(labels.numpy())
    
    # 计算集成模型性能
    auc = roc_auc_score(all_labels, all_predictions)
    accuracy = accuracy_score(all_labels, (np.array(all_predictions) >= 0.5).astype(int))
    
    logger.info(f"Ensemble model created with AUC: {auc:.4f}, Accuracy: {accuracy:.4f}")
    
    return auc, accuracy

def main():
    """主函数"""
    args = parse_args()
    
    # 设置日志
    logger.add("logs/optimize_disease_prediction.log", rotation="500 MB", level="INFO")
    logger.info("Starting disease prediction model optimization")
    logger.info(f"Command line arguments: {args}")
    
    # 检查输入
    if not os.path.exists(args.data_path):
        logger.error(f"Data file not found: {args.data_path}")
        return
    
    # 创建输出目录
    os.makedirs(args.output_dir, exist_ok=True)
    os.makedirs("logs", exist_ok=True)
    
    # 设置设备
    if torch.cuda.is_available():
        device = torch.device(f"cuda:{args.gpu}")
        logger.info(f"Using GPU device: {args.gpu}")
    else:
        device = torch.device("cpu")
        logger.info("Using CPU device")
    
    # 加载和预处理数据
    logger.info(f"Loading data from: {args.data_path}")
    df = pd.read_csv(args.data_path)
    
    # 根据优化策略进行不同处理
    if args.strategy == 'all' or args.strategy == 'feature_engineering':
        # 添加增强特征
        df = get_enhanced_features(df)
        logger.info(f"Enhanced data shape: {df.shape}")
    
    # 保存增强后的数据
    if args.strategy == 'all' or args.strategy == 'feature_engineering':
        enhanced_data_path = os.path.join(args.output_dir, "enhanced_disease_data.csv")
        df.to_csv(enhanced_data_path, index=False)
        logger.info(f"Enhanced data saved to: {enhanced_data_path}")
    
    # 创建数据集
    base_model = DiseasePredictionModel(device=device)
    train_dataset, val_dataset, test_dataset = base_model.prepare_data(
        args.data_path, test_size=args.test_size, val_size=args.val_size
    )
    
    # 执行优化策略
    best_performance = 0.0
    
    if args.strategy == 'all' or args.strategy == 'hyperparameter':
        # 超参数网格
        param_grid = {
            'hidden_size': [32, 64, 128],
            'num_layers': [1, 2, 3],
            'seq_length': [7, 14, 21],
            'lr': [0.001, 0.0005, 0.0001],
            'weight_decay': [1e-4, 1e-5, 1e-6],
            'dropout': [0.2, 0.3, 0.4]
        }
        
        # 执行超参数搜索
        best_params, best_auc = hyperparameter_search(train_dataset, val_dataset, param_grid, args)
        best_performance = max(best_performance, best_auc)
    
    if args.strategy == 'all' or args.strategy == 'model_architecture':
        # 执行模型架构搜索
        best_arch, best_arch_auc = model_architecture_search(train_dataset, val_dataset, args)
        best_performance = max(best_performance, best_arch_auc)
    
    if args.strategy == 'all' or args.strategy == 'ensemble':
        # 简单的集成学习示例
        logger.info("Implementing ensemble learning...")
        
        # 训练多个不同参数的模型
        models_to_ensemble = []
        
        for i in range(3):
            model = DiseasePredictionModel(
                hidden_size=64,  # 使用不同的参数
                num_layers=2, 
                seq_length=7, 
                dropout=0.3 + i*0.1,  # 不同的dropout率
                device=device
            )
            
            logger.info(f"Training ensemble model {i+1}/3...")
            model.train(train_dataset, val_dataset, batch_size=args.batch_size, epochs=args.epochs)
            models_to_ensemble.append(model.model)
        
        # 创建数据加载器用于评估
        val_loader = torch.utils.data.DataLoader(val_dataset, batch_size=args.batch_size, shuffle=False)
        
        # 创建集成模型并评估
        ensemble_auc, ensemble_acc = create_ensemble_model(models_to_ensemble, val_loader, device)
        best_performance = max(best_performance, ensemble_auc)
    
    # 验证最终性能
    logger.info("Evaluating final optimized model performance...")
    
    # 加载最佳模型
    best_model_path = os.path.join(args.output_dir, "disease_prediction_hyperopt_best.pth")
    if os.path.exists(best_model_path):
        final_model = DiseasePredictionModel(device=device)
        final_model.load_model(best_model_path)
        
        # 评估模型
        test_loader = torch.utils.data.DataLoader(test_dataset, batch_size=args.batch_size, shuffle=False)
        val_loss, val_auc, val_acc, val_prec, val_rec, val_f1 = final_model.evaluate(test_loader)
        
        logger.info(f"Final model test performance:")
        logger.info(f"  AUC: {val_auc:.4f}")
        logger.info(f"  Accuracy: {val_acc:.4f}")
        logger.info(f"  Precision: {val_prec:.4f}")
        logger.info(f"  Recall: {val_rec:.4f}")
        logger.info(f"  F1 Score: {val_f1:.4f}")
        
        # 检查是否达到目标
        if val_acc >= 0.85:
            logger.success(f"✓ Target accuracy (85%) achieved! Final accuracy: {val_acc:.4f}")
        else:
            logger.warning(f"✗ Target accuracy (85%) not achieved. Final accuracy: {val_acc:.4f}")
            logger.warning("Consider trying more optimization strategies or increasing training data.")
    
    logger.info(f"Optimization completed. Best performance: {best_performance:.4f}")

if __name__ == "__main__":
    main()