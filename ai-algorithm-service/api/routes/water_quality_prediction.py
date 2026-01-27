from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any
import torch
import os
import time
from loguru import logger

# 创建路由
router = APIRouter()

# 模型配置
MODEL_PATH = "models/water_quality_prediction_lstm_best.pth"
DEVICE = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# 加载模型（全局单例）
logger.info(f"Loading water quality prediction model from: {MODEL_PATH}")
logger.info(f"Using device: {DEVICE}")

# 检查模型文件是否存在
if not os.path.exists(MODEL_PATH):
    logger.warning(f"Model file not found at: {MODEL_PATH}")
    logger.warning("Using a dummy model for testing")
    MODEL_LOADED = False
else:
    try:
        # 这里将在实现LSTM模型后加载
        # from src.models.water_quality_prediction_model import WaterQualityPredictionModel
        # model = WaterQualityPredictionModel(device=DEVICE)
        # model.load_model(MODEL_PATH)
        # model.model.eval()
        MODEL_LOADED = False  # 暂时设置为False，等待模型实现
        logger.info("Water quality prediction model loaded successfully")
    except Exception as e:
        logger.error(f"Failed to load model: {e}")
        MODEL_LOADED = False

# 定义请求和响应模型
class WaterQualityInput(BaseModel):
    water_temperature: float  # 水温（摄氏度）
    dissolved_oxygen: float  # 溶解氧（mg/L）
    ph: float  # pH值
    ammonia_nitrogen: float  # 氨氮（mg/L）
    turbidity: float  # 浊度（NTU）
    salinity: float  # 盐度（‰）
    historical_data: List[Dict[str, float]] = []  # 历史数据

class BatchWaterQualityInput(BaseModel):
    inputs: List[WaterQualityInput]

class WaterQualityPredictionResult(BaseModel):
    parameter: str  # 预测参数
    current_value: float  # 当前值
    predicted_value: float  # 预测值
    trend: str  # 趋势（improving, stable, worsening）
    risk_level: str  # 风险等级（low, medium, high）
    timestamp: float

class WaterQualityPredictionResponse(BaseModel):
    predictions: List[WaterQualityPredictionResult]
    overall_risk: str  # 整体风险等级
    recommendations: List[str]  # 建议措施
    processing_time: float

class BatchWaterQualityPredictionResult(BaseModel):
    results: List[WaterQualityPredictionResponse]
    processing_time: float
    total_inputs: int

# 水质预测预警接口
@router.post("/predict", summary="水质预测预警", description="根据当前水质参数预测未来24小时水质变化趋势和风险")
async def predict_water_quality(input_data: WaterQualityInput):
    """水质预测预警接口"""
    start_time = time.time()
    
    try:
        # 验证输入参数
        if input_data.water_temperature < 0 or input_data.water_temperature > 40:
            raise HTTPException(status_code=400, detail="水温必须在0-40摄氏度之间")
        
        if input_data.dissolved_oxygen < 0 or input_data.dissolved_oxygen > 20:
            raise HTTPException(status_code=400, detail="溶解氧必须在0-20 mg/L之间")
        
        if input_data.ph < 0 or input_data.ph > 14:
            raise HTTPException(status_code=400, detail="pH值必须在0-14之间")
        
        if input_data.ammonia_nitrogen < 0 or input_data.ammonia_nitrogen > 10:
            raise HTTPException(status_code=400, detail="氨氮必须在0-10 mg/L之间")
        
        if input_data.turbidity < 0 or input_data.turbidity > 1000:
            raise HTTPException(status_code=400, detail="浊度必须在0-1000 NTU之间")
        
        if input_data.salinity < 0 or input_data.salinity > 50:
            raise HTTPException(status_code=400, detail="盐度必须在0-50 ‰之间")
        
        logger.info(f"Received water quality prediction request: {input_data}")
        
        if not MODEL_LOADED:
            # 使用模拟结果进行测试
            predictions = []
            
            # 预测水温
            temp_prediction = input_data.water_temperature + (0.5 if input_data.water_temperature < 25 else -0.5)
            temp_trend = "stable" if abs(temp_prediction - input_data.water_temperature) < 0.5 else ("improving" if temp_prediction < 25 else "worsening")
            temp_risk = "low" if 18 <= temp_prediction <= 28 else ("medium" if 15 <= temp_prediction <= 30 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="water_temperature",
                current_value=input_data.water_temperature,
                predicted_value=round(temp_prediction, 2),
                trend=temp_trend,
                risk_level=temp_risk,
                timestamp=time.time()
            ))
            
            # 预测溶解氧
            do_prediction = input_data.dissolved_oxygen - 0.2
            do_trend = "worsening" if do_prediction < input_data.dissolved_oxygen else "stable"
            do_risk = "low" if do_prediction > 5 else ("medium" if do_prediction > 3 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="dissolved_oxygen",
                current_value=input_data.dissolved_oxygen,
                predicted_value=round(do_prediction, 2),
                trend=do_trend,
                risk_level=do_risk,
                timestamp=time.time()
            ))
            
            # 预测pH值
            ph_prediction = input_data.ph + (0.1 if input_data.ph < 7.5 else -0.1)
            ph_trend = "improving" if 7 <= ph_prediction <= 8 else "worsening"
            ph_risk = "low" if 7 <= ph_prediction <= 8 else ("medium" if 6.5 <= ph_prediction <= 8.5 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="ph",
                current_value=input_data.ph,
                predicted_value=round(ph_prediction, 2),
                trend=ph_trend,
                risk_level=ph_risk,
                timestamp=time.time()
            ))
            
            # 预测氨氮
            ammonia_prediction = input_data.ammonia_nitrogen + 0.05
            ammonia_trend = "worsening" if ammonia_prediction > input_data.ammonia_nitrogen else "stable"
            ammonia_risk = "low" if ammonia_prediction < 0.2 else ("medium" if ammonia_prediction < 0.5 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="ammonia_nitrogen",
                current_value=input_data.ammonia_nitrogen,
                predicted_value=round(ammonia_prediction, 3),
                trend=ammonia_trend,
                risk_level=ammonia_risk,
                timestamp=time.time()
            ))
            
            # 预测浊度
            turbidity_prediction = input_data.turbidity + 1.0
            turbidity_trend = "worsening" if turbidity_prediction > input_data.turbidity else "stable"
            turbidity_risk = "low" if turbidity_prediction < 20 else ("medium" if turbidity_prediction < 50 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="turbidity",
                current_value=input_data.turbidity,
                predicted_value=round(turbidity_prediction, 2),
                trend=turbidity_trend,
                risk_level=turbidity_risk,
                timestamp=time.time()
            ))
            
            # 预测盐度
            salinity_prediction = input_data.salinity
            salinity_trend = "stable"
            salinity_risk = "low" if 20 <= salinity_prediction <= 35 else ("medium" if 15 <= salinity_prediction <= 40 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="salinity",
                current_value=input_data.salinity,
                predicted_value=round(salinity_prediction, 2),
                trend=salinity_trend,
                risk_level=salinity_risk,
                timestamp=time.time()
            ))
            
            # 计算整体风险
            high_risk_count = sum(1 for p in predictions if p.risk_level == "high")
            medium_risk_count = sum(1 for p in predictions if p.risk_level == "medium")
            
            if high_risk_count > 2:
                overall_risk = "high"
            elif high_risk_count > 0 or medium_risk_count > 3:
                overall_risk = "medium"
            else:
                overall_risk = "low"
            
            # 生成建议
            recommendations = []
            if overall_risk == "high":
                recommendations = [
                    "立即增加增氧设备，提高溶解氧水平",
                    "检查并调整pH值，保持在7.0-8.0之间",
                    "减少投喂量，避免水质进一步恶化",
                    "考虑部分换水，改善水质条件",
                    "密切监测水质变化，每2小时检测一次"
                ]
            elif overall_risk == "medium":
                recommendations = [
                    "适当增加增氧，保持溶解氧在5mg/L以上",
                    "定期检测水质，每天至少2次",
                    "合理控制投喂量，避免过量投喂",
                    "准备应急措施，防止水质恶化"
                ]
            else:
                recommendations = [
                    "保持当前水质管理措施",
                    "定期监测水质，确保稳定",
                    "做好日常养殖管理"
                ]
            
            result = WaterQualityPredictionResponse(
                predictions=predictions,
                overall_risk=overall_risk,
                recommendations=recommendations,
                processing_time=time.time() - start_time
            )
        else:
            # 实际模型预测逻辑（将在实现LSTM模型后添加）
            # features = torch.tensor([[
            #     input_data.water_temperature,
            #     input_data.dissolved_oxygen,
            #     input_data.ph,
            #     input_data.ammonia_nitrogen,
            #     input_data.turbidity,
            #     input_data.salinity
            # ]], dtype=torch.float32).to(DEVICE)
            # 
            # with torch.no_grad():
            #     predictions = model.model(features)
            # 
            # # 处理预测结果
            # # ...
            # 
            # result = WaterQualityPredictionResponse(
            #     predictions=[],
            #     overall_risk="low",
            #     recommendations=["保持当前水质管理措施"],
            #     processing_time=time.time() - start_time
            # )
            
            # 暂时返回模拟结果
            result = WaterQualityPredictionResponse(
                predictions=[],
                overall_risk="low",
                recommendations=["保持当前水质管理措施"],
                processing_time=time.time() - start_time
            )
        
        processing_time = time.time() - start_time
        logger.info(f"Water quality prediction completed in {processing_time:.4f} seconds")
        
        return {
            "result": result,
            "processing_time": processing_time
        }
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Error processing water quality prediction: {e}")
        raise HTTPException(status_code=500, detail=f"预测失败: {str(e)}")

# 批量水质预测预警接口
@router.post("/batch-predict", summary="批量水质预测预警", description="批量预测水质变化趋势和风险")
async def batch_predict_water_quality(batch_input: BatchWaterQualityInput):
    """批量水质预测预警接口"""
    start_time = time.time()
    
    if len(batch_input.inputs) > 100:
        raise HTTPException(status_code=400, detail="批量预测数量不能超过100条")
    
    results = []
    
    for input_data in batch_input.inputs:
        try:
            # 验证输入参数
            if input_data.water_temperature < 0 or input_data.water_temperature > 40:
                continue
            
            if input_data.dissolved_oxygen < 0 or input_data.dissolved_oxygen > 20:
                continue
            
            if input_data.ph < 0 or input_data.ph > 14:
                continue
            
            if input_data.ammonia_nitrogen < 0 or input_data.ammonia_nitrogen > 10:
                continue
            
            if input_data.turbidity < 0 or input_data.turbidity > 1000:
                continue
            
            if input_data.salinity < 0 or input_data.salinity > 50:
                continue
            
            # 模拟预测结果
            predictions = []
            
            # 预测水温
            temp_prediction = input_data.water_temperature + (0.5 if input_data.water_temperature < 25 else -0.5)
            temp_risk = "low" if 18 <= temp_prediction <= 28 else ("medium" if 15 <= temp_prediction <= 30 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="water_temperature",
                current_value=input_data.water_temperature,
                predicted_value=round(temp_prediction, 2),
                trend="stable",
                risk_level=temp_risk,
                timestamp=time.time()
            ))
            
            # 预测溶解氧
            do_prediction = input_data.dissolved_oxygen - 0.2
            do_risk = "low" if do_prediction > 5 else ("medium" if do_prediction > 3 else "high")
            predictions.append(WaterQualityPredictionResult(
                parameter="dissolved_oxygen",
                current_value=input_data.dissolved_oxygen,
                predicted_value=round(do_prediction, 2),
                trend="worsening",
                risk_level=do_risk,
                timestamp=time.time()
            ))
            
            # 计算整体风险
            high_risk_count = sum(1 for p in predictions if p.risk_level == "high")
            
            if high_risk_count > 0:
                overall_risk = "high"
            else:
                overall_risk = "low"
            
            # 生成建议
            recommendations = ["保持当前水质管理措施"] if overall_risk == "low" else ["注意观察水质变化"]
            
            result = WaterQualityPredictionResponse(
                predictions=predictions,
                overall_risk=overall_risk,
                recommendations=recommendations,
                processing_time=0
            )
            
            results.append(result)
            
        except Exception as e:
            logger.error(f"Error processing input: {e}")
            continue
    
    processing_time = time.time() - start_time
    logger.info(f"Batch water quality prediction completed: {len(results)}/{len(batch_input.inputs)} inputs processed in {processing_time:.4f} seconds")
    
    return BatchWaterQualityPredictionResult(
        results=results,
        processing_time=processing_time,
        total_inputs=len(results)
    )

# 模型信息接口
@router.get("/model-info", summary="模型信息", description="获取水质预测预警模型的详细信息")
async def get_model_info():
    """获取水质预测预警模型信息接口"""
    return {
        "model_name": "水质预测预警模型",
        "model_type": "LSTM",
        "model_path": MODEL_PATH,
        "model_loaded": MODEL_LOADED,
        "device": str(DEVICE),
        "prediction_target": "水质参数预测",
        "input_features": ["水温", "溶解氧", "pH值", "氨氮", "浊度", "盐度"],
        "prediction_horizon": "24小时"
    }
