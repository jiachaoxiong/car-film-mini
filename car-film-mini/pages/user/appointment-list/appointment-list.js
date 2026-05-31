
const api=require("../../../utils/api");
const{APPOINTMENT_STATUS}=require("../../../utils/constants");
Page({data:{tabs:[{key:"",label:"全部"},{key:"pending",label:"待确认"},{key:"confirmed",label:"已确认"},{key:"completed",label:"已完成"}],currentTab:"",appointments:[],page:1,loading:false,noMore:false,statusMap:APPOINTMENT_STATUS},
onLoad(){this.load();},
onReachBottom(){if(!this.data.noMore&&!this.data.loading){this.setData({page:this.data.page+1});this.load(true);}},
onPullDownRefresh(){this.setData({page:1,appointments:[],noMore:false});this.load().then(()=>wx.stopPullDownRefresh());},
async load(append){this.setData({loading:true});try{const p={page:this.data.page,pageSize:20};if(this.data.currentTab)p.status=this.data.currentTab;const d=await api.get("/appointments",p);const list=append?[...this.data.appointments,...(d.list||[])]:(d.list||[]);this.setData({appointments:list,loading:false,noMore:list.length>=(d.total||0)});}catch(e){this.setData({loading:false});}},
onTab(e){this.setData({currentTab:e.currentTarget.dataset.key,page:1,appointments:[],noMore:false});this.load();},
onCancel(e){const id=e.currentTarget.dataset.id;wx.showModal({title:"",content:"确定取消预约?",success:async r=>{if(r.confirm){try{await api.put("/appointments/"+id+"/cancel");wx.showToast({title:"已取消"});this.setData({page:1,appointments:[],noMore:false});this.load();}catch(e){}}}});}});