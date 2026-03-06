with open(r'c:\Users\27399\Desktop\aquatic-products-master\admin-web\src\views\dashboard\Index.vue', 'r', encoding='utf-8') as f:
    content = f.read()
    lines = content.split('\n')
    result = '\n'.join(lines[:3033])

with open(r'c:\Users\27399\Desktop\aquatic-products-master\admin-web\src\views\dashboard\Index.vue', 'w', encoding='utf-8') as f:
    f.write(result)
