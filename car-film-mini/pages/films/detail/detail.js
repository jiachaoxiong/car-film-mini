const api = require('../../../utils/api');

Page({
  data: { id: null, film: null },

  onLoad(options) {
    if (options.id) { this.setData({ id: options.id }); this.load(); }
  },

  async load() {
    try {
      const film = await api.get('/films/' + this.data.id);
      this.setData({ film });
    } catch (e) { wx.showToast({ title: '加载失败', icon: 'none' }); }
  },

  onCase(e) { wx.navigateTo({ url: '/pages/cases/detail/detail?id=' + e.currentTarget.dataset.id }); },
  onRelated(e) {
    this.setData({ id: e.currentTarget.dataset.id });
    this.load();
    wx.pageScrollTo({ scrollTop: 0 });
  },
  onPreview() {
    const hex = encodeURIComponent(this.data.film.colorHex || '');
    wx.navigateTo({ url: '/pages/preview/index/index?colorHex=' + hex + '&filmId=' + this.data.id });
  },
  onAppt() { wx.navigateTo({ url: '/pages/order/create/create?type=appointment&filmId=' + this.data.id }); },
  onOrder() { wx.navigateTo({ url: '/pages/order/create/create?type=order&filmId=' + this.data.id }); }
});
