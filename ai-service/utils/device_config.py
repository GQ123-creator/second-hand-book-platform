"""
GPU/CPU 设备配置模块
自动检测可用的计算设备，优先使用GPU进行模型训练和推理
"""
import torch


def get_device():
    """
    获取当前可用的最佳计算设备

    Returns:
        torch.device: 计算设备（cuda或cpu）
    """
    if torch.cuda.is_available():
        device = torch.device('cuda')
        print(f"使用GPU设备: {torch.cuda.get_device_name(0)}")
        print(f"GPU显存: {torch.cuda.get_device_properties(0).total_memory / 1024**3:.2f} GB")
    else:
        device = torch.device('cpu')
        print("使用CPU设备进行计算")
    return device


def move_to_device(model, device):
    """
    将模型移动到指定设备

    Args:
        model: PyTorch模型
        device: 目标设备

    Returns:
        移动后的模型
    """
    return model.to(device)


def move_tensor_to_device(tensor, device):
    """
    将张量移动到指定设备

    Args:
        tensor: PyTorch张量
        device: 目标设备

    Returns:
        移动后的张量
    """
    return tensor.to(device)
