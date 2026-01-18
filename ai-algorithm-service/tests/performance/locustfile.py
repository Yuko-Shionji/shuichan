from locust import HttpUser, TaskSet, task, between
import os
import base64
import random

# 加载测试图像
TEST_IMAGE_PATH = "tests/test_images/sample_image.jpg"

# 检查测试图像是否存在
if os.path.exists(TEST_IMAGE_PATH):
    with open(TEST_IMAGE_PATH, "rb") as f:
        TEST_IMAGE_BYTES = f.read()
else:
    # 如果测试图像不存在，创建一个简单的图像
    from PIL import Image
    import io
    # 创建一个224x224的红色图像
    img = Image.new('RGB', (224, 224), color='red')
    img_byte_arr = io.BytesIO()
    img.save(img_byte_arr, format='JPEG')
    TEST_IMAGE_BYTES = img_byte_arr.getvalue()
    print(f"Created dummy test image since {TEST_IMAGE_PATH} not found")

class AIAlgorithmTasks(TaskSet):
    """AI算法服务性能测试任务集"""
    
    wait_time = between(0.5, 1.5)  # 任务执行间隔时间
    
    def on_start(self):
        """用户启动时执行"""
        self.client.headers.update({"Content-Type": "application/octet-stream"})
    
    @task(3)
    def test_illegal_breeding_detection(self):
        """测试违规养殖识别接口"""
        response = self.client.post("/api/v1/illegal-breeding/detect", data=TEST_IMAGE_BYTES)
        if response.status_code == 200:
            self.log_response("违规养殖识别", response)
    
    @task(2)
    def test_disease_prediction(self):
        """测试病害预测接口"""
        # 生成随机测试数据
        test_data = {
            "water_temperature": round(random.uniform(15.0, 28.0), 1),
            "density": round(random.uniform(10.0, 30.0), 1),
            "previous_disease": random.choice([True, False]),
            "season": random.choice(["spring", "summer", "autumn", "winter"])
        }
        
        response = self.client.post("/api/v1/disease-prediction/predict", json=test_data)
        if response.status_code == 200:
            self.log_response("病害预测", response)
    
    @task(1)
    def test_health_check(self):
        """测试健康检查接口"""
        response = self.client.get("/health")
        if response.status_code == 200:
            self.log_response("健康检查", response)
    
    def log_response(self, api_name, response):
        """记录响应信息"""
        response_time = response.elapsed.total_seconds() * 1000  # 转换为毫秒
        print(f"{api_name} - Status: {response.status_code}, Response Time: {response_time:.2f}ms")

class AIAlgorithmUser(HttpUser):
    """AI算法服务性能测试用户类"""
    tasks = [AIAlgorithmTasks]
    wait_time = between(0.5, 1.5)  # 用户执行任务的间隔时间
    host = "http://localhost:80"  # 目标服务器地址

if __name__ == "__main__":
    print("AI Algorithm Service Performance Test")
    print("====================================")
    print(f"Test image size: {len(TEST_IMAGE_BYTES) / 1024:.2f} KB")
    print(f"Host: {AIAlgorithmUser.host}")
    print("To run the test, use: locust -f locustfile.py")
    print("Then open http://localhost:8089 in your browser")