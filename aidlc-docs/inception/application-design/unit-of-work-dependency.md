# 工作单元依赖矩阵

## 依赖关系

| 单元 | 依赖于 | 被依赖于 | 类型 |
|------|--------|----------|------|
| Unit-1 (APK) | Unit-2 (服务端 API) | 无 | 运行时依赖（HTTP） |
| Unit-2 (服务端) | 无 | Unit-1 (APK) | 被调用方 |

## 开发顺序建议

1. Unit-2（服务端）先开发 - 提供 API 接口供 APK 联调
2. Unit-1（APK）后开发 - 依赖服务端接口

## 接口契约

APK → 服务端：
```
POST /api/screenshot
Content-Type: multipart/form-data
Body: image (file)

Response 200:
{
  "success": true,
  "result": "分析结果文字",
  "timestamp": "2026-04-08T00:00:00Z"
}
```

## 并行开发可行性

可以并行开发，APK 开发阶段使用 Mock 服务器（返回固定文字）进行测试，
服务端开发完成后替换真实地址即可。
