import os
import json

# 测试配置文件路径
def test_config_paths():
    print("=== 测试配置文件路径 ===")
    
    # 测试路径1：相对于当前脚本
    config_dir = os.path.join(os.path.dirname(__file__), 'config')
    print(f"配置文件目录: {config_dir}")
    print(f"配置文件目录是否存在: {os.path.exists(config_dir)}")
    
    # 列出config目录中的文件
    if os.path.exists(config_dir):
        files = os.listdir(config_dir)
        print(f"配置文件目录中的文件: {files}")
        
        # 测试读取其中一个配置文件
        for file in files:
            if file.endswith('.json'):
                file_path = os.path.join(config_dir, file)
                print(f"\n尝试读取文件: {file_path}")
                try:
                    with open(file_path, 'r', encoding='utf-8') as f:
                        data = json.load(f)
                        print(f"文件内容类型: {type(data)}")
                        print(f"文件包含的键: {list(data.keys())}")
                except Exception as e:
                    print(f"读取文件失败: {e}")

if __name__ == "__main__":
    test_config_paths()