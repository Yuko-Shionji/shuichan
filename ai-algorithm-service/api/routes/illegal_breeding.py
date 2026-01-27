from fastapi import APIRouter, File, UploadFile, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any
import torch
from torchvision import transforms
from PIL import Image
import io
import os
import time
from loguru import logger

# 添加项目根目录到Python路径
import sys
sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), '../../')))

from src.models.illegal_breeding_model import IllegalBreedingModel

# 创建路由
router = APIRouter()

# 模型配置
MODEL_PATH = "models/illegal_breeding_optimized_best_all.pth"
DEVICE = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# 加载模型（全局单例）
logger.info(f"Loading illegal breeding detection model from: {MODEL_PATH}")
logger.info(f"Using device: {DEVICE}")

# 检查模型文件是否存在
if not os.path.exists(MODEL_PATH):
    logger.warning(f"Model file not found at: {MODEL_PATH}")
    logger.warning("Using a dummy model for testing")
    MODEL_LOADED = False
else:
    try:
        model = IllegalBreedingModel(device=DEVICE)
        model.load_model(MODEL_PATH)
        model.model.eval()
        MODEL_LOADED = True
        logger.info("Illegal breeding detection model loaded successfully")
    except Exception as e:
        logger.error(f"Failed to load model: {e}")
        MODEL_LOADED = False

# 定义请求和响应模型
class DetectionResult(BaseModel):
    class_name: str
    confidence: float
    bounding_box: Dict[str, int] = None
    timestamp: float

class BatchDetectionResult(BaseModel):
    results: List[DetectionResult]
    processing_time: float
    total_images: int

# 图像预处理
@router.post("/detect", summary="违规养殖识别", description="上传单张图像，识别是否存在违规养殖")
async def detect_illegal_breeding(file: UploadFile = File(...)):
    """单张图像违规养殖识别接口"""
    start_time = time.time()
    
    # 检查文件类型
    if not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="上传的文件必须是图像类型")
    
    try:
        # 读取图像文件
        image_bytes = await file.read()
        image = Image.open(io.BytesIO(image_bytes)).convert("RGB")
        logger.info(f"Received image: {file.filename}, size: {len(image_bytes)} bytes")
        
        if not MODEL_LOADED:
            # 使用模拟结果进行测试
            result = DetectionResult(
                class_name="illegal",
                confidence=0.95,
                bounding_box={"x1": 100, "y1": 200, "x2": 300, "y2": 400},
                timestamp=time.time()
            )
        else:
            # 图像预处理
            _, val_transforms = model.get_transforms()
            image_tensor = val_transforms(image).unsqueeze(0).to(DEVICE)
            
            # 模型预测
            with torch.no_grad():
                outputs = model.model(image_tensor)
                scores = torch.softmax(outputs, dim=1)
                _, pred = torch.max(outputs, 1)
            
            # 转换结果
            class_names = ["legal", "illegal"]
            class_name = class_names[pred.item()]
            confidence = scores[0][pred.item()].item()
            
            # 这里可以添加边界框检测逻辑
            bounding_box = {"x1": 100, "y1": 200, "x2": 300, "y2": 400}  # 示例边界框
            
            result = DetectionResult(
                class_name=class_name,
                confidence=confidence,
                bounding_box=bounding_box,
                timestamp=time.time()
            )
        
        processing_time = time.time() - start_time
        logger.info(f"Detection completed in {processing_time:.4f} seconds")
        
        return {
            "result": result,
            "processing_time": processing_time,
            "filename": file.filename
        }
        
    except Exception as e:
        logger.error(f"Error processing image: {e}")
        raise HTTPException(status_code=500, detail=f"图像处理失败: {str(e)}")

@router.post("/batch-detect", summary="批量违规养殖识别", description="上传多张图像，批量识别是否存在违规养殖")
async def batch_detect_illegal_breeding(files: List[UploadFile] = File(...)):
    """批量图像违规养殖识别接口"""
    start_time = time.time()
    
    if len(files) > 20:  # 限制批量处理数量
        raise HTTPException(status_code=400, detail="批量处理的图像数量不能超过20张")
    
    results = []
    
    for file in files:
        try:
            # 检查文件类型
            if not file.content_type.startswith("image/"):
                continue
            
            # 读取图像文件
            image_bytes = await file.read()
            image = Image.open(io.BytesIO(image_bytes)).convert("RGB")
            
            if not MODEL_LOADED:
                # 使用模拟结果进行测试
                detection_result = DetectionResult(
                    class_name="illegal",
                    confidence=0.95,
                    bounding_box={"x1": 100, "y1": 200, "x2": 300, "y2": 400},
                    timestamp=time.time()
                )
            else:
                # 图像预处理
                _, val_transforms = model.get_transforms()
                image_tensor = val_transforms(image).unsqueeze(0).to(DEVICE)
                
                # 模型预测
                with torch.no_grad():
                    outputs = model.model(image_tensor)
                    scores = torch.softmax(outputs, dim=1)
                    _, pred = torch.max(outputs, 1)
                
                # 转换结果
                class_names = ["legal", "illegal"]
                class_name = class_names[pred.item()]
                confidence = scores[0][pred.item()].item()
                
                # 这里可以添加边界框检测逻辑
                bounding_box = {"x1": 100, "y1": 200, "x2": 300, "y2": 400}  # 示例边界框
                
                detection_result = DetectionResult(
                    class_name=class_name,
                    confidence=confidence,
                    bounding_box=bounding_box,
                    timestamp=time.time()
                )
            
            results.append({
                "result": detection_result,
                "filename": file.filename
            })
            
        except Exception as e:
            logger.error(f"Error processing file {file.filename}: {e}")
            continue
    
    processing_time = time.time() - start_time
    logger.info(f"Batch detection completed: {len(results)}/{len(files)} images processed in {processing_time:.4f} seconds")
    
    return BatchDetectionResult(
        results=[r["result"] for r in results],
        processing_time=processing_time,
        total_images=len(results)
    )

@router.get("/model-info", summary="模型信息", description="获取违规养殖识别模型的详细信息")
async def get_model_info():
    """获取违规养殖识别模型信息接口"""
    return {
        "model_name": "违规养殖识别模型",
        "model_type": "ResNet50 CNN",
        "model_path": MODEL_PATH,
        "model_loaded": MODEL_LOADED,
        "device": str(DEVICE),
        "input_size": (224, 224),
        "output_classes": ["legal", "illegal"]
    }
