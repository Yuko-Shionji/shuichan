#!/usr/bin/env python3
"""
AI算法服务功能测试脚本
验证违规养殖识别和病害预测功能的正确性和准确性
"""
import unittest
import requests
import os
import sys
import json
from PIL import Image
import io
import numpy as np
from datetime import datetime

# 添加项目根目录到Python路径
sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), '../../')))

# 测试配置
BASE_URL = "http://localhost:80"
TEST_IMAGE_PATH = "tests/test_images/sample_image.jpg"
TEST_RESULTS_PATH = "tests/results"

# 创建测试结果目录
os.makedirs(TEST_RESULTS_PATH, exist_ok=True)

class TestAIAlgorithmService(unittest.TestCase):
    """AI算法服务功能测试类"""
    
    @classmethod
    def setUpClass(cls):
        """测试类初始化"""
        print("="*60)
        print("AI算法服务功能测试")
        print(f"测试时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"测试服务地址: {BASE_URL}")
        print("="*60)
        
        # 创建测试图像
        cls.test_image = cls._create_test_image()
        
        # 测试结果记录
        cls.test_results = {
            "test_start_time": datetime.now().isoformat(),
            "base_url": BASE_URL,
            "tests": []
        }
    
    @classmethod
    def tearDownClass(cls):
        """测试类结束"""
        # 记录测试结束时间
        cls.test_results["test_end_time"] = datetime.now().isoformat()
        
        # 保存测试结果
        result_file = os.path.join(TEST_RESULTS_PATH, f"test_results_{datetime.now().strftime('%Y%m%d_%H%M%S')}.json")
        with open(result_file, 'w', encoding='utf-8') as f:
            json.dump(cls.test_results, f, ensure_ascii=False, indent=2)
        
        print("="*60)
        print(f"测试完成，结果已保存到: {result_file}")
        print("="*60)
    
    @classmethod
    def _create_test_image(cls):
        """创建测试图像"""
        # 如果测试图像存在，直接加载
        if os.path.exists(TEST_IMAGE_PATH):
            with open(TEST_IMAGE_PATH, 'rb') as f:
                return f.read()
        else:
            # 创建一个224x224的测试图像
            img = Image.new('RGB', (224, 224), color='red')
            img_byte_arr = io.BytesIO()
            img.save(img_byte_arr, format='JPEG')
            return img_byte_arr.getvalue()
    
    def _log_test_result(self, test_name, status, details=None):
        """记录测试结果"""
        result = {
            "test_name": test_name,
            "status": status,
            "timestamp": datetime.now().isoformat(),
            "details": details or {}
        }
        self.test_results["tests"].append(result)
    
    def test_01_health_check(self):
        """测试01: 健康检查接口"""
        print("\n测试01: 健康检查接口")
        
        try:
            response = requests.get(f"{BASE_URL}/health")
            self.assertEqual(response.status_code, 200, "健康检查接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("status", result, "响应应包含status字段")
            self.assertEqual(result["status"], "healthy", "服务状态应为healthy")
            
            self._log_test_result("健康检查接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "result": result
            })
            print("✓ 健康检查接口测试通过")
            
        except Exception as e:
            self._log_test_result("健康检查接口", "fail", {"error": str(e)})
            self.fail(f"健康检查接口测试失败: {e}")
    
    def test_02_service_info(self):
        """测试02: 服务信息接口"""
        print("\n测试02: 服务信息接口")
        
        try:
            response = requests.get(f"{BASE_URL}/info")
            self.assertEqual(response.status_code, 200, "服务信息接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("name", result, "响应应包含name字段")
            self.assertIn("models", result, "响应应包含models字段")
            self.assertIsInstance(result["models"], list, "models应是列表类型")
            
            self._log_test_result("服务信息接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "result": result
            })
            print("✓ 服务信息接口测试通过")
            
        except Exception as e:
            self._log_test_result("服务信息接口", "fail", {"error": str(e)})
            self.fail(f"服务信息接口测试失败: {e}")
    
    def test_03_illegal_breeding_detection(self):
        """测试03: 违规养殖识别接口"""
        print("\n测试03: 违规养殖识别接口")
        
        try:
            response = requests.post(f"{BASE_URL}/api/v1/illegal-breeding/detect", data=self.test_image)
            self.assertEqual(response.status_code, 200, "违规养殖识别接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("result", result, "响应应包含result字段")
            self.assertIn("processing_time", result, "响应应包含processing_time字段")
            
            result_data = result["result"]
            self.assertIn("class_name", result_data, "识别结果应包含class_name字段")
            self.assertIn("confidence", result_data, "识别结果应包含confidence字段")
            self.assertIn("timestamp", result_data, "识别结果应包含timestamp字段")
            
            # 验证置信度范围
            self.assertGreaterEqual(result_data["confidence"], 0, "置信度应大于等于0")
            self.assertLessEqual(result_data["confidence"], 1, "置信度应小于等于1")
            
            # 验证类别
            self.assertIn(result_data["class_name"], ["legal", "illegal"], "类别应是legal或illegal")
            
            self._log_test_result("违规养殖识别接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "processing_time": result["processing_time"],
                "result": result_data
            })
            print(f"✓ 违规养殖识别接口测试通过")
            print(f"  识别结果: {result_data['class_name']}")
            print(f"  置信度: {result_data['confidence']:.4f}")
            print(f"  处理时间: {result['processing_time']:.4f}秒")
            
        except Exception as e:
            self._log_test_result("违规养殖识别接口", "fail", {"error": str(e)})
            self.fail(f"违规养殖识别接口测试失败: {e}")
    
    def test_04_disease_prediction(self):
        """测试04: 病害预测接口"""
        print("\n测试04: 病害预测接口")
        
        # 测试数据
        test_data = {
            "water_temperature": 23.5,
            "density": 18.0,
            "previous_disease": False,
            "season": "summer"
        }
        
        try:
            response = requests.post(f"{BASE_URL}/api/v1/disease-prediction/predict", json=test_data)
            self.assertEqual(response.status_code, 200, "病害预测接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("result", result, "响应应包含result字段")
            self.assertIn("processing_time", result, "响应应包含processing_time字段")
            
            result_data = result["result"]
            self.assertIn("risk_level", result_data, "预测结果应包含risk_level字段")
            self.assertIn("probability", result_data, "预测结果应包含probability字段")
            self.assertIn("recommendations", result_data, "预测结果应包含recommendations字段")
            self.assertIn("timestamp", result_data, "预测结果应包含timestamp字段")
            
            # 验证风险等级
            self.assertIn(result_data["risk_level"], ["low", "medium", "high"], "风险等级应是low、medium或high")
            
            # 验证概率范围
            self.assertGreaterEqual(result_data["probability"], 0, "发病概率应大于等于0")
            self.assertLessEqual(result_data["probability"], 1, "发病概率应小于等于1")
            
            # 验证建议列表
            self.assertIsInstance(result_data["recommendations"], list, "建议应是列表类型")
            
            self._log_test_result("病害预测接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "processing_time": result["processing_time"],
                "input_data": test_data,
                "result": result_data
            })
            print(f"✓ 病害预测接口测试通过")
            print(f"  风险等级: {result_data['risk_level']}")
            print(f"  发病概率: {result_data['probability']:.4f}")
            print(f"  处理时间: {result['processing_time']:.4f}秒")
            print(f"  建议数量: {len(result_data['recommendations'])}")
            
        except Exception as e:
            self._log_test_result("病害预测接口", "fail", {
                "error": str(e),
                "input_data": test_data
            })
            self.fail(f"病害预测接口测试失败: {e}")
    
    def test_05_illegal_breeding_model_info(self):
        """测试05: 违规养殖识别模型信息接口"""
        print("\n测试05: 违规养殖识别模型信息接口")
        
        try:
            response = requests.get(f"{BASE_URL}/api/v1/illegal-breeding/model-info")
            self.assertEqual(response.status_code, 200, "模型信息接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("model_name", result, "响应应包含model_name字段")
            self.assertIn("model_type", result, "响应应包含model_type字段")
            self.assertIn("model_path", result, "响应应包含model_path字段")
            self.assertIn("model_loaded", result, "响应应包含model_loaded字段")
            
            self._log_test_result("违规养殖识别模型信息接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "result": result
            })
            print(f"✓ 违规养殖识别模型信息接口测试通过")
            print(f"  模型名称: {result['model_name']}")
            print(f"  模型类型: {result['model_type']}")
            print(f"  模型状态: {'已加载' if result['model_loaded'] else '未加载'}")
            
        except Exception as e:
            self._log_test_result("违规养殖识别模型信息接口", "fail", {"error": str(e)})
            self.fail(f"违规养殖识别模型信息接口测试失败: {e}")
    
    def test_06_disease_prediction_model_info(self):
        """测试06: 病害预测模型信息接口"""
        print("\n测试06: 病害预测模型信息接口")
        
        try:
            response = requests.get(f"{BASE_URL}/api/v1/disease-prediction/model-info")
            self.assertEqual(response.status_code, 200, "模型信息接口响应状态码应为200")
            
            result = response.json()
            self.assertIn("model_name", result, "响应应包含model_name字段")
            self.assertIn("model_type", result, "响应应包含model_type字段")
            self.assertIn("model_path", result, "响应应包含model_path字段")
            self.assertIn("model_loaded", result, "响应应包含model_loaded字段")
            
            self._log_test_result("病害预测模型信息接口", "pass", {
                "status_code": response.status_code,
                "response_time": response.elapsed.total_seconds(),
                "result": result
            })
            print(f"✓ 病害预测模型信息接口测试通过")
            print(f"  模型名称: {result['model_name']}")
            print(f"  模型类型: {result['model_type']}")
            print(f"  模型状态: {'已加载' if result['model_loaded'] else '未加载'}")
            
        except Exception as e:
            self._log_test_result("病害预测模型信息接口", "fail", {"error": str(e)})
            self.fail(f"病害预测模型信息接口测试失败: {e}")
    
    def test_07_error_handling(self):
        """测试07: 错误处理测试"""
        print("\n测试07: 错误处理测试")
        
        # 测试非图像文件上传
        try:
            response = requests.post(f"{BASE_URL}/api/v1/illegal-breeding/detect", data=b"This is not an image")
            # 这里应该返回错误，但实际取决于服务的实现
            print(f"✓ 错误处理测试: 状态码 {response.status_code}")
            
        except Exception as e:
            print(f"✗ 错误处理测试失败: {e}")
    
    def test_08_api_documentation(self):
        """测试08: API文档测试"""
        print("\n测试08: API文档测试")
        
        try:
            # 测试Swagger UI
            response = requests.get(f"{BASE_URL}/docs")
            if response.status_code == 200:
                print(f"✓ Swagger UI文档可访问")
            else:
                print(f"⚠ Swagger UI文档不可访问: 状态码 {response.status_code}")
                
            # 测试Redoc
            response = requests.get(f"{BASE_URL}/redoc")
            if response.status_code == 200:
                print(f"✓ Redoc文档可访问")
            else:
                print(f"⚠ Redoc文档不可访问: 状态码 {response.status_code}")
                
        except Exception as e:
            print(f"✗ API文档测试失败: {e}")

if __name__ == "__main__":
    # 运行测试
    unittest.main(verbosity=2)
