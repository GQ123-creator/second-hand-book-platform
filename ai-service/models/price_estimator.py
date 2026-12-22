"""
智能估价模型
使用集成学习（随机森林）进行二手商品价格预测
"""
import numpy as np
import joblib
from sklearn.ensemble import RandomForestRegressor
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, r2_score
import os


def normalize_price(price):
    """价格保底 1 元并保留两位小数"""
    return round(max(1.0, float(price)), 2)


class PriceEstimator:
    """基于随机森林的价格估计器"""

    def __init__(self, model_path=None):
        """
        初始化价格估计器

        Args:
            model_path: 预训练模型路径
        """
        self.model_path = model_path
        self.model = None
        self.feature_names = [
            'original_price',    # 原价
            'condition_score',   # 成色评分(1-10)
            'category_id',       # 类别ID
            'days_used',         # 使用天数
            'has_mark',          # 是否有标记/笔记
            'page_count',        # 页数
            'edition',           # 版次
            'image_quality'      # 图片质量评分
        ]

        if model_path and os.path.exists(model_path):
            self.load_model(model_path)
        else:
            # 初始化默认模型
            self.model = RandomForestRegressor(
                n_estimators=100,  # 100棵决策树
                max_depth=10,      # 最大深度
                min_samples_split=5,
                min_samples_leaf=2,
                random_state=42,
                n_jobs=-1  # 使用所有CPU核心
            )

    def load_model(self, model_path):
        """
        加载预训练模型

        Args:
            model_path: 模型文件路径
        """
        try:
            self.model = joblib.load(model_path)
            print(f"成功加载估价模型: {model_path}")
        except Exception as e:
            print(f"加载估价模型失败: {e}")

    def save_model(self, model_path):
        """
        保存模型

        Args:
            model_path: 保存路径
        """
        try:
            joblib.dump(self.model, model_path)
            print(f"估价模型已保存到: {model_path}")
        except Exception as e:
            print(f"保存估价模型失败: {e}")

    def prepare_features(self, book_data):
        """
        准备特征向量

        Args:
            book_data: 书籍数据字典

        Returns:
            特征向量 numpy array
        """
        features = [
            book_data.get('original_price', 50.0),
            book_data.get('condition_score', 7.0),
            book_data.get('category_id', 1),
            book_data.get('days_used', 180),
            1 if book_data.get('has_mark', False) else 0,
            book_data.get('page_count', 300),
            book_data.get('edition', 1),
            book_data.get('image_quality', 7.0)
        ]
        return np.array(features).reshape(1, -1)

    def predict_price(self, book_data):
        """
        预测书籍价格

        Args:
            book_data: 书籍数据字典

        Returns:
            预测价格
        """
        features = self.prepare_features(book_data)
        price = self.model.predict(features)[0]
        return normalize_price(price)

    def batch_predict(self, books_data):
        """
        批量预测价格

        Args:
            books_data: 书籍数据列表

        Returns:
            预测价格列表
        """
        features_list = [self.prepare_features(book).flatten() for book in books_data]
        X = np.array(features_list)
        prices = self.model.predict(X)
        return [normalize_price(p) for p in prices]

    def train(self, X, y, test_size=0.2):
        """
        训练模型

        Args:
            X: 特征矩阵
            y: 价格标签

        Returns:
            训练结果字典
        """
        # 划分训练集和测试集
        X_train, X_test, y_train, y_test = train_test_split(
            X, y, test_size=test_size, random_state=42
        )

        # 训练模型
        self.model.fit(X_train, y_train)

        # 评估模型
        y_pred = self.model.predict(X_test)
        mse = mean_squared_error(y_test, y_pred)
        r2 = r2_score(y_test, y_pred)

        # 特征重要性
        feature_importance = dict(zip(
            self.feature_names,
            self.model.feature_importances_
        ))

        return {
            'mse': mse,
            'rmse': np.sqrt(mse),
            'r2_score': r2,
            'feature_importance': feature_importance
        }


class CategoryBasedPricer:
    """基于类别的定价策略"""

    # 各类别的折旧率（年折旧百分比）
    DEPRECIATION_RATES = {
        'textbook': 0.30,      # 教材 30%/年
        'novel': 0.20,         # 小说 20%/年
        'tech': 0.25,          # 技术书籍 25%/年
        'exam_prep': 0.40,     # 考试用书 40%/年（时效性强）
        'children': 0.15,      # 童书 15%/年
        'default': 0.25        # 默认 25%/年
    }

    # 成色系数
    CONDITION_FACTORS = {
        10: 0.95,  # 全新未拆封
        9: 0.85,   # 几乎全新
        8: 0.75,   # 轻微使用痕迹
        7: 0.65,   # 正常使用痕迹
        6: 0.55,   # 明显使用痕迹
        5: 0.45,   # 较多使用痕迹
        4: 0.35,   # 有损坏但可用
        3: 0.25,   # 明显损坏
        2: 0.15,   # 严重损坏
        1: 0.05    # 几乎不可用
    }

    @classmethod
    def estimate_price(cls, original_price, category_type, condition_score, years_used=1.0):
        """
        基于规则估算价格

        Args:
            original_price: 原价
            category_type: 类别类型
            condition_score: 成色评分 (1-10)
            years_used: 使用年限

        Returns:
            估算价格
        """
        # 获取折旧率
        depreciation_rate = cls.DEPRECIATION_RATES.get(
            category_type,
            cls.DEPRECIATION_RATES['default']
        )

        # 获取成色系数
        condition_factor = cls.CONDITION_FACTORS.get(
            int(condition_score),
            0.65
        )

        # 计算折旧后的价值
        # 价格 = 原价 × 成色系数 × (1 - 折旧率)^使用年限
        estimated_price = original_price * condition_factor * ((1 - depreciation_rate) ** years_used)

        return round(max(1.0, estimated_price), 2)
