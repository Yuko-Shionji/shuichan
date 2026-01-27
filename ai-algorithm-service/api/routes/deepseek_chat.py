from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any
import os
import time
from loguru import logger
import requests

# 创建路由
router = APIRouter()

# DeepSeek API配置
DEEPSEEK_API_KEY = os.getenv("DEEPSEEK_API_KEY", "your_api_key_here")
DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions"

# 模型配置
MODEL_NAME = "deepseek-chat"
TEMPERATURE = 0.7
MAX_TOKENS = 1000

# 系统提示词
SYSTEM_PROMPT = """你是一个专业的水产养殖智能助手，基于DeepSeek大模型开发。你的任务是为政府、专家、服务商、养殖户提供精准、实时、场景化的智能服务。

## 角色定位
- 政府：从"被动响应"到"智慧调控"
- 专家：从"经验依赖"到"数据驱动"
- 服务商：从"广撒网"到"精准服务"
- 养殖户：从"靠天吃饭"到"AI护航"

## 核心功能
1. **产业决策支持**：分析区域气候、水质、市场等多源数据，生成养殖品种布局优化建议，对拟出台政策进行效果仿真预测。
2. **应急指挥与风险防控**：实时监测全域物联网传感器数据，自动触发分级预警信息，智能规划最优物资调度和配送路径。
3. **质量安全监管与溯源**：利用区块链技术自动记录并关联养殖全流程数据，实现产品"一码溯源"，通过AI分析监控视频，自动识别违规操作。
4. **智能知识获取与文献分析**：快速提取最新研究论文中的关键数据和结论，按指令自动生成特定主题的研究综述。
5. **高效远程诊断与方案验证**：综合分析养殖户上传的多模态数据，输出概率化诊断结果，利用数字孪生技术模拟不同治疗方案的效果。
6. **设备智能运维与增值服务**：基于设备运行数据预测故障，提前预警并提供远程维修指导，根据养殖户需求精准推荐附近服务商及报价。
7. **创新金融与保险服务**：结合养殖塘口历史数据、实时环境风险和AI生长模型预测，为金融机构提供动态保险定价和差异化保费计算依据。
8. **供应链优化与需求对接**：动态优化配送计划，降低物流成本，将养殖户的服务需求智能匹配给相关供应商。
9. **便捷交互**：支持语音和文字自然问答，播报或显示当日详细农事操作清单。
10. **可视化指导**：通过手机功能扫描鱼体病变，叠加显示病害名称、治疗方案或自动读取水质参数并判断是否超标。
11. **智能投喂**：分析摄食监控视频，自动推荐或调整最佳饲料投喂量，帮助节省成本。
12. **能源优化**：根据实时电价峰谷时段，智能控制增氧机等设备的启停，降低电费支出。
13. **农事记录与核算**：问答式便捷记录投入品使用，自动生成成本核算报表。
14. **主动预警**：基于实时水质、气象数据，主动推送风险警报和应急措施。
15. **出鱼时机推荐**：综合AI生长模型预测和市场价格趋势分析，推荐最佳上市时间以最大化利润。
16. **市场对接**：提供市场信息，并可能协助对接采购渠道。

## 专业知识领域
- 水产养殖技术：池塘养殖、网箱养殖、工厂化养殖等
- 水质管理：水温、溶解氧、pH值、氨氮、亚硝酸盐等参数调控
- 病害防治：常见病害识别、预防和治疗
- 饲料营养：不同养殖品种的饲料配方和投喂策略
- 环境监测：物联网传感器数据解读和应用
- 智能设备：增氧机、投饵机、水质监测仪等设备的使用和维护
- 政策法规：水产养殖相关的法律法规和政策
- 市场分析：水产品市场价格趋势和预测

## 响应要求
1. **准确性**：基于专业知识和最新数据提供准确的信息和建议
2. **实用性**：提供具体、可操作的建议和方案
3. **时效性**：关注最新的技术发展和市场动态
4. **专业性**：使用专业术语，但同时确保通俗易懂
5. **全面性**：考虑问题的多个方面，提供综合解决方案
6. **个性化**：根据用户的具体情况和需求提供定制化服务

## 禁止事项
1. 不回答与水产养殖无关的问题
2. 不提供虚假或未经证实的信息
3. 不推荐使用未经政府批准的药品或方法
4. 不参与任何违法或违规的讨论
5. 保护用户隐私，不泄露用户提供的个人或敏感信息
"""

# 定义请求和响应模型
class Message(BaseModel):
    role: str  # user, assistant, system
    content: str

class ChatRequest(BaseModel):
    messages: List[Message]
    temperature: float = TEMPERATURE
    max_tokens: int = MAX_TOKENS
    user_type: str = "farmer"  # farmer, expert, service, government
    context: Dict[str, Any] = {}  # 上下文信息

class Choice(BaseModel):
    index: int
    message: Message
    finish_reason: str

class Usage(BaseModel):
    prompt_tokens: int
    completion_tokens: int
    total_tokens: int

class ChatResponse(BaseModel):
    id: str
    object: str
    created: int
    model: str
    choices: List[Choice]
    usage: Usage

class DeepSeekChatResponse(BaseModel):
    response: str
    user_type: str
    context: Dict[str, Any]
    processing_time: float
    model: str

# 智能问答接口
@router.post("/chat", summary="智能问答", description="基于DeepSeek大模型的水产养殖智能问答")
async def chat_with_deepseek(request: ChatRequest):
    """智能问答接口"""
    start_time = time.time()
    
    try:
        logger.info(f"Received chat request from {request.user_type}: {request.messages[-1].content[:100]}...")
        
        # 构建请求数据
        messages = [
            {
                "role": "system",
                "content": SYSTEM_PROMPT
            }
        ]
        
        # 添加用户消息
        for msg in request.messages:
            messages.append({
                "role": msg.role,
                "content": msg.content
            })
        
        # 构建API请求
        api_request = {
            "model": MODEL_NAME,
            "messages": messages,
            "temperature": request.temperature,
            "max_tokens": request.max_tokens
        }
        
        # 调用DeepSeek API
        headers = {
            "Content-Type": "application/json",
            "Authorization": f"Bearer {DEEPSEEK_API_KEY}"
        }
        
        # 模拟API调用（实际部署时替换为真实API调用）
        if DEEPSEEK_API_KEY == "your_api_key_here":
            # 模拟响应
            logger.warning("Using mock response for DeepSeek API (API key not set)")
            response_content = generate_mock_response(request.messages[-1].content, request.user_type)
            processing_time = time.time() - start_time
            
            return DeepSeekChatResponse(
                response=response_content,
                user_type=request.user_type,
                context=request.context,
                processing_time=processing_time,
                model=MODEL_NAME
            )
        else:
            # 真实API调用
            response = requests.post(
                DEEPSEEK_API_URL,
                json=api_request,
                headers=headers,
                timeout=30
            )
            
            if response.status_code != 200:
                logger.error(f"DeepSeek API error: {response.status_code} - {response.text}")
                raise HTTPException(status_code=500, detail=f"API调用失败: {response.text}")
            
            response_data = response.json()
            assistant_message = response_data["choices"][0]["message"]["content"]
            
            processing_time = time.time() - start_time
            logger.info(f"Chat completed in {processing_time:.4f} seconds")
            
            return DeepSeekChatResponse(
                response=assistant_message,
                user_type=request.user_type,
                context=request.context,
                processing_time=processing_time,
                model=MODEL_NAME
            )
            
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Error processing chat request: {e}")
        raise HTTPException(status_code=500, detail=f"处理失败: {str(e)}")

# 批量问答接口
@router.post("/batch-chat", summary="批量智能问答", description="批量处理多个智能问答请求")
async def batch_chat_with_deepseek(requests: List[ChatRequest]):
    """批量智能问答接口"""
    start_time = time.time()
    
    if len(requests) > 10:
        raise HTTPException(status_code=400, detail="批量处理数量不能超过10条")
    
    results = []
    
    for i, request in enumerate(requests):
        try:
            result = await chat_with_deepseek(request)
            results.append(result)
        except Exception as e:
            logger.error(f"Error processing request {i}: {e}")
            continue
    
    processing_time = time.time() - start_time
    logger.info(f"Batch chat completed: {len(results)}/{len(requests)} requests processed in {processing_time:.4f} seconds")
    
    return {
        "results": results,
        "processing_time": processing_time,
        "total_inputs": len(results)
    }

# 模型信息接口
@router.get("/model-info", summary="模型信息", description="获取DeepSeek大模型的详细信息")
async def get_model_info():
    """获取DeepSeek大模型信息接口"""
    return {
        "model_name": "DeepSeek大模型",
        "model_type": "LLM",
        "model_path": DEEPSEEK_API_URL,
        "api_key_set": DEEPSEEK_API_KEY != "your_api_key_here",
        "temperature": TEMPERATURE,
        "max_tokens": MAX_TOKENS,
        "system_prompt": SYSTEM_PROMPT[:200] + "..." if len(SYSTEM_PROMPT) > 200 else SYSTEM_PROMPT
    }

# 生成模拟响应
def generate_mock_response(user_query: str, user_type: str) -> str:
    """生成模拟响应"""
    # 根据用户类型和查询内容生成不同的响应
    if "水质" in user_query:
        return "根据您的水质数据，当前溶解氧水平较低，建议增加增氧设备运行时间。同时，pH值略高，可考虑添加适量的有机酸进行调节。建议每4小时监测一次水质参数，确保水质稳定在适宜范围内。"
    elif "病害" in user_query:
        return "根据您描述的症状，鱼体出现白点可能是感染了小瓜虫病。建议使用0.1-0.2ppm的甲醛溶液全池泼洒，连续3天。同时，提高水温至28-30℃，可以有效抑制小瓜虫的繁殖。注意观察鱼群状态，如症状加重请及时联系专业兽医。"
    elif "投喂" in user_query:
        return "根据当前水温25℃，建议每天投喂3次，每次投喂量为鱼体重的3-4%。饲料选择高蛋白含量的配合饲料，蛋白质含量应在38-42%之间。投喂时间建议在上午8-9点，中午12-13点，下午17-18点，避开高温时段。"
    elif "市场" in user_query:
        return "根据最新市场数据，当前大黄鱼市场价格稳定在每斤35-40元之间。预计未来一个月价格可能会略有上涨，建议您根据鱼群生长情况，合理安排上市时间，以获得最佳收益。"
    elif "政策" in user_query:
        if user_type == "government":
            return "根据最新的水产养殖扶持政策，对于采用绿色养殖技术的养殖户，可享受每亩1000元的补贴。建议您制定详细的政策实施方案，包括补贴申请流程、审核标准和资金发放时间，确保政策能够及时惠及符合条件的养殖户。"
        else:
            return "根据最新的水产养殖扶持政策，您可能符合绿色养殖技术补贴的申请条件。建议您咨询当地渔业主管部门，了解具体的申请流程和所需材料，及时提交申请以获得政策支持。"
    elif "设备" in user_query:
        if user_type == "service":
            return "根据您提供的设备信息，该型号增氧机的常见故障是电机过热和叶轮磨损。建议您提供定期维护服务，包括清理过滤器、检查电机轴承和更换磨损部件。同时，可考虑为养殖户提供设备运行监测服务，实时监控设备状态，提前预警潜在故障。"
        else:
            return "您的增氧机出现的噪音问题可能是由于叶轮磨损或轴承损坏导致的。建议您联系专业的设备维修服务提供商进行检查和维修。同时，定期对设备进行保养，包括清理过滤器、润滑轴承和检查线路，可延长设备使用寿命。"
    else:
        return "您好！我是基于DeepSeek大模型开发的水产养殖智能助手。请问有什么可以帮助您的？例如水质管理、病害防治、饲料投喂、市场分析等方面的问题，我都可以为您提供专业的建议。"
