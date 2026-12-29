package com.prsocial.app;

import android.webkit.WebView;
import org.json.JSONObject;

public class DeviceSpoof {

    public static final DeviceProfile[] PROFILES = new DeviceProfile[]{
        p("pixel8pro", "Google Pixel 8 Pro", "Pixel 8 Pro", "14", 448, 998, 2.25f, 9, 8, "ARM", "Mali-G715"),
        p("pixel8", "Google Pixel 8", "Pixel 8", "14", 412, 915, 2.625f, 9, 8, "ARM", "Mali-G715"),
        p("pixel7pro", "Google Pixel 7 Pro", "Pixel 7 Pro", "13", 412, 892, 2.625f, 8, 8, "ARM", "Mali-G710"),
        p("pixel7", "Google Pixel 7", "Pixel 7", "13", 412, 915, 2.625f, 8, 8, "ARM", "Mali-G710"),
        p("pixel6", "Google Pixel 6", "Pixel 6", "12", 412, 915, 2.625f, 8, 8, "ARM", "Mali-G78"),
        p("pixel9", "Google Pixel 9", "Pixel 9", "15", 412, 924, 2.625f, 8, 8, "ARM", "Mali-G715"),
        p("pixel9pro", "Google Pixel 9 Pro", "Pixel 9 Pro", "15", 427, 952, 2.25f, 8, 8, "ARM", "Mali-G715"),
        p("pixel9proxl", "Google Pixel 9 Pro XL", "Pixel 9 Pro XL", "15", 427, 952, 2.25f, 8, 8, "ARM", "Mali-G715"),
        p("pixel10", "Google Pixel 10", "Pixel 10", "16", 412, 924, 2.625f, 8, 8, "Imagination Technologies", "PowerVR D-Series DXT-48-1536"),
        p("pixel10pro", "Google Pixel 10 Pro", "Pixel 10 Pro", "16", 412, 919, 2.625f, 8, 8, "Imagination Technologies", "PowerVR D-Series DXT-48-1536"),
        p("s23ultra", "Samsung Galaxy S23 Ultra", "SM-S918B", "14", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("s23", "Samsung Galaxy S23", "SM-S911B", "14", 360, 780, 3.0f, 8, 8, "ARM", "Mali-G715"),
        p("s24ultra", "Samsung Galaxy S24 Ultra", "SM-S928B", "15", 384, 824, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("s24", "Samsung Galaxy S24", "SM-S921B", "15", 360, 780, 3.0f, 8, 8, "ARM", "Mali-G720"),
        p("zfold5", "Samsung Galaxy Z Fold 5", "SM-F946B", "14", 374, 842, 2.625f, 8, 12, "ARM", "Mali-G715"),
        p("zflip5", "Samsung Galaxy Z Flip 5", "SM-F731B", "14", 360, 780, 3.0f, 8, 8, "ARM", "Mali-G715"),
        p("a55", "Samsung Galaxy A55", "SM-A556B", "14", 384, 854, 2.8125f, 8, 8, "ARM", "Mali-G68"),
        p("xiaomi13pro", "Xiaomi 13 Pro", "2210132G", "14", 393, 873, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("xiaomi13", "Xiaomi 13", "2211133G", "14", 393, 873, 3.0f, 8, 8, "ARM", "Mali-G715"),
        p("xiaomi14pro", "Xiaomi 14 Pro", "23116PN5BC", "15", 412, 915, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("redminote13pro", "Redmi Note 13 Pro", "2312DRA50G", "14", 393, 873, 2.75f, 8, 8, "ARM", "Mali-G52"),
        p("oneplus11", "OnePlus 11", "CPH2449", "14", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("oneplus12", "OnePlus 12", "CPH2573", "15", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("oppofindx6", "OPPO Find X6", "PGFM10", "14", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("vivox100pro", "vivo X100 Pro", "V2324A", "15", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("realmegt5pro", "Realme GT 5 Pro", "RMX3888", "14", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("honormagic6pro", "HONOR Magic6 Pro", "PGT-AN10", "15", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("sonyxperia1v", "Sony Xperia 1 V", "XQ-DQ72", "14", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G715"),
        p("motoedge50pro", "Motorola Edge 50 Pro", "XT2403-2", "15", 360, 780, 3.0f, 8, 12, "ARM", "Mali-G720"),
        p("rogphone8", "ASUS ROG Phone 8", "ASUS_AI2401_A", "15", 360, 780, 3.0f, 8, 16, "ARM", "Mali-G720")
    };

    private static DeviceProfile p(String id, String label, String model, String android,
                                   int w, int h, float dpr, int cores, int mem,
                                   String vendor, String renderer) {
        return new DeviceProfile(id, label, model, android, w, h, dpr, cores, mem, vendor, renderer);
    }

    public static DeviceProfile get(int index) {
        return PROFILES[Math.abs(index) % PROFILES.length];
    }

    public static int size() {
        return PROFILES.length;
    }

    public static String buildUa(DeviceProfile d, String chromeFull) {
        return "Mozilla/5.0 (Linux; Android " + d.android + "; " + d.model
                + ") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chromeFull
                + " Mobile Safari/537.36";
    }

    public static void inject(WebView view, DeviceProfile d, int seed, String chromeFull, int chromeMajor) {
        if (view == null || d == null || chromeFull == null) return;
        view.evaluateJavascript(buildMainSpoof(d, seed, chromeFull, chromeMajor), null);
    }

    private static String buildWorkerSpoof(DeviceProfile d, String chromeFull) {
        String ua = buildUa(d, chromeFull);
        StringBuilder sb = new StringBuilder();
        sb.append("(function(){");
        sb.append("var nav=(typeof self!=='undefined'&&self.navigator)?self.navigator:navigator;");
        sb.append("function def(o,k,v){try{Object.defineProperty(o,k,{get:function(){return v;},configurable:true});}catch(e){}}");
        sb.append("def(nav,'userAgent',").append(JSONObject.quote(ua)).append(");");
        sb.append("def(nav,'platform','Linux armv8l');");
        sb.append("def(nav,'hardwareConcurrency',").append(d.cores).append(");");
        sb.append("def(nav,'deviceMemory',").append(d.mem).append(");");
        sb.append("def(nav,'language','id-ID');");
        sb.append("def(nav,'languages',['id-ID','id','en-US','en']);");
        sb.append("def(nav,'webdriver',false);");
        sb.append("})();");
        return sb.toString();
    }

    private static String buildMainSpoof(DeviceProfile d, int seed, String chromeFull, int chromeMajor) {
        String ua = buildUa(d, chromeFull);
        String platformVersion = d.platformVersion();
        String workerSpoof = buildWorkerSpoof(d, chromeFull);
        String vendor = JSONObject.quote(d.webglVendor);
        String renderer = JSONObject.quote("ANGLE (" + d.webglRenderer + ", OpenGL ES 3.2)");

        StringBuilder sb = new StringBuilder();
        sb.append("(function(){");
        sb.append("var SEED=").append(seed).append(";");
        sb.append("window.__spoofSeed=SEED;");
        sb.append("function rnd(i){var x=Math.sin(SEED+i)*10000;return x-Math.floor(x);}");
        sb.append("function mask(fn,name){try{fn.toString=function(){return 'function '+name+'() { [native code] }';};}catch(e){}}");
        sb.append("function def(o,k,v){try{Object.defineProperty(o,k,{get:function(){return v;},configurable:true});}catch(e){}}");

        // navigator
        sb.append("var nav=window.navigator;");
        sb.append("def(nav,'platform','Linux armv8l');");
        sb.append("def(nav,'vendor','Google Inc.');");
        sb.append("def(nav,'hardwareConcurrency',").append(d.cores).append(");");
        sb.append("def(nav,'deviceMemory',").append(d.mem).append(");");
        sb.append("def(nav,'language','id-ID');");
        sb.append("def(nav,'languages',['id-ID','id','en-US','en']);");
        sb.append("def(nav,'webdriver',false);");
        sb.append("def(nav,'maxTouchPoints',5);");
        sb.append("def(nav,'userAgent',").append(JSONObject.quote(ua)).append(");");
        String appVer = ua.startsWith("Mozilla/") ? ua.substring(8) : ua;
        sb.append("def(nav,'appVersion',").append(JSONObject.quote(appVer)).append(");");

        // userAgentData
        sb.append("try{");
        sb.append("var uadBrands=[{brand:'Not)A;Brand',version:'24'},{brand:'Chromium',version:'").append(chromeMajor).append("'},{brand:'Google Chrome',version:'").append(chromeMajor).append("'}];");
        sb.append("var uad={brands:uadBrands,mobile:true,platform:'Android'};");
        sb.append("uad.getHighEntropyValues=function(h){");
        sb.append("  return Promise.resolve({");
        sb.append("    architecture:'arm',bitness:'64',brands:uadBrands,");
        sb.append("    fullVersionList:[{brand:'Not)A;Brand',version:'24.0.0.0'},{brand:'Chromium',version:'").append(chromeFull).append("'},{brand:'Google Chrome',version:'").append(chromeFull).append("'}],");
        sb.append("    mobile:true,model:").append(JSONObject.quote(d.model)).append(",");
        sb.append("    platform:'Android',platformVersion:").append(JSONObject.quote(platformVersion)).append(",");
        sb.append("    uaFullVersion:'").append(chromeFull).append("',fullVersion:'").append(chromeFull).append("'");
        sb.append("  });");
        sb.append("};");
        sb.append("mask(uad.getHighEntropyValues,'getHighEntropyValues');");
        sb.append("def(nav,'userAgentData',uad);");
        sb.append("}catch(e){}");

        // screen
        sb.append("var scr=window.screen;");
        sb.append("def(scr,'width',").append(d.screenW).append(");");
        sb.append("def(scr,'height',").append(d.screenH).append(");");
        sb.append("def(scr,'availWidth',").append(d.screenW).append(");");
        sb.append("def(scr,'availHeight',").append(Math.max(320, d.screenH - 56)).append(");");
        sb.append("def(scr,'colorDepth',24);");
        sb.append("def(scr,'pixelDepth',24);");
        sb.append("def(window,'devicePixelRatio',").append(d.pixelRatio).append(");");
        sb.append("def(window,'outerWidth',").append(d.screenW).append(");");
        sb.append("def(window,'outerHeight',").append(d.screenH).append(");");

        // timezone & locale
        sb.append("Date.prototype.getTimezoneOffset=function(){return -420;};mask(Date.prototype.getTimezoneOffset,'getTimezoneOffset');");
        sb.append("try{var oTZ=Intl.DateTimeFormat.prototype.resolvedOptions;");
        sb.append("Intl.DateTimeFormat.prototype.resolvedOptions=function(){var r=oTZ.apply(this,arguments);r.locale='id-ID';r.timeZone='Asia/Jakarta';r.calendar='gregory';r.numberingSystem='latn';return r;};");
        sb.append("mask(Intl.DateTimeFormat.prototype.resolvedOptions,'resolvedOptions');}catch(e){}");

        // WebGL
        sb.append("function hookGL(proto){");
        sb.append("if(!proto)return;");
        sb.append("var oGet=proto.getParameter;");
        sb.append("proto.getParameter=function(p){");
        sb.append("if(p===37445)return ").append(vendor).append(";");
        sb.append("if(p===37446)return ").append(renderer).append(";");
        sb.append("if(p===7938)return 'WebGL 2.0 (OpenGL ES 3.2 Chromium)';");
        sb.append("if(p===3379)return 8192;");
        sb.append("if(p===34076)return 8192;");
        sb.append("if(p===34024)return 8192;");
        sb.append("if(p===3386)return new Int32Array([8192,8192]);");
        sb.append("if(p===34930)return 16;");
        sb.append("if(p===35661)return 32;");
        sb.append("if(p===35660)return 16;");
        sb.append("if(p===34921)return 16;");
        sb.append("return oGet.apply(this,arguments);};");
        sb.append("mask(proto.getParameter,'getParameter');");
        sb.append("var oExt=proto.getSupportedExtensions;");
        sb.append("proto.getSupportedExtensions=function(){return ['EXT_color_buffer_float','EXT_texture_filter_anisotropic','OES_texture_float_linear','WEBGL_compressed_texture_astc','WEBGL_debug_renderer_info','WEBGL_lose_context'];};");
        sb.append("mask(proto.getSupportedExtensions,'getSupportedExtensions');");
        sb.append("}");
        sb.append("try{hookGL(window.WebGLRenderingContext&&WebGLRenderingContext.prototype);}catch(e){}");
        sb.append("try{hookGL(window.WebGL2RenderingContext&&WebGL2RenderingContext.prototype);}catch(e){}");

        // Canvas deterministik (fix alpha=0 & hook toBlob/Offscreen)
        sb.append("function applyNoise(img, seed){");
        sb.append("  if(!img||!img.data||img.data.length<4)return;");
        sb.append("  var d=img.data;var s=((seed||1337)%100000)*0.001;var any=false;");
        sb.append("  for(var i=0;i<d.length;i+=4){");
        sb.append("    var p=i>>2;");
        sb.append("    if(d[i+3]===0)continue;");
        sb.append("    var x=Math.sin(s+p*12.9898+78.233)*43758.5453;");
        sb.append("    var n=x-Math.floor(x);var delta=n>0.5?1:-1;");
        sb.append("    if(p%2===0){d[i]=Math.max(0,Math.min(255,d[i]+delta));any=true;}");
        sb.append("    if(p%3===0){d[i+1]=Math.max(0,Math.min(255,d[i+1]+delta));}");
        sb.append("    if(p%5===0){d[i+2]=Math.max(0,Math.min(255,d[i+2]+delta));}");
        sb.append("  }");
        sb.append("  if(!any&&d.length>=4){var v=((seed||1337)%251)+1;d[0]=(d[0]+v)%256;}");
        sb.append("}");
        sb.append("if(!window.__prCanvasHooked){");
        sb.append("  window.__prCanvasHooked=true;");
        sb.append("  var proto2d=window.CanvasRenderingContext2D&&CanvasRenderingContext2D.prototype;");
        sb.append("  var origGet2d=proto2d&&proto2d.getImageData;");
        sb.append("  var origPut2d=proto2d&&proto2d.putImageData;");
        sb.append("  if(proto2d&&origGet2d){");
        sb.append("    proto2d.getImageData=function(){");
        sb.append("      var img=origGet2d.apply(this,arguments);");
        sb.append("      applyNoise(img,window.__spoofSeed);");
        sb.append("      return img;");
        sb.append("    };");
        sb.append("    mask(proto2d.getImageData,'getImageData');");
        sb.append("  }");
        sb.append("  if(proto2d&&origPut2d){mask(origPut2d,'putImageData');}");
        sb.append("  var origToData=HTMLCanvasElement.prototype.toDataURL;");
        sb.append("  HTMLCanvasElement.prototype.toDataURL=function(){");
        sb.append("    try{");
        sb.append("      var w=this.width,h=this.height;");
        sb.append("      if(!w||!h||!origGet2d||!origPut2d)return origToData.apply(this,arguments);");
        sb.append("      var tmp=document.createElement('canvas');tmp.width=w;tmp.height=h;");
        sb.append("      var tctx=tmp.getContext('2d');tctx.drawImage(this,0,0);");
        sb.append("      var img=origGet2d.call(tctx,0,0,w,h);");
        sb.append("      applyNoise(img,window.__spoofSeed);");
        sb.append("      origPut2d.call(tctx,img,0,0);");
        sb.append("      return origToData.apply(tmp,arguments);");
        sb.append("    }catch(e){return origToData.apply(this,arguments);}");
        sb.append("  };");
        sb.append("  mask(HTMLCanvasElement.prototype.toDataURL,'toDataURL');");
        sb.append("  var origToBlob=HTMLCanvasElement.prototype.toBlob;");
        sb.append("  if(origToBlob){");
        sb.append("    HTMLCanvasElement.prototype.toBlob=function(){");
        sb.append("      try{");
        sb.append("        var w=this.width,h=this.height;");
        sb.append("        if(!w||!h||!origGet2d||!origPut2d)return origToBlob.apply(this,arguments);");
        sb.append("        var tmp=document.createElement('canvas');tmp.width=w;tmp.height=h;");
        sb.append("        var tctx=tmp.getContext('2d');tctx.drawImage(this,0,0);");
        sb.append("        var img=origGet2d.call(tctx,0,0,w,h);");
        sb.append("        applyNoise(img,window.__spoofSeed);");
        sb.append("        origPut2d.call(tctx,img,0,0);");
        sb.append("        return origToBlob.apply(tmp,arguments);");
        sb.append("      }catch(e){return origToBlob.apply(this,arguments);}");
        sb.append("    };");
        sb.append("    mask(HTMLCanvasElement.prototype.toBlob,'toBlob');");
        sb.append("  }");
        sb.append("  if(window.OffscreenCanvasRenderingContext2D){");
        sb.append("    var op=OffscreenCanvasRenderingContext2D.prototype;");
        sb.append("    var oOffGet=op.getImageData;");
        sb.append("    if(oOffGet){");
        sb.append("      op.getImageData=function(){");
        sb.append("        var img=oOffGet.apply(this,arguments);");
        sb.append("        applyNoise(img,window.__spoofSeed);");
        sb.append("        return img;");
        sb.append("      };");
        sb.append("      mask(op.getImageData,'getImageData');");
        sb.append("    }");
        sb.append("    if(window.OffscreenCanvas&&OffscreenCanvas.prototype.convertToBlob){");
        sb.append("      var oConv=OffscreenCanvas.prototype.convertToBlob;");
        sb.append("      OffscreenCanvas.prototype.convertToBlob=function(){");
        sb.append("        try{");
        sb.append("          var w=this.width,h=this.height;");
        sb.append("          var tmp=new OffscreenCanvas(w,h);var tctx=tmp.getContext('2d');");
        sb.append("          tctx.drawImage(this,0,0);");
        sb.append("          var img=oOffGet.call(tctx,0,0,w,h);");
        sb.append("          applyNoise(img,window.__spoofSeed);");
        sb.append("          tctx.putImageData(img,0,0);");
        sb.append("          return oConv.apply(tmp,arguments);");
        sb.append("        }catch(e){return oConv.apply(this,arguments);}");
        sb.append("      };");
        sb.append("      mask(OffscreenCanvas.prototype.convertToBlob,'convertToBlob');");
        sb.append("    }");
        sb.append("  }");
        sb.append("}");

        // Audio
        sb.append("try{");
        sb.append("var aGet=AudioBuffer.prototype.getChannelData;");
        sb.append("AudioBuffer.prototype.getChannelData=function(){");
        sb.append("var arr=aGet.apply(this,arguments);");
        sb.append("for(var i=0;i<Math.min(arr.length,128);i++){arr[i]+=(rnd(i+5)-0.5)*0.0001;}");
        sb.append("return arr;};mask(AudioBuffer.prototype.getChannelData,'getChannelData');");
        sb.append("}catch(e){}");

        // Fonts, MediaDevices, Permissions
        sb.append("try{var fCheck=document.fonts.check.bind(document.fonts);document.fonts.check=function(f,t){if(/roboto|noto/i.test(f))return true;return fCheck(f,t);};}catch(e){}");
        sb.append("try{var oEnum=navigator.mediaDevices.enumerateDevices.bind(navigator.mediaDevices);navigator.mediaDevices.enumerateDevices=function(){return oEnum().then(function(list){return list.map(function(d,i){return {deviceId:'dev'+i,kind:d.kind,label:d.kind+' '+(i+1),groupId:'grp'+i};});});};}catch(e){}");
        sb.append("try{var oPerm=navigator.permissions.query.bind(navigator.permissions);navigator.permissions.query=function(p){if(p&&p.name==='notifications')return Promise.resolve({state:'default'});return oPerm(p);};}catch(e){}");

        // Battery & connection
        sb.append("try{nav.getBattery=function(){return Promise.resolve({charging:true,chargingTime:0,dischargingTime:Infinity,level:0.85+Math.floor(rnd(3)*10)/100});};mask(nav.getBattery,'getBattery');}catch(e){}");
        sb.append("try{def(nav,'connection',{effectiveType:'4g',rtt:50,downlink:10,saveData:false});}catch(e){}");

        // WebRTC block
        sb.append("try{window.RTCPeerConnection=undefined;window.webkitRTCPeerConnection=undefined;window.RTCDataChannel=undefined;}catch(e){}");

        // Worker wrapper
        sb.append("try{");
        sb.append("if(!window.__prWorkerHooked){");
        sb.append("  window.__prWorkerHooked=true;");
        sb.append("  var __wSpoof=").append(JSONObject.quote(workerSpoof)).append(";");
        sb.append("  var __OrigW=window.Worker;");
        sb.append("  window.Worker=function(url,opts){");
        sb.append("    try{");
        sb.append("      var abs=new URL(url,location.href).href;");
        sb.append("      var code=__wSpoof+'\\n;try{importScripts('+JSON.stringify(abs)+');}catch(e){}';");
        sb.append("      var blob=new Blob([code],{type:'application/javascript'});");
        sb.append("      return new __OrigW(URL.createObjectURL(blob),opts);");
        sb.append("    }catch(e){return new __OrigW(url,opts);}");
        sb.append("  };");
        sb.append("  mask(window.Worker,'Worker');");
        sb.append("}");
        sb.append("}catch(e){}");

        sb.append("})();");
        return sb.toString();
    }
}
