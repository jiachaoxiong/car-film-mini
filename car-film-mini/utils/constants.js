// API 基础地址 (开发环境)
const API_BASE_URL = 'http://localhost:9090/api';

// 上传地址
const UPLOAD_URL = 'http://localhost:9090/api/upload';

// 订单状态映射
const ORDER_STATUS = {
  pending: '待确认',
  confirmed: '已确认',
  processing: '施工中',
  completed: '已完成',
  cancelled: '已取消'
};

// 预约状态映射
const APPOINTMENT_STATUS = {
  pending: '待确认',
  confirmed: '已确认',
  completed: '已完成',
  cancelled: '已取消'
};

// 质感类型
const TEXTURE_TYPES = [
  { key: 'matte', name: '哑光' },
  { key: 'glossy', name: '亮光' },
  { key: 'metallic', name: '金属' },
  { key: 'gradient', name: '渐变' },
  { key: 'chrome', name: '电镀' },
  { key: 'carbon', name: '碳纤维' }
];

// 车型品牌
const CAR_BRANDS = ['宝马', '奔驰', '奥迪', '特斯拉', '保时捷', '丰田', '本田', '比亚迪', '大众', '凯迪拉克'];

module.exports = {
  API_BASE_URL,
  UPLOAD_URL,
  ORDER_STATUS,
  APPOINTMENT_STATUS,
  TEXTURE_TYPES,
  CAR_BRANDS
};
