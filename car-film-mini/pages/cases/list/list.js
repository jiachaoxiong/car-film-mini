const api = require('../../../utils/api');
const { CAR_BRANDS } = require('../../../utils/constants');

Page({
  data: { cases: [], brands: [], currentBrand: '', page: 1, pageSize: 10, loading: false, noMore: false },

  onLoad() {
    this.setData({ brands: CAR_BRANDS || ['宝马','奔驰','奥迪','特斯拉','保时捷','丰田','本田','比亚迪','大众','凯迪拉克'] });
    this.load();
  },
  onReachBottom() { if (!this.data.noMore && !this.data.loading) { this.setData({ page: this.data.page + 1 }); this.load(true); } },
  onPullDownRefresh() { this.setData({ page: 1, cases: [], noMore: false }); this.load().then(() => wx.stopPullDownRefresh()); },

  async load(append) {
    this.setData({ loading: true });
    try {
      const p = { page: this.data.page, pageSize: this.data.pageSize };
      if (this.data.currentBrand) p.carBrand = this.data.currentBrand;
      const data = await api.get('/cases', p);
      const list = append ? [...this.data.cases, ...(data.list||[])] : (data.list||[]);
      this.setData({ cases: list, loading: false, noMore: list.length >= (data.total||0) });
    } catch (e) { this.setData({ loading: false }); }
  },

  onBrand(e) { this.setData({ currentBrand: e.currentTarget.dataset.brand||"", page: 1, cases: [], noMore: false }); this.load(); },
  onTap(e) { wx.navigateTo({ url: '/pages/cases/detail/detail?id=' + e.currentTarget.dataset.id }); }
});
