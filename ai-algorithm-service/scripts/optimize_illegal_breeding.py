#!/usr/bin/env python3
"""
违规养殖识别模型优化脚本
实现多种优化策略以提高模型准确率至≥92%
"""
import argparse
import os
import torch
import torch.nn as nn
import torch.optim as optim
from torchvision import models, transforms
from src.models.illegal_breeding_model import IllegalBreedingModel, IllegalBreedingDataset
from torch.utils.data import DataLoader, WeightedRandomSampler
from sklearn.metrics import accuracy_score
from loguru import logger

def parse_args():
    """解析命令行参数"""
    parser = argparse.ArgumentParser(description='Optimize illegal breeding detection model')
    parser.add_argument('--train_dir', type=str, required=True, help='Path to training data directory')
    parser.add_argument('--val_dir', type=str, required=True, help='Path to validation data directory')
    parser.add_argument('--num_classes', type=int, default=2, help='Number of classes')
    parser.add_argument('--batch_size', type=int, default=32, help='Batch size')
    parser.add_argument('--epochs', type=int, default=100, help='Number of epochs')
    parser.add_argument('--lr', type=float, default=0.001, help='Initial learning rate')
    parser.add_argument('--weight_decay', type=float, default=1e-4, help='Weight decay')
    parser.add_argument('--pretrained', action='store_true', default=True, help='Use pretrained ResNet50')
    parser.add_argument('--gpu', type=int, default=0, help='GPU device index')
    parser.add_argument('--output_dir', type=str, default='models/optimized', help='Directory to save optimized models')
    parser.add_argument('--strategy', type=str, default='all', choices=['all', 'data_aug', 'fine_tuning', 'class_weight', 'lr_scheduling'], help='Optimization strategy')
    return parser.parse_args()

def get_advanced_transforms():
    """获取高级数据增强转换"""
    train_transforms = transforms.Compose([
        transforms.Resize((256, 256)),
        transforms.RandomCrop((224, 224)),
        transforms.RandomHorizontalFlip(p=0.5),
        transforms.RandomVerticalFlip(p=0.3),
        transforms.RandomRotation(degrees=45),
        transforms.ColorJitter(
            brightness=0.3,
            contrast=0.3,
            saturation=0.3,
            hue=0.2
        ),
        transforms.RandomGrayscale(p=0.2),
        transforms.RandomAffine(
            degrees=0,
            translate=(0.1, 0.1),
            scale=(0.9, 1.1),
            shear=5
        ),
        transforms.GaussianBlur(kernel_size=3, sigma=(0.1, 2.0)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
    ])
    
    val_transforms = transforms.Compose([
        transforms.Resize((224, 224)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
    ])
    
    return train_transforms, val_transforms

def get_class_weights(train_dir):
    """计算类别权重"""
    class_counts = []
    for class_dir in ['legal', 'illegal']:
        class_path = os.path.join(train_dir, class_dir)
        count = len([f for f in os.listdir(class_path) if f.endswith(('.jpg', '.png', '.jpeg'))])
        class_counts.append(count)
    
    logger.info(f"Class counts: {class_counts}")
    
    # 计算权重 (1 / count) * total_samples / 2
    total_samples = sum(class_counts)
    class_weights = [total_samples / (2 * count) for count in class_counts]
    
    logger.info(f"Class weights: {class_weights}")
    return class_weights

def get_weighted_sampler(train_dataset):
    """获取加权采样器，解决类别不平衡问题"""
    # 统计每个类别的样本数量
    class_counts = [0, 0]  # 索引0: legal, 索引1: illegal
    for _, label in train_dataset:
        class_counts[label] += 1
    
    # 计算每个样本的权重
    weights = [0] * len(train_dataset)
    for idx, (_, label) in enumerate(train_dataset):
        weights[idx] = 1.0 / class_counts[label]
    
    # 创建加权采样器
    sampler = WeightedRandomSampler(weights, len(weights), replacement=True)
    return sampler

def fine_tune_model(model, unfreeze_layers=2):
    """微调模型，解冻部分ResNet层"""
    logger.info(f"Fine-tuning model: unfreezing {unfreeze_layers} layers")
    
    # 首先冻结所有层
    for param in model.parameters():
        param.requires_grad = False
    
    # 获取ResNet的层结构
    layers = list(model.children())
    
    # 解冻最后几个layer groups
    for layer in layers[-unfreeze_layers:]:
        for param in layer.parameters():
            param.requires_grad = True
    
    # 确保全连接层可训练
    for param in model.fc.parameters():
        param.requires_grad = True
    
    return model

def main():
    """主函数"""
    args = parse_args()
    
    # 设置日志
    logger.add("logs/optimize_illegal_breeding.log", rotation="500 MB", level="INFO")
    logger.info("Starting illegal breeding detection model optimization")
    logger.info(f"Command line arguments: {args}")
    
    # 检查数据目录
    if not os.path.exists(args.train_dir):
        logger.error(f"Training data directory not found: {args.train_dir}")
        return
    if not os.path.exists(args.val_dir):
        logger.error(f"Validation data directory not found: {args.val_dir}")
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
    
    # 初始化模型
    model = IllegalBreedingModel(
        num_classes=args.num_classes,
        pretrained=args.pretrained,
        device=device
    )
    
    # 应用优化策略
    if args.strategy == 'all' or args.strategy == 'data_aug':
        logger.info("Applying advanced data augmentation")
        train_transforms, val_transforms = get_advanced_transforms()
    else:
        train_transforms, val_transforms = model.get_transforms()
    
    # 创建数据集
    train_dataset = IllegalBreedingDataset(args.train_dir, transform=train_transforms)
    val_dataset = IllegalBreedingDataset(args.val_dir, transform=val_transforms)
    
    # 应用类别加权或采样器
    if args.strategy == 'all' or args.strategy == 'class_weight':
        logger.info("Applying class weighting strategy")
        sampler = get_weighted_sampler(train_dataset)
        train_loader = DataLoader(train_dataset, batch_size=args.batch_size, sampler=sampler, num_workers=4)
    else:
        train_loader = DataLoader(train_dataset, batch_size=args.batch_size, shuffle=True, num_workers=4)
    
    val_loader = DataLoader(val_dataset, batch_size=args.batch_size, shuffle=False, num_workers=4)
    
    # 微调模型
    if args.strategy == 'all' or args.strategy == 'fine_tuning':
        model.model = fine_tune_model(model.model, unfreeze_layers=3)
    
    # 设置损失函数和优化器
    if args.strategy == 'all' or args.strategy == 'class_weight':
        class_weights = get_class_weights(args.train_dir)
        class_weights = torch.tensor(class_weights).to(device)
        criterion = nn.CrossEntropyLoss(weight=class_weights)
    else:
        criterion = nn.CrossEntropyLoss()
    
    # 获取所有可训练参数
    trainable_params = [param for param in model.model.parameters() if param.requires_grad]
    
    # 设置优化器和学习率调度器
    optimizer = optim.AdamW(
        trainable_params,
        lr=args.lr,
        weight_decay=args.weight_decay,
        betas=(0.9, 0.999)
    )
    
    if args.strategy == 'all' or args.strategy == 'lr_scheduling':
        # 使用余弦退火学习率调度器
        scheduler = optim.lr_scheduler.CosineAnnealingWarmRestarts(
            optimizer,
            T_0=10,  # 第一次重启的epoch数
            T_mult=2,  # 每次重启后T_0的倍数
            eta_min=1e-6  # 最小学习率
        )
    else:
        # 使用基本的学习率调度器
        scheduler = optim.lr_scheduler.ReduceLROnPlateau(
            optimizer,
            'max',
            patience=10,
            factor=0.1,
            min_lr=1e-6
        )
    
    best_acc = 0.0
    patience = 20  # 早停 patience
    early_stop_counter = 0
    
    for epoch in range(args.epochs):
        logger.info(f"Epoch {epoch+1}/{args.epochs}")
        
        # 训练阶段
        model.model.train()
        train_loss = 0.0
        train_preds = []
        train_labels = []
        
        for images, labels in train_loader:
            images = images.to(device)
            labels = labels.to(device)
            
            # 前向传播
            outputs = model.model(images)
            loss = criterion(outputs, labels)
            
            # 反向传播和优化
            optimizer.zero_grad()
            loss.backward()
            
            # 梯度裁剪
            torch.nn.utils.clip_grad_norm_(trainable_params, max_norm=1.0)
            
            optimizer.step()
            
            # 记录损失和预测结果
            train_loss += loss.item() * images.size(0)
            _, preds = torch.max(outputs, 1)
            train_preds.extend(preds.cpu().numpy())
            train_labels.extend(labels.cpu().numpy())
        
        # 更新学习率
        if args.strategy == 'all' or args.strategy == 'lr_scheduling':
            scheduler.step()
        
        # 计算训练指标
        train_loss = train_loss / len(train_dataset)
        train_acc = accuracy_score(train_labels, train_preds)
        
        # 验证阶段
        model.model.eval()
        val_loss = 0.0
        val_preds = []
        val_labels = []
        
        with torch.no_grad():
            for images, labels in val_loader:
                images = images.to(device)
                labels = labels.to(device)
                
                outputs = model.model(images)
                loss = criterion(outputs, labels)
                
                val_loss += loss.item() * images.size(0)
                _, preds = torch.max(outputs, 1)
                val_preds.extend(preds.cpu().numpy())
                val_labels.extend(labels.cpu().numpy())
        
        # 计算验证指标
        val_loss = val_loss / len(val_dataset)
        val_acc = accuracy_score(val_labels, val_preds)
        
        logger.info(f"Train Loss: {train_loss:.4f} Acc: {train_acc:.4f}")
        logger.info(f"Val Loss: {val_loss:.4f} Acc: {val_acc:.4f}")
        logger.info(f"Current LR: {optimizer.param_groups[0]['lr']:.6f}")
        
        # 更新学习率调度器（如果使用ReduceLROnPlateau）
        if not (args.strategy == 'all' or args.strategy == 'lr_scheduling'):
            scheduler.step(val_acc)
        
        # 保存最佳模型
        if val_acc > best_acc:
            best_acc = val_acc
            model_path = os.path.join(args.output_dir, f"illegal_breeding_optimized_best_{args.strategy}.pth")
            model.save_model(model_path)
            logger.info(f"Saved best model with accuracy: {best_acc:.4f}")
            early_stop_counter = 0
        else:
            early_stop_counter += 1
        
        # 检查是否达到目标准确率
        if best_acc >= 0.92:
            logger.success(f"✓ Target accuracy (92%) achieved! Current best accuracy: {best_acc:.4f}")
            logger.success(f"Optimization completed successfully!")
            break
        
        # 早停检查
        if early_stop_counter >= patience:
            logger.info(f"Early stopping triggered after {patience} epochs without improvement")
            break
        
        # 保存每个epoch的模型
        if (epoch + 1) % 20 == 0:
            model_path = os.path.join(args.output_dir, f"illegal_breeding_optimized_epoch_{epoch+1}.pth")
            model.save_model(model_path)
    
    logger.info(f"Optimization finished. Best validation accuracy: {best_acc:.4f}")
    
    if best_acc < 0.92:
        logger.warning(f"Target accuracy (92%) not achieved. Best accuracy: {best_acc:.4f}")
        logger.warning("Consider trying different optimization strategies or increasing training data.")

if __name__ == "__main__":
    main()