import sys

file_path = r'c:\Users\27399\Desktop\aquatic-products-master\admin-web\src\views\dashboard\Index.vue'

try:
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
        lines = content.split('\n')
        print(f'Total lines: {len(lines)}')
        
        # 只保留前3033行
        result = '\n'.join(lines[:3033])
        
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(result)
        
    print(f'File truncated to 3033 lines')
    
except Exception as e:
    print(f'Error: {e}')
    sys.exit(1)
