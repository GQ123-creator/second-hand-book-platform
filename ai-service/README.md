# 二手商品智能估价服务

基于随机森林集成学习算法的二手商品价格预测服务。

## 技术栈

- **Flask** - Web框架
- **scikit-learn** - 机器学习库
- **随机森林** - 集成学习算法
- **PyTorch** - GPU/CPU设备自适应

## 启动服务

```bash
cd ai-service
pip install -r requirements.txt
python app.py
```

服务将在 `http://localhost:8010` 启动。

## API接口

### 健康检查
```
GET /api/health
```

### 智能估价
```
POST /api/estimate_price
Content-Type: application/json

{
  "original_price": 80,
  "condition_score": 8,
  "category_id": 0,
  "days_used": 180,
  "has_mark": false,
  "page_count": 300,
  "edition": 2,
  "image_quality": 8
}
```

响应：
```json
{
  "estimated_price": 45.60,
  "price_range": {
    "min": 38.76,
    "max": 52.44
  },
  "rf_price": 47.20,
  "rule_price": 43.50,
  "category_name": "教材",
  "message": "建议售价: ¥45.6 (区间: ¥38.76-¥52.44)"
}
```

### 获取类别
```
GET /api/categories
```

## 商品类别

| ID | 类别名称 |
|---|---|
| 0 | 教材 |
| 1 | 小说 |
| 2 | 技术书籍 |
| 3 | 考试用书 |
| 4 | 童书 |
| 5 | 文学 |
| 6 | 经济管理 |
| 7 | 艺术设计 |
| 8 | 生活百科 |
| 9 | 其他 |
