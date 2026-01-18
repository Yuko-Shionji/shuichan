#!/usr/bin/env python3
"""
违规养殖识别模型评估脚本
"""
import argparse
import os
import torch
from src.models.illegal_breeding_model import IllegalBreedingModel, IllegalBreedingDataset
from torch.utils.data import DataLoader
from sklearn.metrics import classification_report, confusion_matrix, roc_curve, auc
import matplotlib.pyplot as plt
import seaborn as sns
from loguru import logger

def parse_args():
    """解析命令行参数"""
    parser = argparse.ArgumentParser(description='Evaluate illegal breeding detection model')
    parser.add_argument('--test_dir', type=str, required=True, help='Path to test data directory')
    parser.add_argument('--model_path', type=str, required=True, help='Path to trained model')
    parser.add_argument('--batch_size', type=int, default=32, help='Batch size')
    parser.add_argument('--gpu', type=int, default=0, help='GPU device index')
    parser.add_argument('--output_dir', type=str, default='results', help='Directory to save evaluation results')
    return parser.parse_args()

def plot_confusion_matrix(cm, classes, output_path):
    """绘制混淆矩阵"""
    plt.figure(figsize=(8, 6))
    sns.heatmap(cm, annot=True, fmt='d', cmap='Blues', xticklabels=classes, yticklabels=classes)
    plt.title('Confusion Matrix')
    plt.xlabel('Predicted Label')
    plt.ylabel('True Label')
    plt.tight_layout()
    plt.savefig(output_path, dpi=300)
    plt.close()

def plot_roc_curve(y_true, y_score, output_path):
    """绘制ROC曲线"""
    fpr, tpr, _ = roc_curve(y_true, y_score)
    roc_auc = auc(fpr, tpr)
    
    plt.figure(figsize=(8, 6))
    plt.plot(fpr, tpr, color='darkorange', lw=2, label=f'ROC curve (AUC = {roc_auc:.2f})')
    plt.plot([0, 1], [0, 1], color='navy', lw=2, linestyle='--')
    plt.xlim([0.0, 1.0])
    plt.ylim([0.0, 1.05])
    plt.xlabel('False Positive Rate')
    plt.ylabel('True Positive Rate')
    plt.title('Receiver Operating Characteristic (ROC) Curve')
    plt.legend(loc="lower right")
    plt.tight_layout()
    plt.savefig(output_path, dpi=300)
    plt.close()

def main():
    """主函数"""
    args = parse_args()
    
    # 设置日志
    logger.add("logs/evaluate_illegal_breeding.log", rotation="500 MB", level="INFO")
    logger.info("Starting illegal breeding detection model evaluation")
    logger.info(f"Command line arguments: {args}")
    
    # 检查输入
    if not os.path.exists(args.test_dir):
        logger.error(f"Test data directory not found: {args.test_dir}")
        return
    if not os.path.exists(args.model_path):
        logger.error(f"Model file not found: {args.model_path}")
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
    
    # 加载模型
    logger.info(f"Loading model from: {args.model_path}")
    model = IllegalBreedingModel(device=device)
    model.load_model(args.model_path)
    model.model.eval()
    
    # 加载测试数据
    _, val_transforms = model.get_transforms()
    test_dataset = IllegalBreedingDataset(args.test_dir, transform=val_transforms)
    test_loader = DataLoader(test_dataset, batch_size=args.batch_size, shuffle=False, num_workers=4)
    
    logger.info(f"Test dataset loaded with {len(test_dataset)} images")
    
    # 评估模型
    logger.info("Evaluating model performance...")
    
    all_labels = []
    all_preds = []
    all_scores = []
    
    with torch.no_grad():
        for images, labels in test_loader:
            images = images.to(device)
            labels = labels.to(device)
            
            outputs = model.model(images)
            scores = torch.softmax(outputs, dim=1)
            _, preds = torch.max(outputs, 1)
            
            all_labels.extend(labels.cpu().numpy())
            all_preds.extend(preds.cpu().numpy())
            all_scores.extend(scores.cpu().numpy())
    
    # 计算评估指标
    logger.info("Calculating evaluation metrics...")
    
    # 分类报告
    class_names = ['legal', 'illegal']
    report = classification_report(all_labels, all_preds, target_names=class_names, digits=4)
    logger.info(f"Classification Report:\n{report}")
    
    # 混淆矩阵
    cm = confusion_matrix(all_labels, all_preds)
    logger.info(f"Confusion Matrix:\n{cm}")
    
    # 保存结果
    logger.info(f"Saving evaluation results to: {args.output_dir}")
    
    # 保存分类报告
    with open(os.path.join(args.output_dir, 'classification_report.txt'), 'w') as f:
        f.write(report)
    
    # 保存混淆矩阵
    cm_path = os.path.join(args.output_dir, 'confusion_matrix.png')
    plot_confusion_matrix(cm, class_names, cm_path)
    logger.info(f"Confusion matrix saved to: {cm_path}")
    
    # 保存ROC曲线
    if len(class_names) == 2:
        y_score = [score[1] for score in all_scores]  # 取正类的概率
        roc_path = os.path.join(args.output_dir, 'roc_curve.png')
        plot_roc_curve(all_labels, y_score, roc_path)
        logger.info(f"ROC curve saved to: {roc_path}")
    
    # 检查是否达到目标准确率
    accuracy = sum(1 for true, pred in zip(all_labels, all_preds) if true == pred) / len(all_labels)
    logger.info(f"Overall Accuracy: {accuracy:.4f}")
    
    if accuracy >= 0.92:
        logger.success(f"✓ Target accuracy (≥92%) achieved! Current accuracy: {accuracy:.2%}")
    else:
        logger.warning(f"✗ Target accuracy (≥92%) not achieved. Current accuracy: {accuracy:.2%}")
    
    logger.info("Evaluation completed successfully!")

if __name__ == "__main__":
    main()