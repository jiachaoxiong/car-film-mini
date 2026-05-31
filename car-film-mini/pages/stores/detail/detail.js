
const api=require("../../../utils/api");
Page({data:{store:null},onLoad(o){if(o.id){api.get("/stores/"+o.id).then(s=>this.setData({store:s})).catch(()=>wx.showToast({title:"加载失败",icon:"none"}));}},
onCase(e){wx.navigateTo({url:"/pages/cases/detail/detail?id="+e.currentTarget.dataset.id});},
onAppt(){const s=this.data.store;wx.navigateTo({url:"/pages/order/create/create?type=appointment&storeId="+(s?s.id:"")});}});