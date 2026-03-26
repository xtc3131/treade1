"use strict";const e=require("../utils/request.js");exports.deleteFileByPath=function(t,s={}){return e.request.delete(`/file/path?filePath=${encodeURIComponent(t)}`,s)},exports.getBusinessFiles=function(t,s,n={}){return e.request.get(`/file/business/${t}/${s}`,null,n)};
//# sourceMappingURL=../../.sourcemap/mp-weixin/apis/file.js.map
