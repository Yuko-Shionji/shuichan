from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any
import time
from loguru import logger

# 创建路由
router = APIRouter()

# 定义数据模型
class MapPoint(BaseModel):
    id: int
    name: str
    location: str
    area: str
    type: str
    size: float
    detected_time: str
    status: str
    latitude: float
    longitude: float
    street: str
    details: Dict[str, Any] = None

class MapLayer(BaseModel):
    id: str
    name: str
    type: str
    visible: bool
    data: List[MapPoint] = []

class MapDataResponse(BaseModel):
    layers: List[MapLayer]
    timestamp: float
    total_points: int

# 模拟地图数据
MOCK_MAP_DATA = {
    "layers": [
        {
            "id": "illegal_breeding",
            "name": "违规养殖点",
            "type": "point",
            "visible": True,
            "data": [
                {
                    "id": 1,
                    "name": "恒兴惠州养殖基地",
                    "location": "惠州市惠阳区",
                    "area": "恒兴集团",
                    "type": "超范围养殖",
                    "size": 12.5,
                    "detected_time": "2024-01-15 08:30",
                    "status": "未处理",
                    "latitude": 22.7868,
                    "longitude": 114.3996,
                    "street": "惠州市惠阳区淡水街道",
                    "details": {
                        "violation_level": "严重",
                        "distance_to_coast": 2.5,
                        "farming_method": "网箱养殖"
                    }
                },
                {
                    "id": 2,
                    "name": "恒兴南沙养殖基地",
                    "location": "广州市南沙区",
                    "area": "恒兴集团",
                    "type": "非法网箱",
                    "size": 8.2,
                    "detected_time": "2024-01-14 14:20",
                    "status": "处理中",
                    "latitude": 22.6196,
                    "longitude": 113.5793,
                    "street": "广州市南沙区万顷沙镇",
                    "details": {
                        "violation_level": "中度",
                        "distance_to_coast": 1.8,
                        "farming_method": "网箱养殖"
                    }
                },
                {
                    "id": 3,
                    "name": "恒兴番禺养殖基地",
                    "location": "广州市番禺区",
                    "area": "恒兴集团",
                    "type": "无证养殖",
                    "size": 15.8,
                    "detected_time": "2024-01-13 11:45",
                    "status": "已处理",
                    "latitude": 22.6560,
                    "longitude": 113.4265,
                    "street": "广州市番禺区石楼镇",
                    "details": {
                        "violation_level": "轻度",
                        "distance_to_coast": 3.2,
                        "farming_method": "池塘养殖"
                    }
                },
                {
                    "id": 4,
                    "name": "太二河源东源工厂化基地",
                    "location": "河源市东源县",
                    "area": "太二集团",
                    "type": "禁养区养殖",
                    "size": 6.3,
                    "detected_time": "2024-01-12 09:15",
                    "status": "未处理",
                    "latitude": 23.7380,
                    "longitude": 114.7263,
                    "street": "河源市东源县仙塘镇",
                    "details": {
                        "violation_level": "严重",
                        "distance_to_coast": 0.5,
                        "farming_method": "工厂化养殖"
                    }
                },
                {
                    "id": 5,
                    "name": "太二佛山土塘养殖基地",
                    "location": "佛山市顺德区",
                    "area": "太二集团",
                    "type": "超密度养殖",
                    "size": 10.7,
                    "detected_time": "2024-01-11 16:40",
                    "status": "处理中",
                    "latitude": 22.8170,
                    "longitude": 113.2807,
                    "street": "佛山市顺德区杏坛镇",
                    "details": {
                        "violation_level": "中度",
                        "distance_to_coast": 4.0,
                        "farming_method": "土塘养殖"
                    }
                }
            ]
        },
        {
            "id": "legal_breeding",
            "name": "合法养殖点",
            "type": "point",
            "visible": False,
            "data": [
                {
                    "id": 6,
                    "name": "恒兴珠海合规养殖基地",
                    "location": "珠海市斗门区",
                    "area": "恒兴集团",
                    "type": "合规养殖",
                    "size": 25.0,
                    "detected_time": "2024-01-10 10:00",
                    "status": "正常",
                    "latitude": 22.2196,
                    "longitude": 113.2393,
                    "street": "珠海市斗门区白蕉镇",
                    "details": {
                        "violation_level": "无",
                        "distance_to_coast": 5.0,
                        "farming_method": "网箱养殖"
                    }
                }
            ]
        }
    ]
}

# 获取地图数据
@router.get("/data", summary="获取地图数据", description="获取包含所有图层的地图数据")
async def get_map_data():
    """获取地图数据接口"""
    try:
        layers = []
        total_points = 0
        
        for layer in MOCK_MAP_DATA["layers"]:
            layer_points = [MapPoint(**point) for point in layer["data"]]
            total_points += len(layer_points)
            
            layers.append(MapLayer(
                id=layer["id"],
                name=layer["name"],
                type=layer["type"],
                visible=layer["visible"],
                data=layer_points
            ))
        
        response = MapDataResponse(
            layers=layers,
            timestamp=time.time(),
            total_points=total_points
        )
        
        logger.info(f"Map data retrieved successfully: {total_points} points across {len(layers)} layers")
        return response
        
    except Exception as e:
        logger.error(f"Failed to get map data: {e}")
        raise HTTPException(status_code=500, detail="获取地图数据失败")

# 获取特定图层数据
@router.get("/layer/{layer_id}", summary="获取图层数据", description="获取指定图层的详细数据")
async def get_layer_data(layer_id: str):
    """获取指定图层数据接口"""
    try:
        layer_data = next((layer for layer in MOCK_MAP_DATA["layers"] if layer["id"] == layer_id), None)
        
        if not layer_data:
            raise HTTPException(status_code=404, detail="图层不存在")
        
        layer_points = [MapPoint(**point) for point in layer_data["data"]]
        
        layer = MapLayer(
            id=layer_data["id"],
            name=layer_data["name"],
            type=layer_data["type"],
            visible=layer_data["visible"],
            data=layer_points
        )
        
        logger.info(f"Layer data retrieved successfully: {layer_id} with {len(layer_points)} points")
        return layer
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Failed to get layer data: {e}")
        raise HTTPException(status_code=500, detail="获取图层数据失败")

# 更新图层可见性
@router.put("/layer/{layer_id}/visibility", summary="更新图层可见性", description="更新指定图层的可见性状态")
async def update_layer_visibility(layer_id: str, visible: bool):
    """更新图层可见性接口"""
    try:
        layer = next((l for l in MOCK_MAP_DATA["layers"] if l["id"] == layer_id), None)
        
        if not layer:
            raise HTTPException(status_code=404, detail="图层不存在")
        
        layer["visible"] = visible
        logger.info(f"Layer visibility updated: {layer_id} to {visible}")
        
        return {
            "success": True,
            "layer_id": layer_id,
            "visible": visible,
            "message": f"图层 '{layer['name']}' 的可见性已更新为 {'可见' if visible else '隐藏'}"
        }
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"Failed to update layer visibility: {e}")
        raise HTTPException(status_code=500, detail="更新图层可见性失败")

# 搜索地图点
@router.get("/search", summary="搜索地图点", description="根据关键词搜索地图点")
async def search_map_points(keyword: str, layer_id: str = None):
    """搜索地图点接口"""
    try:
        results = []
        
        layers_to_search = MOCK_MAP_DATA["layers"]
        if layer_id:
            layers_to_search = [layer for layer in layers_to_search if layer["id"] == layer_id]
        
        for layer in layers_to_search:
            for point in layer["data"]:
                if keyword.lower() in point["name"].lower() or \
                   keyword.lower() in point["location"].lower() or \
                   keyword.lower() in point["street"].lower():
                    results.append({
                        "layer_id": layer["id"],
                        "layer_name": layer["name"],
                        "point": MapPoint(**point)
                    })
        
        logger.info(f"Search completed: {len(results)} points found for keyword '{keyword}'")
        return {
            "results": results,
            "total": len(results),
            "keyword": keyword,
            "layer_id": layer_id
        }
        
    except Exception as e:
        logger.error(f"Failed to search map points: {e}")
        raise HTTPException(status_code=500, detail="搜索地图点失败")

# 获取图层统计信息
@router.get("/stats", summary="获取图层统计", description="获取各图层的统计信息")
async def get_map_stats():
    """获取地图统计信息接口"""
    try:
        stats = []
        
        for layer in MOCK_MAP_DATA["layers"]:
            layer_stats = {
                "layer_id": layer["id"],
                "layer_name": layer["name"],
                "total_points": len(layer["data"]),
                "visible": layer["visible"],
                "type": layer["type"],
                "status_distribution": {}
            }
            
            # 统计状态分布
            for point in layer["data"]:
                status = point["status"]
                layer_stats["status_distribution"][status] = layer_stats["status_distribution"].get(status, 0) + 1
            
            stats.append(layer_stats)
        
        logger.info(f"Map stats retrieved successfully: {len(stats)} layers")
        return {
            "stats": stats,
            "timestamp": time.time()
        }
        
    except Exception as e:
        logger.error(f"Failed to get map stats: {e}")
        raise HTTPException(status_code=500, detail="获取地图统计信息失败")
