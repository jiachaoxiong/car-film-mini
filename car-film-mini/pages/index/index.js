const api = require('../../utils/api');

Page({
  data: {
    banners: [], categories: [], hotFilms: [], featuredCases: [], currentCat: 0
  },

  onLoad() { this.loadAll(); },
  onShow() { this.loadAll(); },

  onPullDownRefresh() { this.loadAll().then(() => wx.stopPullDownRefresh()); },

  async loadAll() {
    try {
      const [banners, categories, hotFilms, casesData] = await Promise.all([
        api.get('/banners'), api.get('/categories'),
        api.get('/films/hot'), api.get('/cases?isFeatured=1&pageSize=4')
      ]);
      this.setData({
        banners: banners || [], categories: categories || [],
        hotFilms: hotFilms || [], featuredCases: (casesData && casesData.list) || []
      });
    } catch (e) {}
  },

  onSearchTap() { wx.navigateTo({ url: '/pages/films/list/list' }); },

  onBannerTap(e) {
    const { linkType, linkId } = e.currentTarget.dataset.item;
    if (linkType === 'film') wx.navigateTo({ url: '/pages/films/detail/detail?id=' + linkId });
    else if (linkType === 'case') wx.navigateTo({ url: '/pages/cases/detail/detail?id=' + linkId });
    else if (linkType === 'store') wx.navigateTo({ url: '/pages/stores/detail/detail?id=' + linkId });
  },

  onCategoryTap(e) {
    const { id, name } = e.currentTarget.dataset;
    this.setData({ currentCat: id });
    wx.navigateTo({ url: '/pages/films/list/list?categoryId=' + id + '&title=' + name });
  },

  onFilmTap(e) { wx.navigateTo({ url: '/pages/films/detail/detail?id=' + e.currentTarget.dataset.id }); },
  onCaseTap(e) { wx.navigateTo({ url: '/pages/cases/detail/detail?id=' + e.currentTarget.dataset.id }); },
  onFilmMore() { wx.switchTab({ url: '/pages/films/list/list' }); },
  onCaseTab() { wx.switchTab({ url: '/pages/cases/list/list' }); }
});
