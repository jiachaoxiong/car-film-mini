const api = require('../../../utils/api');

Page({
  data: { case: null, images: [] },
  onLoad(options) {
    if (options.id) {
      api.get('/cases/' + options.id).then(c => {
        const imgs = [];
        if (c.afterImages) try { imgs.push(...JSON.parse(c.afterImages)); } catch(e) {}
        if (c.beforeImages) try { imgs.push(...JSON.parse(c.beforeImages)); } catch(e) {}
        if (!imgs.length && c.coverImage) imgs.push(c.coverImage);
        this.setData({ case: c, images: imgs });
      }).catch(() => wx.showToast({ title: '加载失败', icon: 'none' }));
    }
  }
});
