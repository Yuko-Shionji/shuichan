import json
import os
from typing import Dict, List, Optional, Any

class SpeciesConfigService:
    """
    品种专属配置服务类，用于加载和管理：
    1. 环境阈值配置
    2. 病害库配置
    3. 投喂策略配置
    """
    
    def __init__(self):
        # 修复配置文件路径：从 src/services/ 上两级到 ai-algorithm-service/config/
        self.config_dir = os.path.join(os.path.dirname(__file__), '../../config')
        # 打印完整路径进行调试
        print(f"配置文件目录: {os.path.abspath(self.config_dir)}")
        self.environment_thresholds: Dict[str, Any] = {}
        self.disease_database: Dict[str, Any] = {}
        self.feeding_strategies: Dict[str, Any] = {}
        
        # 加载所有配置文件
        self._load_all_configs()
    
    def _load_all_configs(self) -> None:
        """加载所有品种配置文件"""
        try:
            self.environment_thresholds = self._load_config('species_environment_thresholds.json')
            self.disease_database = self._load_config('species_disease_database.json')
            self.feeding_strategies = self._load_config('species_feeding_strategy.json')
            print("所有品种配置文件加载成功")
        except Exception as e:
            print(f"加载配置文件失败: {e}")
    
    def _load_config(self, filename: str) -> Dict[str, Any]:
        """加载单个配置文件"""
        config_path = os.path.join(self.config_dir, filename)
        if not os.path.exists(config_path):
            raise FileNotFoundError(f"配置文件不存在: {config_path}")
        
        with open(config_path, 'r', encoding='utf-8') as f:
            return json.load(f)
    
    # -------------------------- 环境阈值相关方法 --------------------------
    
    def get_environment_thresholds(self, species_id: str) -> Optional[Dict[str, Any]]:
        """获取指定品种的环境阈值配置"""
        for species in self.environment_thresholds.get('species', []):
            if species['species_id'] == species_id:
                return species.get('environment_thresholds', {})
        return None
    
    def get_temperature_threshold(self, species_id: str) -> Optional[Dict[str, float]]:
        """获取指定品种的水温阈值"""
        thresholds = self.get_environment_thresholds(species_id)
        if thresholds:
            return thresholds.get('temperature', {})
        return None
    
    def check_temperature_suitability(self, species_id: str, temperature: float) -> Dict[str, Any]:
        """检查水温是否适合指定品种"""
        temp_threshold = self.get_temperature_threshold(species_id)
        if not temp_threshold:
            return {'suitable': None, 'message': '未找到该品种的水温阈值配置'}
        
        min_temp = temp_threshold.get('min', 0.0)
        max_temp = temp_threshold.get('max', 100.0)
        
        if temperature >= min_temp and temperature <= max_temp:
            if 'optimum_min' in temp_threshold and 'optimum_max' in temp_threshold:
                if temperature >= temp_threshold['optimum_min'] and temperature <= temp_threshold['optimum_max']:
                    return {'suitable': True, 'optimal': True, 'message': '水温处于最适范围'}
                else:
                    return {'suitable': True, 'optimal': False, 'message': '水温处于适宜范围但非最适'}
            return {'suitable': True, 'optimal': None, 'message': '水温处于适宜范围'}
        else:
            return {'suitable': False, 'optimal': False, 'message': '水温超出适宜范围'}
    
    # -------------------------- 病害库相关方法 --------------------------
    
    def get_species_diseases(self, species_id: str) -> Optional[List[Dict[str, Any]]]:
        """获取指定品种的所有病害信息"""
        for species_diseases in self.disease_database.get('species_diseases', []):
            if species_diseases['species_id'] == species_id:
                return species_diseases.get('diseases', [])
        return None
    
    def get_disease_info(self, species_id: str, disease_id: str) -> Optional[Dict[str, Any]]:
        """获取指定品种的特定病害信息"""
        diseases = self.get_species_diseases(species_id)
        if diseases:
            for disease in diseases:
                if disease['disease_id'] == disease_id:
                    return disease
        return None
    
    def search_diseases_by_symptom(self, species_id: str, symptom: str) -> List[Dict[str, Any]]:
        """根据症状搜索指定品种的可能病害"""
        diseases = self.get_species_diseases(species_id)
        if not diseases:
            return []
        
        matching_diseases = []
        symptom_lower = symptom.lower()
        
        for disease in diseases:
            for s in disease.get('symptoms', []):
                if symptom_lower in s.lower():
                    matching_diseases.append(disease)
                    break
        
        return matching_diseases
    
    # -------------------------- 投喂策略相关方法 --------------------------
    
    def get_feeding_strategy(self, species_id: str, growth_stage: str = 'adult') -> Optional[Dict[str, Any]]:
        """获取指定品种指定生长阶段的投喂策略"""
        for species_feeding in self.feeding_strategies.get('species_feeding', []):
            if species_feeding['species_id'] == species_id:
                strategies = species_feeding.get('feeding_strategies', {})
                return strategies.get(growth_stage, None)
        return None
    
    def calculate_feeding_amount(self, species_id: str, total_weight: float, growth_stage: str = 'adult') -> Optional[float]:
        """计算指定品种的投喂量"""
        strategy = self.get_feeding_strategy(species_id, growth_stage)
        if not strategy:
            return None
        
        feeding_rate = strategy.get('feeding_rate', 0.0)
        return (total_weight * feeding_rate) / 100.0
    
    def get_feeding_frequency(self, species_id: str, temperature: float, growth_stage: str = 'adult') -> Optional[int]:
        """根据水温和生长阶段获取投喂频率"""
        strategy = self.get_feeding_strategy(species_id, growth_stage)
        if not strategy:
            return None
        
        frequency_map = strategy.get('feeding_frequency', {})
        for temp_range, frequency in frequency_map.items():
            try:
                min_temp, max_temp = map(float, temp_range.split('-'))
                if temperature >= min_temp and temperature <= max_temp:
                    return int(frequency)
            except ValueError:
                continue
        
        return None
    
    # -------------------------- 通用方法 --------------------------
    
    def get_all_species_ids(self) -> List[str]:
        """获取所有配置的品种ID"""
        species_ids = set()
        
        # 从环境阈值中获取
        for species in self.environment_thresholds.get('species', []):
            species_ids.add(species['species_id'])
        
        # 从病害库中获取
        for species_diseases in self.disease_database.get('species_diseases', []):
            species_ids.add(species_diseases['species_id'])
        
        # 从投喂策略中获取
        for species_feeding in self.feeding_strategies.get('species_feeding', []):
            species_ids.add(species_feeding['species_id'])
        
        return sorted(list(species_ids))
    
    def get_species_name(self, species_id: str) -> Optional[str]:
        """根据品种ID获取品种名称"""
        # 从环境阈值中查找
        for species in self.environment_thresholds.get('species', []):
            if species['species_id'] == species_id:
                return species['species_name']
        
        # 从病害库中查找
        for species_diseases in self.disease_database.get('species_diseases', []):
            if species_diseases['species_id'] == species_id:
                return species_diseases['species_name']
        
        # 从投喂策略中查找
        for species_feeding in self.feeding_strategies.get('species_feeding', []):
            if species_feeding['species_id'] == species_id:
                return species_feeding['species_name']
        
        return None


# 单例模式
_species_config_service = None

def get_species_config_service() -> SpeciesConfigService:
    """获取品种配置服务实例"""
    global _species_config_service
    if _species_config_service is None:
        _species_config_service = SpeciesConfigService()
    return _species_config_service


# 测试代码（仅当直接运行时执行）
if __name__ == "__main__":
    service = SpeciesConfigService()
    
    # 测试环境阈值
    print("\n=== 环境阈值测试 ===")
    yellow_croaker_temp = service.get_temperature_threshold('LARGE_YELLOW_CROAKER')
    print(f"大黄鱼水温阈值: {yellow_croaker_temp}")
    
    # 测试水温适宜性
    test_temp = 25.0
    result = service.check_temperature_suitability('LARGE_YELLOW_CROAKER', test_temp)
    print(f"大黄鱼在{test_temp}°C的水温适宜性: {result}")
    
    # 测试病害库
    print("\n=== 病害库测试 ===")
    yellow_croaker_diseases = service.get_species_diseases('LARGE_YELLOW_CROAKER')
    if yellow_croaker_diseases:
        print(f"大黄鱼病害数量: {len(yellow_croaker_diseases)}")
        print(f"第一个病害: {yellow_croaker_diseases[0]['disease_name']}")
    
    # 测试投喂策略
    print("\n=== 投喂策略测试 ===")
    feeding_strategy = service.get_feeding_strategy('LARGE_YELLOW_CROAKER', 'adult')
    print(f"大黄鱼成鱼期投喂策略: {feeding_strategy}")
    
    # 测试投喂量计算
    total_weight = 1000.0  # 1000kg
    feeding_amount = service.calculate_feeding_amount('LARGE_YELLOW_CROAKER', total_weight)
    print(f"1000kg大黄鱼成鱼期投喂量: {feeding_amount}kg")
    
    # 测试所有品种ID
    print("\n=== 所有品种测试 ===")
    all_species = service.get_all_species_ids()
    print(f"所有配置的品种: {all_species}")
    
    for species_id in all_species:
        species_name = service.get_species_name(species_id)
        print(f"{species_id}: {species_name}")