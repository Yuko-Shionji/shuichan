import os
import json

# 使用绝对路径测试配置文件读取
def test_simple_file_read():
    print("=== 简单测试配置文件读取 ===")
    
    # 绝对路径
    config_file = "C:\\Users\\27399\\Desktop\\FJND_NDIAIMS\\ai-algorithm-service\\config\\species_environment_thresholds.json"
    print(f"测试文件路径: {config_file}")
    
    # 检查文件是否存在
    if os.path.exists(config_file):
        print("文件存在")
        
        # 检查文件大小
        file_size = os.path.getsize(config_file)
        print(f"文件大小: {file_size} 字节")
        
        try:
            # 尝试读取文件
            with open(config_file, 'r', encoding='utf-8') as f:
                content = f.read()
                print(f"读取到的内容长度: {len(content)} 字符")
                
                # 尝试解析JSON
                data = json.loads(content)
                print(f"JSON解析成功")
                print(f"JSON结构: {list(data.keys())}")
                
        except UnicodeDecodeError as e:
            print(f"编码错误: {e}")
        except json.JSONDecodeError as e:
            print(f"JSON解析错误: {e}")
        except Exception as e:
            print(f"其他错误: {e}")
    else:
        print("文件不存在")

if __name__ == "__main__":
    test_simple_file_read()