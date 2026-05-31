const api = require("../../../utils/api");
Page({data:{stores:[],cities:[],currentCity:"",page:1,pageSize:20,loading:false,noMore:false},
onLoad(){this.loadCities();this.loadStores();},
onReachBottom(){if(!this.data.noMore&&!this.data.loading){this.setData({page:this.data.page+1});this.loadStores(true);}},
onPullDownRefresh(){this.setData({page:1,stores:[],noMore:false});Promise.all([this.loadCities(),this.loadStores()]).then(()=>wx.stopPullDownRefresh());},
async loadCities(){try{const cities=await api.get("/stores/cities");this.setData({cities:cities&&cities.length?cities:["上海","北京","广州","深圳"]});}catch(e){this.setData({cities:["上海","北京","广州","深圳"]});}},
async loadStores(append){this.setData({loading:true});try{const p={page:this.data.page,pageSize:this.data.pageSize};if(this.data.currentCity)p.city=this.data.currentCity;const data=await api.get("/stores",p);const list=append?[...this.data.stores,...(data.list||[])]:(data.list||[]);this.setData({stores:list,loading:false,noMore:list.length>=(data.total||0)});}catch(e){this.setData({loading:false});}},
onCity(e){this.setData({currentCity:e.currentTarget.dataset.city||"",page:1,stores:[],noMore:false});this.loadStores();},
onTap(e){wx.navigateTo({url:"/pages/stores/detail/detail?id="+e.currentTarget.dataset.id});}});