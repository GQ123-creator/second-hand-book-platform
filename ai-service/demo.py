"""
估价模型演示脚本
展示随机森林估价模型与基于规则的估价流程。

注意：原 CNN 图像分类 / 图像预处理 / GPU 适配演示依赖的
utils.image_processor、models.cnn_classifier 不在本工程中，已移除，
仅保留可直接运行的估价演示。
"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import numpy as np

from models.price_estimator import PriceEstimator, CategoryBasedPricer


def build_demo_training_data(n=80):
    """生成合成样本，使未预训练的随机森林可以直接演示预测。"""
    rng = np.random.RandomState(42)
    original = rng.uniform(20.0, 150.0, n)
    condition = rng.uniform(1.0, 10.0, n)
    category = rng.randint(0, 10, n)
    days = rng.uniform(0.0, 900.0, n)
    mark = rng.randint(0, 2, n)
    pages = rng.uniform(100.0, 800.0, n)
    edition = rng.randint(1, 5, n)
    quality = rng.uniform(1.0, 10.0, n)

    X = np.column_stack([original, condition, category, days, mark, pages, edition, quality])
    # 标签用简化的折旧规则生成：原价 × 成色系数 × 时间折旧
    y = np.maximum(1.0, original * (condition / 10.0) * (0.9 ** (days / 365.0)))
    return X, y


def demo_price_model():
    """演示随机森林估价与规则估价"""
    print("\n" + "=" * 60)
    print(" 随机森林估价模型演示")
    print("=" * 60)

    # 1. 创建并训练估价器
    print("\n【1】创建并训练随机森林估价器")
    estimator = PriceEstimator()
    X, y = build_demo_training_data()
    result = estimator.train(X, y)
    print("✓ 估价器创建成功，并用合成数据完成训练")
    print("  - 算法: RandomForestRegressor")
    print("  - 参数: n_estimators=100, max_depth=10")
    print("  - 测试集 R²: {:.3f}".format(result['r2_score']))

    # 2. 准备商品数据
    print("\n【2】准备商品数据")
    book_data = {
        'original_price': 89.0,     # 原价89元
        'condition_score': 8.0,     # 8成新
        'category_id': 0,           # 教材类
        'days_used': 180,           # 使用180天（6个月）
        'has_mark': False,          # 无笔记
        'page_count': 350,          # 350页
        'edition': 2,               # 第2版
        'image_quality': 8.0        # 图片质量8分
    }

    print("✓ 商品信息:")
    print("  - 原价: ¥{}".format(book_data['original_price']))
    print("  - 成色: {}/10".format(book_data['condition_score']))
    print("  - 类别: 教材")
    print("  - 使用时间: {}天".format(book_data['days_used']))
    print("  - 有笔记: {}".format('是' if book_data['has_mark'] else '否'))

    # 3. 随机森林预测
    print("\n【3】随机森林模型预测")
    rf_price = estimator.predict_price(book_data)
    print("✓ 预测价格: ¥{}".format(rf_price))

    # 4. 规则模型估价
    print("\n【4】基于规则的估价")
    category_type = 'textbook'  # 教材类折旧率30%/年
    years_used = book_data['days_used'] / 365.0
    rule_price = CategoryBasedPricer.estimate_price(
        book_data['original_price'],
        category_type,
        book_data['condition_score'],
        years_used
    )
    print("✓ 规则估价: ¥{}".format(rule_price))
    print("  - 折旧率: 30%/年")
    print("  - 使用年限: {:.2f}年".format(years_used))
    print("  - 成色系数: {}".format(
        CategoryBasedPricer.CONDITION_FACTORS[int(book_data['condition_score'])]))

    # 5. 综合估价
    print("\n【5】综合估价 (加权平均)")
    final_price = round(rf_price * 0.6 + rule_price * 0.4, 2)
    print("✓ 最终建议价格: ¥{}".format(final_price))
    print("  - 随机森林权重: 60%")
    print("  - 规则模型权重: 40%")
    print("  - 价格区间: ¥{:.2f} - ¥{:.2f}".format(final_price * 0.85, final_price * 1.15))

    # 6. 特征重要性（训练所得）
    print("\n【6】特征重要性（训练所得）")
    for name, importance in sorted(
            result['feature_importance'].items(), key=lambda kv: kv[1], reverse=True):
        print("  - {}: {:.4f}".format(name, importance))

    print("\n" + "=" * 60)
    print("估价演示完成！")
    print("=" * 60)


def main():
    """运行估价演示"""
    print("\n" + "=" * 60)
    print("🎓 二手商品AI估价演示")
    print("=" * 60)
    print("\n本演示将展示以下核心技术:")
    print("  1. 随机森林集成学习估价")
    print("  2. 基于类别的折旧规则估价")
    print("  3. 两种模型的加权综合估价")

    demo_price_model()

    print("\n" + "=" * 60)
    print("🎉 演示完成！")
    print("=" * 60)
    print("\n核心技术总结:")
    print("  ✓ 集成学习（随机森林）- 100棵决策树集成预测")
    print("  ✓ 特征工程 - 8维书籍特征向量")
    print("  ✓ 规则估价 - 类别折旧率 + 成色系数")
    print("  ✓ 加权融合 - 随机森林60% + 规则模型40%")
    print("=" * 60)


if __name__ == '__main__':
    main()
