const constants = require('./constants');
const token = require('./token');

const BASE_URL = constants.API_BASE_URL;

/**
 * 发起请求
 * @returns {Promise} 成功返回 data 字段，失败抛出异常
 */
function request(method, url, data = {}, options = {}) {
  return new Promise((resolve, reject) => {
    const t = token.getToken();
    const header = {
      'Content-Type': 'application/json'
    };
    if (t) {
      header['Authorization'] = 'Bearer ' + t;
    }

    // GET 请求需要手动拼接 query string
    let requestUrl = BASE_URL + url;
    if (method === 'GET' && data && Object.keys(data).length > 0) {
      const qs = Object.keys(data)
        .filter(k => data[k] !== undefined && data[k] !== null && data[k] !== '')
        .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(data[k]))
        .join('&');
      if (qs) requestUrl += '?' + qs;
    }

    wx.request({
      url: requestUrl,
      method: method,
      data: method !== 'GET' ? data : {},
      header: Object.assign(header, options.header || {}),
      timeout: options.timeout || 15000,
      success(res) {
        if (res.statusCode === 401) {
          // token 过期，重新登录 (延迟加载避免循环依赖)
          const auth = require('./auth');
          auth.doLogin((success) => {
            if (success) {
              request(method, url, data, options).then(resolve).catch(reject);
            } else {
              wx.showToast({ title: '请重新登录', icon: 'none' });
              reject(new Error('登录失败'));
            }
          });
          return;
        }

        const body = res.data;
        if (body && body.code === 0) {
          resolve(body.data);
        } else if (body) {
          wx.showToast({ title: body.message || '请求失败', icon: 'none', duration: 2000 });
          reject(new Error(body.message || '请求失败'));
        } else {
          reject(new Error('网络错误'));
        }
      },
      fail(err) {
        wx.showToast({ title: '网络异常，请重试', icon: 'none', duration: 2000 });
        reject(err);
      }
    });
  });
}

/**
 * 上传文件
 */
function uploadFile(filePath, fieldName = 'file') {
  return new Promise((resolve, reject) => {
    const t = token.getToken();
    const header = {};
    if (token) {
      header['Authorization'] = 'Bearer ' + token;
    }

    wx.uploadFile({
      url: constants.UPLOAD_URL,
      filePath: filePath,
      name: fieldName,
      header: header,
      success(res) {
        try {
          const body = JSON.parse(res.data);
          if (body && body.code === 0) {
            resolve(body.data);
          } else {
            wx.showToast({ title: body.message || '上传失败', icon: 'none' });
            reject(new Error(body.message || '上传失败'));
          }
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail(err) {
        wx.showToast({ title: '上传失败', icon: 'none' });
        reject(err);
      }
    });
  });
}

module.exports = {
  get: (url, params = {}) => request('GET', url, params),
  post: (url, data = {}) => request('POST', url, data),
  put: (url, data = {}) => request('PUT', url, data),
  del: (url, data = {}) => request('DELETE', url, data),
  upload: uploadFile
};
