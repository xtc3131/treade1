"use strict";const e=require("../utils/request.js");exports.getFeedbackDetail=function(t,u={}){return e.request.get(`/feedback/detail/${t}`,null,u)},exports.getMyFeedbackList=function(t={}){return e.request.get("/feedback/my",null,t)},exports.submitFeedback=function(t,u={}){return e.request.post("/feedback/submit",t,u)};
//# sourceMappingURL=../../.sourcemap/mp-weixin/apis/feedback.js.map
