
const api=require("../../../utils/api");
Page({data:{carImg:"",selectedColor:"#808080",previewImg:"",hotFilms:[]},
onLoad(o){if(o.colorHex)this.setData({selectedColor:decodeURIComponent(o.colorHex)});this.loadHot();},
async loadHot(){try{const f=await api.get("/films/hot");this.setData({hotFilms:f||[]});}catch(e){}},
onUpload(){const t=this;wx.chooseMedia({count:1,mediaType:["image"],success(r){t.setData({carImg:r.tempFiles[0].tempFilePath,previewImg:""});t.onDraw();}});},
onDraw(){const c=this.data;if(!c.carImg)return;const ctx=wx.createCanvasContext("previewCanvas");ctx.drawImage(c.carImg,0,0,375,280);ctx.setFillStyle(c.selectedColor);ctx.setGlobalAlpha(0.45);ctx.fillRect(0,0,375,280);ctx.setGlobalAlpha(1);ctx.draw(false,()=>{wx.canvasToTempFilePath({canvasId:"previewCanvas",success:r=>{this.setData({previewImg:r.tempFilePath});}});});},
onColor(e){this.setData({selectedColor:e.currentTarget.dataset.hex});this.onDraw();},
onOrder(){wx.navigateTo({url:"/pages/order/create/create?type=order"});}});