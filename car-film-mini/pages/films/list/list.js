const api = require('../../../utils/api');
const { TEXTURE_TYPES } = require('../../../utils/constants');

Page({
  data: {
    categories: [], textures: TEXTURE_TYPES, films: [],
    keyword: '', currentCategoryId: 0, currentTexture: '',
    sort: '', isNew: 0, isHot: 0,
    page: 1, pageSize: 20, loading: false, noMore: false
  },

  onLoad(options) {
    if (options.categoryId) this.setData({ currentCategoryId: Number(options.categoryId) });
    if (options.title) wx.setNavigationBarTitle({ title: options.title });
    this.loadCats(); this.loadFilms();
  },

  onReachBottom() {
    if (!this.data.noMore && !this.data.loading) { this.setData({ page: this.data.page + 1 }); this.loadFilms(true); }
  },

  onPullDownRefresh() {
    this.setData({ page: 1, films: [], noMore: false });
    Promise.all([this.loadCats(), this.loadFilms()]).then(() => wx.stopPullDownRefresh());
  },

  async loadCats() {
    try { const cats = await api.get('/categories'); this.setData({ categories: cats || [] }); } catch (e) {}
  },

  async loadFilms(append) {
    this.setData({ loading: true });
    try {
      const p = { page: this.data.page, pageSize: this.data.pageSize };
      if (this.data.currentCategoryId > 0) p.categoryId = this.data.currentCategoryId;
      if (this.data.currentTexture) p.texture = this.data.currentTexture;
      if (this.data.keyword) p.keyword = this.data.keyword;
      if (this.data.sort) p.sort = this.data.sort;
      if (this.data.isHot) p.isHot = 1;
      if (this.data.isNew) p.isNew = 1;

      const data = await api.get('/films', p);
      const list = append ? [...this.data.films, ...(data.list || [])] : (data.list || []);
      this.setData({ films: list, loading: false, noMore: list.length >= (data.total || 0) });
    } catch (e) { this.setData({ loading: false }); }
  },

  onKw(e) { this.setData({ keyword: e.detail.value }); },
  onSearch() { this.setData({ page: 1, films: [], noMore: false }); this.loadFilms(); },
  onCatFilter(e) { this.setData({ currentCategoryId: Number(e.currentTarget.dataset.id), page: 1, films: [], noMore: false }); this.loadFilms(); },
  onTexFilter(e) { this.setData({ currentTexture: e.currentTarget.dataset.texture, page: 1, films: [], noMore: false }); this.loadFilms(); },
  onSort(e) { this.setData({ sort: e.currentTarget.dataset.sort, page: 1, films: [], noMore: false }); this.loadFilms(); },
  onToggleNew() { this.setData({ isNew: this.data.isNew ? 0 : 1, page: 1, films: [], noMore: false }); this.loadFilms(); },
  onToggleHot() { this.setData({ isHot: this.data.isHot ? 0 : 1, page: 1, films: [], noMore: false }); this.loadFilms(); },
  onTap(e) { wx.navigateTo({ url: '/pages/films/detail/detail?id=' + e.currentTarget.dataset.id }); }
});
