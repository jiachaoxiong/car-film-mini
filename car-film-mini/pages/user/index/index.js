const auth = require('../../../utils/auth');
const api = require('../../../utils/api');

Page({
  data: { userInfo: null, isLogin: false, orderCount: 0, appointmentCount: 0 },

  onShow() { this.check(); this.loadCounts(); },

  check() {
    const app = getApp();
    this.setData({
      isLogin: !!(app && app.globalData && app.globalData.isLogin),
      userInfo: (app && app.globalData && app.globalData.userInfo) || null
    });
  },

  async loadCounts() {
    if (!this.data.isLogin) return;
    try {
      const [od, ap] = await Promise.all([
        api.get('/orders', { pageSize: 1 }),
        api.get('/appointments', { pageSize: 1 })
      ]);
      this.setData({ orderCount: (od&&od.total)||0, appointmentCount: (ap&&ap.total)||0 });
    } catch (e) {}
  },

  onLogin() {
    const that = this;
    wx.getUserProfile({
      desc: '用于展示您的微信头像和昵称',
      success(profile) {
        wx.login({
          success(lr) {
            if (!lr.code) return;
            wx.showLoading({ title: '登录中...', mask: true });
            auth.doLoginWithProfile(lr.code, profile.userInfo, ok => {
              wx.hideLoading();
              if (ok) { that.check(); that.loadCounts(); wx.showToast({ title: '登录成功', icon: 'success' }); }
            });
          }
        });
      },
      fail() {
        wx.login({
          success(lr) {
            if (!lr.code) return;
            wx.showLoading({ title: '登录中...', mask: true });
            auth.doLoginWithProfile(lr.code, null, ok => {
              wx.hideLoading();
              if (ok) { that.check(); that.loadCounts(); }
            });
          }
        });
      }
    });
  },

  onLogout() {
    wx.showModal({
      title: '', content: '确定要退出登录吗？',
      success: r => {
        if (r.confirm) {
          auth.logout();
          this.setData({ isLogin: false, userInfo: null, orderCount: 0, appointmentCount: 0 });
        }
      }
    });
  },

  onNavOrders() {
    if (!this.data.isLogin) { wx.showToast({ title: '请先登录', icon: 'none' }); return; }
    wx.navigateTo({ url: '/pages/user/order-list/order-list' });
  },
  onNavAppts() {
    if (!this.data.isLogin) { wx.showToast({ title: '请先登录', icon: 'none' }); return; }
    wx.navigateTo({ url: '/pages/user/appointment-list/appointment-list' });
  },
  onNavPreview() { wx.navigateTo({ url: '/pages/preview/index/index' }); },
  onNavAbout() { wx.showModal({ title: '关于', content: '汽车改色膜小程序\n专业改色膜选购平台', showCancel: false }); }
});
