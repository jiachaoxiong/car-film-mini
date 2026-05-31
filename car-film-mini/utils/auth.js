const token = require('./token');

/**
 * 带微信头像昵称的登录
 * @param {string} code - wx.login 返回的 code
 * @param {object} userInfo - wx.getUserProfile 返回的 userInfo (可为 null)
 * @param {Function} callback - 回调 (success: boolean)
 */
function doLoginWithProfile(code, userInfo, callback) {
  const api = require('./api');
  wx.showLoading({ title: '登录中...', mask: true });

  const loginData = { code: code };
  if (userInfo) {
    loginData.nickname = userInfo.nickName;
    loginData.avatarUrl = userInfo.avatarUrl;
  }

  api.post('/auth/login', loginData)
    .then(data => {
      wx.hideLoading();
      if (data && data.token) {
        token.setToken(data.token);
        const app = getApp();
        if (app) {
          app.globalData.userInfo = data.user;
          app.globalData.isLogin = true;
          app.globalData.token = data.token;
        }
        callback && callback(true);
      } else {
        callback && callback(false);
      }
    })
    .catch(() => {
      wx.hideLoading();
      wx.showToast({ title: '登录失败，请重试', icon: 'none' });
      callback && callback(false);
    });
}

/**
 * 简单登录 (无授权窗口)
 */
function doLogin(callback) {
  wx.login({
    success(res) {
      if (!res.code) {
        callback && callback(false);
        return;
      }
      doLoginWithProfile(res.code, null, callback);
    },
    fail() {
      wx.showToast({ title: '登录失败', icon: 'none' });
      callback && callback(false);
    }
  });
}

/**
 * 退出登录
 */
function logout() {
  token.clearToken();
  const app = getApp();
  if (app) {
    app.globalData.userInfo = null;
    app.globalData.token = null;
    app.globalData.isLogin = false;
  }
}

module.exports = {
  getToken: token.getToken,
  setToken: token.setToken,
  clearToken: token.clearToken,
  doLogin,
  doLoginWithProfile,
  logout
};
