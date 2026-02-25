import urllib.request
import urllib.error
import json

api_key = "sk-34279bf026c04cccb2f2ead462a12391"
api_url = "https://api.deepseek.com/v1/chat/completions"
model = "deepseek-chat"

# 构建请求
data = {
    "model": model,
    "messages": [
        {"role": "system", "content": "你是一个翻译助手"},
        {"role": "user", "content": "Hello"}
    ],
    "max_tokens": 10
}

req = urllib.request.Request(
    api_url,
    data=json.dumps(data).encode('utf-8'),
    headers={
        "Content-Type": "application/json",
        "Authorization": f"Bearer {api_key}"
    },
    method="POST"
)

try:
    with urllib.request.urlopen(req, timeout=30) as response:
        result = response.read().decode('utf-8')
        print("Success!")
        print(result)
except urllib.error.HTTPError as e:
    print(f"HTTP Error: {e.code}")
    print(e.read().decode('utf-8'))
except Exception as e:
    print(f"Error: {e}")
