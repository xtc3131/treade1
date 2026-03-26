"use strict";const e=require("../utils/request.js");exports.getWalletBalance=function(t={}){return e.request.get("/wallet/balance",null,t)},exports.getWalletRecordPage=function(t,r={}){return e.request.get("/wallet/record/page",t,r)},exports.rechargeWallet=function(t,r={}){return e.request.post("/wallet/recharge",t,r)};
//# sourceMappingURL=../../.sourcemap/mp-weixin/apis/wallet.js.map
