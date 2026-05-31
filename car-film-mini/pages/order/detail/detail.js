
const api=require("../../../utils/api");
const{ORDER_STATUS}=require("../../../utils/constants");
Page({data:{order:null,statusText:""},onLoad(o){if(o.id)this.load(o.id);},
async load(id){try{const r=await api.get("/orders/"+id);this.setData({order:r,statusText:ORDER_STATUS[r.status]||r.status});}catch(e){wx.showToast({title:"加载失败",icon:"none"});}},
onCancel(){const id=this.data.order.id;wx.showModal({title:"",content:"确定取消订单?",success:async r=>{if(r.confirm){try{await api.put("/orders/"+id+"/cancel");wx.showToast({title:"已取消"});this.load(id);}catch(e){}}}});}});