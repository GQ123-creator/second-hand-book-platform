"""
二手商品智能估价 Flask API 服务
提供价格估算的REST API接口
"""
import sys
import os

# 确保可以导入本地模块
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import numpy as np
from flask import Flask, request, jsonify
from flask_cors import CORS

from utils.device_config import get_device
from models.price_estimator import PriceEstimator, CategoryBasedPricer

app = Flask(__name__)
CORS(app)  # 允许跨域请求

# 商品类别映射
CATEGORY_MAP = {
    0: '教材',
    1: '小说',
    2: '技术书籍',
    3: '考试用书',
    4: '童书',
    5: '文学',
    6: '经济管理',
    7: '艺术设计',
    8: '生活百科',
    9: '其他'
}

# 类别类型映射（用于估价）
CATEGORY_TYPE_MAP = {
    0: 'textbook',
    1: 'novel',
    2: 'tech',
    3: 'exam_prep',
    4: 'children',
    5: 'novel',
    6: 'default',
    7: 'default',
    8: 'default',
    9: 'default'
}

# 全局变量
device = None
price_estimator = None


def init_services():
    """初始化AI服务"""
    global device, price_estimator

    print("=" * 60)
    print("二手商品智能估价平台")
    print("=" * 60)

    # 1. 设备配置
    device = get_device()
    print(f"当前设备: {device}")

    # 2. 价格估计器
    price_model_path = os.path.join(os.path.dirname(__file__), 'models', 'price_model.pkl')
    if os.path.exists(price_model_path):
        price_estimator = PriceEstimator(model_path=price_model_path)
        print(f"已加载预训练估价模型: {price_model_path}")
    else:
        price_estimator = PriceEstimator()
        # 训练一个简单的默认模型
        train_default_price_model(price_estimator)
        print("使用默认估价模型（基于规则）")

    print("=" * 60)
    print("AI服务初始化完成！")
    print("=" * 60)


def train_default_price_model(estimator):
    """训练默认的估价模型（基于规则生成训练数据）"""
    np.random.seed(42)
    n_samples = 500

    # 生成模拟训练数据
    X = np.zeros((n_samples, 8))
    y = np.zeros(n_samples)

    for i in range(n_samples):
        original_price = np.random.uniform(20, 200)
        condition = np.random.randint(1, 11)
        category_id = np.random.randint(0, 10)
        days_used = np.random.randint(30, 730)
        has_mark = np.random.randint(0, 2)
        page_count = np.random.randint(100, 800)
        edition = np.random.randint(1, 5)
        image_quality = np.random.uniform(1, 10)

        X[i] = [original_price, condition, category_id, days_used,
                has_mark, page_count, edition, image_quality]

        # 基于规则生成价格
        category_type = CATEGORY_TYPE_MAP.get(int(category_id), 'default')
        years_used = days_used / 365.0
        price = CategoryBasedPricer.estimate_price(
            original_price, category_type, condition, years_used
        )
        # 添加一些噪声
        y[i] = price * np.random.uniform(0.9, 1.1)

    estimator.train(X, y)


# ==================== API 路由 ====================

@app.route('/api/health', methods=['GET'])
def health_check():
    """健康检查接口"""
    return jsonify({
        'status': 'ok',
        'service': '二手商品智能估价平台',
        'device': str(device)
    })


@app.route('/api/estimate_price', methods=['POST'])
def estimate_price():
    """
    智能估价接口
    接收商品参数，返回估算价格
    """
    try:
        data = request.get_json()
        if not data:
            return jsonify({'error': '请求数据为空'}), 400

        # 提取参数
        book_data = {
            'original_price': float(data.get('original_price', 50.0)),
            'condition_score': float(data.get('condition_score', 7.0)),
            'category_id': int(data.get('category_id', 0)),
            'days_used': int(data.get('days_used', 180)),
            'has_mark': bool(data.get('has_mark', False)),
            'page_count': int(data.get('page_count', 300)),
            'edition': int(data.get('edition', 1)),
            'image_quality': float(data.get('image_quality', 7.0))
        }

        # 随机森林模型预测
        rf_price = price_estimator.predict_price(book_data)

        # 基于规则的估价（作为参考）
        category_type = CATEGORY_TYPE_MAP.get(book_data['category_id'], 'default')
        years_used = book_data['days_used'] / 365.0
        rule_price = CategoryBasedPricer.estimate_price(
            book_data['original_price'],
            category_type,
            book_data['condition_score'],
            years_used
        )

        # 综合两种方法的结果（加权平均）
        final_price = round(rf_price * 0.6 + rule_price * 0.4, 2)

        # 推荐价格区间
        min_price = round(final_price * 0.85, 2)
        max_price = round(final_price * 1.15, 2)

        result = {
            'estimated_price': final_price,
            'price_range': {
                'min': min_price,
                'max': max_price
            },
            'rf_price': rf_price,
            'rule_price': rule_price,
            'category_name': CATEGORY_MAP.get(book_data['category_id'], '未知'),
            'message': f'建议售价: ¥{final_price} (区间: ¥{min_price}-¥{max_price})'
        }

        return jsonify(result)

    except Exception as e:
        import traceback
        traceback.print_exc()
        return jsonify({'error': f'估价失败: {str(e)}'}), 500


@app.route('/api/categories', methods=['GET'])
def get_categories():
    """获取所有商品类别"""
    return jsonify({
        'categories': [
            {'id': k, 'name': v} for k, v in CATEGORY_MAP.items()
        ]
    })


# ==================== 启动服务 ====================

if __name__ == '__main__':
    init_services()
    app.run(host='0.0.0.0', port=8000, debug=False)
