#!/usr/bin/env python3
"""
违规养殖识别模型训练脚本
"""
import argparse
import os
import torch
from src.models.illegal_breeding_model import IllegalBreedingModel
from loguru import logger

def parse_args():
    """解析命令行参数"""
    parser = argparse.ArgumentParser(description='Train illegal breeding detection model')
    parser.add_argument('--train_dir', type=str, required=True, help='Path to training data directory')
    parser.add_argument('--val_dir', type=str, required=True, help='Path to validation data directory')
    parser.add_argument('--num_classes', type=int, default=2, help='Number of classes')
    parser.add_argument('--batch_size', type=int, default=32, help='Batch size')
    parser.add_argument('--epochs', type=int, default=50, help='Number of epochs')
    parser.add_argument('--lr', type=float, default=0.001, help='Learning rate')
    parser.add_argument('--weight_decay', type=float, default=1e-4, help='Weight decay')
    parser.add_argument('--pretrained', action='store_true', default=True, help='Use pretrained ResNet50')
    parser.add_argument('--gpu', type=int, default=0, help='GPU device index')
    parser.add_argument('--output_dir', type=str, default='models', help='Directory to save models')
    return parser.parse_args()

def main():
    """主函数"""
    args = parse_args()
    
    # 设置日志
    logger.add("logs/train_illegal_breeding.log", rotation="500 MB", level="INFO")
    logger.info("Starting illegal breeding detection model training")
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
    
    # 训练模型
    try:
        best_acc = model.train(
            train_dir=args.train_dir,
            val_dir=args.val_dir,
            batch_size=args.batch_size,
            epochs=args.epochs,
            lr=args.lr,
            weight_decay=args.weight_decay
        )
        
        logger.info(f"Training completed successfully! Best validation accuracy: {best_acc:.4f}")
        
        # 保存最终模型
        final_model_path = os.path.join(args.output_dir, "illegal_breeding_final.pth")
        model.save_model(final_model_path)
        logger.info(f"Final model saved to: {final_model_path}")
        
    except Exception as e:
        logger.error(f"Training failed: {e}")
        import traceback
        logger.error(traceback.format_exc())

if __name__ == "__main__":
    main()