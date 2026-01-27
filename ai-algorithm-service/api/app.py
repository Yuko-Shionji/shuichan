from fastapi import FastAPI, File, UploadFile, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import List, Dict, Any
import uvicorn
import os
import time
from loguru import logger

# 配置日志
logger.add("logs/fastapi.log", rotation="500 MB", level="INFO")

# 创建FastAPI应用
app = FastAPI(
    title="AI算法服务接口",
    description="宁德市智能水产养殖AI算法服务API",
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc"
)

# 配置CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 在生产环境中应该设置具体的来源
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 健康检查接口
@app.get("/health", summary="健康检查", description="检查服务是否正常运行")
def health_check():
    return {
        "status": "healthy",
        "service": "AI Algorithm Service",
        "timestamp": time.time()
    }

# 服务信息接口
@app.get("/info", summary="服务信息", description="获取服务详细信息")
def service_info():
    return {
        "name": "AI Algorithm Service",
        "version": "1.0.0",
        "description": "宁德市智能水产养殖AI算法服务",
        "models": [
            {
                "name": "违规养殖识别",
                "type": "CNN (ResNet50)",
                "accuracy": "≥92%"
            },
            {
                "name": "病害预测",
                "type": "LSTM",
                "accuracy": "≥85%"
            }
        ]
    }

# 导入模型路由
<<<<<<< HEAD
from api.routes import illegal_breeding, disease_prediction, water_quality_prediction, fish_health_assessment, violation_detection, deepseek_chat
=======
from api.routes import illegal_breeding, disease_prediction
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0

# 注册路由
app.include_router(
    illegal_breeding.router,
    prefix="/api/v1/illegal-breeding",
    tags=["违规养殖识别"]
)

app.include_router(
    disease_prediction.router,
    prefix="/api/v1/disease-prediction",
    tags=["病害预测"]
)

<<<<<<< HEAD
app.include_router(
    water_quality_prediction.router,
    prefix="/api/v1/water-quality",
    tags=["水质预测预警"]
)

app.include_router(
    fish_health_assessment.router,
    prefix="/api/v1/fish-health",
    tags=["鱼群健康评估"]
)

app.include_router(
    violation_detection.router,
    prefix="/api/v1/violation-detection",
    tags=["违规行为识别"]
)

app.include_router(
    deepseek_chat.router,
    prefix="/api/v1/deepseek",
    tags=["DeepSeek智能问答"]
)

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
if __name__ == "__main__":
    # 启动服务
    logger.info("Starting AI Algorithm Service...")
    uvicorn.run(
        "api.app:app",
        host="0.0.0.0",
        port=8000,
        reload=False,
        workers=4,  # 根据GPU服务器配置调整
        log_level="info"
    )
