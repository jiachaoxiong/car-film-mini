
const api=require("../../../utils/api");
Page({data:{isAppt:false,carBrand:"",carModel:"",carPlate:"",contactName:"",contactPhone:"",remark:""},
onLoad(o){if(o.type==="appointment"){this.setData({isAppt:true});wx.setNavigationBarTitle({title:"预约看膜"});}},
onF(e){const d={};d[e.currentTarget.dataset.f]=e.detail.value;this.setData(d);},
onSubmit(){const d=this.data;if(!d.contactName||!d.contactPhone){wx.showToast({title:"请填写联系人信息",icon:"none"});return;}
const body={carBrand:d.carBrand,carModel:d.carModel,carPlate:d.carPlate,contactName:d.contactName,contactPhone:d.contactPhone,remark:d.remark};
const p=d.isAppt?api.post("/appointments",body):api.post("/orders",{...body,items:[]});
p.then(r=>{wx.showToast({title:"提交成功",icon:"success"});setTimeout(()=>wx.navigateBack(),1500);}).catch(e=>{});}});