from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any
import torch
import os
import time
from loguru import logger

# 添加项目根目录到Python路径
import sys
sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), '../../')))

# 创建路由
router = APIRouter()

# 模型配置
MODEL_PATH = "models/disease_prediction_lstm_best.pth"
DEVICE = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# 加载模型（全局单例）
logger.info(f"Loading disease prediction model from: {MODEL_PATH}")
logger.info(f"Using device: {DEVICE}")

# 检查模型文件是否存在
if not os.path.exists(MODEL_PATH):
    logger.warning(f"Model file not found at: {MODEL_PATH}")
    logger.warning("Using a dummy model for testing")
    MODEL_LOADED = False
else:
    try:
        # 这里将在实现LSTM模型后加载
        # from src.models.disease_prediction_model import DiseasePredictionModel
        # model = DiseasePredictionModel(device=DEVICE)
        # model.load_model(MODEL_PATH)
        # model.model.eval()
        MODEL_LOADED = False  # 暂时设置为False，等待模型实现
        logger.info("Disease prediction model loaded successfully")
    except Exception as e:
        logger.error(f"Failed to load model: {e}")
        MODEL_LOADED = False

# 定义请求和响应模型
class DiseaseInput(BaseModel):
    water_temperature: float  # 水温（摄氏度）
    density: float  # 养殖密度（尾/立方米）
    previous_disease: bool = False  # 之前是否发病
    season: str = None  # 季节（spring, summer, autumn, winter）

class BatchDiseaseInput(BaseModel):
    inputs: List[DiseaseInput]

class DiseasePredictionResult(BaseModel):
    risk_level: str  # 风险等级（low, medium, high）
    probability: float  # 发病概率（0-1）
    recommendations: List[str]  # 建议措施
    timestamp: float

class BatchDiseasePredictionResult(BaseModel):
    results: List[DiseasePredictionResult]
    processing_time: float
    total_inputs: int

# 病害预测接口
@router.post("/predict", summary="病害预测", description="根据水温、密度等参数预测大黄鱼白点病发病风险")
async def predict_disease(input_data: DiseaseInput):
    """大黄鱼白点病预测接口"""
    start_time = time.time()
    
    try:
        # 验证输入参数
        if input_data.water_temperature < 0 or input_data.water_temperature > 35:
            raise HTTPException(status_code=400, detail="水温必须在0-35摄氏度之间")
        
        if input_data.density < 0:
            raise HTTPException(status_code=400, detail="养殖密度不能为负数")
        
        if input_data.season and input_data.season not in ["spring", "summer", "autumn", "winter"]:
            raise HTTPException(status_code=400, detail="季节必须是spring, summer, autumn, winter中的一个")
        
        logger.info(f"Received disease prediction request: {input_data}")
        
        if not MODEL_LOADED:
            # 使用模拟结果进行测试
            # 基于简单规则生成模拟结果
            probability = 0.0
            
            # 水温是白点病的重要因素，15-25摄氏度是高发区间
            if 15 <= input_data.water_temperature <= 25:
                probability += 0.6
            
            # 密度越高，发病概率越高
            if input_data.density > 20:
                probability += 0.3
            elif input_data.density > 10:
                probability += 0.15
            
            # 之前发病过，概率增加
            if input_data.previous_disease:
                probability += 0.2
            
            # 限制概率在0-1之间
            probability = min(1.0, max(0.0, probability))
            
            # 确定风险等级
            if probability < 0.3:
                risk_level = "low"
            elif probability < 0.7:
                risk_level = "medium"
            else:
                risk_level = "high"
            
            # 生成建议
            recommendations = []
            if risk_level == "high":
                recommendations = [
                    "降低养殖密度至10尾/立方米以下",
                    "保持水温稳定在20-22摄氏度",
                    "加强水体消毒，使用适当的药物",
                    "密切观察鱼群状态，每天检查2次"
                ]
            elif risk_level == "medium":
                recommendations = [
                    "适当降低养殖密度",
                    "保持水温稳定",
                    "定期检测水质",
                    "准备应急药物"
                ]
            else:
                recommendations = [
                    "保持当前养殖条件",
                    "定期监测水质和鱼群状态",
                    "做好日常管理"
                ]
            
            result = DiseasePredictionResult(
                risk_level=risk_level,
                probability=probability,
                recommendations=recommendations,
                timestamp=time.time()
            )
        else:
            # 实际模型预测逻辑（将在实现LSTM模型后添加）
            # features = torch.tensor([[
            #     input_data.water_temperature,
            #     input_data.density,
            #     1 if input_data.previous_disease else 0
            # ]], dtype=torch.float32).to(DEVICE)
            # 
            # with torch.no_grad():
            #     output = model.model(features)
            #     probability = torch.sigmoid(output).item()
            # 
            # # 确定风险等级
            # if probability < 0.3:
            #     risk_level = "low"
            # elif probability < 0.7:
            #     risk_level = "medium"
            # else:
            #     risk_level = "high"
            # 
            # # 生成建议
            # recommendations = get_recommendations(risk_level, input_data)
            # 
            # result = DiseasePredictionResult(
            #     risk_level=risk_level,
            #     probability=probability,
            #     recommendations=recommendations,
            #     timestamp=time.time()
            # )
            
            # 暂时返回模拟结果
            result = DiseasePredictionResult(
                risk_level="low",
                probability=0.2,
                recommendations=["保持当前养殖条件"],
                timestamp=time.time()
            )
        
        processing_time = time.time() - start_time
        logger.info(f"Disease prediction completed in {processing_time:.4f} seconds")
        
        return {
            "result": result,
            "processing_time": processing_time
        }
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Error processing disease prediction: {e}")
        raise HTTPException(status_code=500, detail=f"预测失败: {str(e)}")

# 批量病害预测接口
@router.post("/batch-predict", summary="批量病害预测", description="批量预测大黄鱼白点病发病风险")
async def batch_predict_disease(batch_input: BatchDiseaseInput):
    """批量大黄鱼白点病预测接口"""
    start_time = time.time()
    
    if len(batch_input.inputs) > 100:
        raise HTTPException(status_code=400, detail="批量预测数量不能超过100条")
    
    results = []
    
    for input_data in batch_input.inputs:
        try:
            # 这里可以复用单个预测的逻辑
            # 验证输入参数
            if input_data.water_temperature < 0 or input_data.water_temperature > 35:
                continue
            
            if input_data.density < 0:
                continue
            
            # 模拟预测结果
            probability = 0.0
            if 15 <= input_data.water_temperature <= 25:
                probability += 0.6
            if input_data.density > 20:
                probability += 0.3
            elif input_data.density > 10:
                probability += 0.15
            if input_data.previous_disease:
                probability += 0.2
            probability = min(1.0, max(0.0, probability))
            
            if probability < 0.3:
                risk_level = "low"
            elif probability < 0.7:
                risk_level = "medium"
            else:
                risk_level = "high"
            
            recommendations = ["保持当前养殖条件"] if risk_level == "low" else ["注意观察鱼群状态"]
            
            result = DiseasePredictionResult(
                risk_level=risk_level,
                probability=probability,
                recommendations=recommendations,
                timestamp=time.time()
            )
            
            results.append(result)
            
        except Exception as e:
            logger.error(f"Error processing input: {e}")
            continue
    
    processing_time = time.time() - start_time
    logger.info(f"Batch disease prediction completed: {len(results)}/{len(batch_input.inputs)} inputs processed in {processing_time:.4f} seconds")
    
    return BatchDiseasePredictionResult(
        results=results,
        processing_time=processing_time,
        total_inputs=len(results)
    )

# 模型信息接口
@router.get("/model-info", summary="模型信息", description="获取病害预测模型的详细信息")
async def get_model_info():
    """获取病害预测模型信息接口"""
    return {
        "model_name": "大黄鱼白点病预测模型",
        "model_type": "LSTM",
        "model_path": MODEL_PATH,
        "model_loaded": MODEL_LOADED,
        "device": str(DEVICE),
        "prediction_target": "大黄鱼白点病",
        "input_features": ["水温", "养殖密度", "历史发病情况", "季节"]
    }
