"use strict";const t=require("../utils/request.js");exports.getAuthStatus=function(u={}){return t.request.get("/auth/status",null,u)},exports.submitAuth=function(u,s={}){return t.request.post("/auth/submit",u,s)};
//# sourceMappingURL=../../.sourcemap/mp-weixin/apis/auth.js.map
