"use strict";const t=require("../config/site.js");exports.getFullFileUrl=function(r){if(!r)return"";if(r.startsWith("http://")||r.startsWith("https://"))return r;const s=r.startsWith("/")?r:`/${r}`,e=t.getFileUrl();return e?`${e}${s}`:s};
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/fileUtils.js.map
