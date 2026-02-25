$headers = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer sk-34279bf026c04cccb2f2ead462a12391"
}

$body = @{
    model = "deepseek-chat"
    messages = @(
        @{
            role = "system"
            content = "你是一个翻译助手"
        },
        @{
            role = "user"
            content = "Hello"
        }
    )
    max_tokens = 10
} | ConvertTo-Json -Depth 3

Write-Host "Request Body:"
Write-Host $body
Write-Host ""
Write-Host "Sending request to DeepSeek API..."

try {
    $response = Invoke-RestMethod -Uri "https://api.deepseek.com/v1/chat/completions" -Method POST -Headers $headers -Body $body -TimeoutSec 30
    Write-Host "Response:"
    $response | ConvertTo-Json -Depth 5
} catch {
    Write-Host "Error: $_"
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)"
}
