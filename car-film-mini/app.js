const auth = require('./utils/auth');

App({
  globalData: {
    userInfo: null,
    token: null,
    isLogin: false
  },

  onLaunch() {
    // 恢复登录态
    const token = auth.getToken();
    if (token) {
      this.globalData.token = token;
      this.globalData.isLogin = true;
    }
  },

  // 检查登录，未登录则自动登录
  checkLogin(callback) {
    if (this.globalData.isLogin) {
      callback && callback();
      return;
    }
    auth.doLogin((success) => {
      if (success) {
        this.globalData.token = auth.getToken();
        this.globalData.isLogin = true;
        callback && callback();
      }
    });
  }
});
