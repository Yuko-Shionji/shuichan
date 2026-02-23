# 测试导入是否成功
print("Testing imports...")

try:
    from fastapi import FastAPI
    print("✓ FastAPI imported successfully")
except Exception as e:
    print(f"✗ Failed to import FastAPI: {e}")

try:
    from fastapi.middleware.cors import CORSMiddleware
    print("✓ CORSMiddleware imported successfully")
except Exception as e:
    print(f"✗ Failed to import CORSMiddleware: {e}")

try:
    import uvicorn
    print("✓ uvicorn imported successfully")
except Exception as e:
    print(f"✗ Failed to import uvicorn: {e}")

try:
    import loguru
    print("✓ loguru imported successfully")
except Exception as e:
    print(f"✗ Failed to import loguru: {e}")

try:
    from api.routes import map_data
    print("✓ map_data imported successfully")
except Exception as e:
    print(f"✗ Failed to import map_data: {e}")

print("Import test completed.")
