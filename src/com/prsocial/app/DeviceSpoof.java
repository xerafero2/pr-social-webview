package com.prsocial.app;

import android.webkit.WebView;
import org.json.JSONObject;

public class DeviceSpoof {

    public static final DeviceProfile[] PROFILES = new DeviceProfile[]{
        p("pixel8pro", "Google Pixel 8 Pro", "Pixel 8 Pro", "14", 448, 998, 2.25f, 9, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel8", "Google Pixel 8", "Pixel 8", "14", 412, 915, 2.625f, 9, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel7pro", "Google Pixel 7 Pro", "Pixel 7 Pro", "13", 412, 892, 2.625f, 8, 8,
          "ARM", "Mali-G710", "Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel7", "Google Pixel 7", "Pixel 7", "13", 412, 915, 2.625f, 8, 8,
          "ARM", "Mali-G710", "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel6", "Google Pixel 6", "Pixel 6", "12", 412, 915, 2.625f, 8, 8,
          "ARM", "Mali-G78", "Mozilla/5.0 (Linux; Android 12; Pixel 6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel9", "Google Pixel 9", "Pixel 9", "15", 412, 924, 2.625f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel9pro", "Google Pixel 9 Pro", "Pixel 9 Pro", "15", 427, 952, 2.25f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel9proxl", "Google Pixel 9 Pro XL", "Pixel 9 Pro XL", "15", 427, 952, 2.25f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro XL) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel10", "Google Pixel 10", "Pixel 10", "16", 412, 924, 2.625f, 8, 8,
          "Imagination Technologies", "PowerVR D-Series DXT-48-1536", "Mozilla/5.0 (Linux; Android 16; Pixel 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("pixel10pro", "Google Pixel 10 Pro", "Pixel 10 Pro", "16", 412, 919, 2.625f, 8, 8,
          "Imagination Technologies", "PowerVR D-Series DXT-48-1536", "Mozilla/5.0 (Linux; Android 16; Pixel 10 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("s23ultra", "Samsung Galaxy S23 Ultra", "SM-S918B", "14", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; SM-S918B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("s23", "Samsung Galaxy S23", "SM-S911B", "14", 360, 780, 3.0f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; SM-S911B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("s24ultra", "Samsung Galaxy S24 Ultra", "SM-S928B", "15", 384, 824, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("s24", "Samsung Galaxy S24", "SM-S921B", "15", 360, 780, 3.0f, 8, 8,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; SM-S921B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("zfold5", "Samsung Galaxy Z Fold 5", "SM-F946B", "14", 374, 842, 2.625f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; SM-F946B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("zflip5", "Samsung Galaxy Z Flip 5", "SM-F731B", "14", 360, 780, 3.0f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; SM-F731B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("a55", "Samsung Galaxy A55", "SM-A556B", "14", 384, 854, 2.8125f, 8, 8,
          "ARM", "Mali-G68", "Mozilla/5.0 (Linux; Android 14; SM-A556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("xiaomi13pro", "Xiaomi 13 Pro", "2210132G", "14", 393, 873, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; 2210132G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("xiaomi13", "Xiaomi 13", "2211133G", "14", 393, 873, 3.0f, 8, 8,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; 2211133G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("xiaomi14pro", "Xiaomi 14 Pro", "23116PN5BC", "15", 412, 915, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; 23116PN5BC) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("redminote13pro", "Redmi Note 13 Pro", "2312DRA50G", "14", 393, 873, 2.75f, 8, 8,
          "ARM", "Mali-G52", "Mozilla/5.0 (Linux; Android 14; 2312DRA50G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("oneplus11", "OnePlus 11", "CPH2449", "14", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; CPH2449) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("oneplus12", "OnePlus 12", "CPH2573", "15", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; CPH2573) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("oppofindx6", "OPPO Find X6", "PGFM10", "14", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; PGFM10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("vivox100pro", "vivo X100 Pro", "V2324A", "15", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; V2324A) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("realmegt5pro", "Realme GT 5 Pro", "RMX3888", "14", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; RMX3888) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("honormagic6pro", "HONOR Magic6 Pro", "PGT-AN10", "15", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; PGT-AN10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("sonyxperia1v", "Sony Xperia 1 V", "XQ-DQ72", "14", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G715", "Mozilla/5.0 (Linux; Android 14; XQ-DQ72) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("motoedge50pro", "Motorola Edge 50 Pro", "XT2403-2", "15", 360, 780, 3.0f, 8, 12,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; XT2403-2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36"),
        p("rogphone8", "ASUS ROG Phone 8", "ASUS_AI2401_A", "15", 360, 780, 3.0f, 8, 16,
          "ARM", "Mali-G720", "Mozilla/5.0 (Linux; Android 15; ASUS_AI2401_A) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.7977.54 Mobile Safari/537.36")
    };

    private static DeviceProfile p(String id, String label, String model, String android,
                                   int w, int h, float dpr, int cores, int mem,
                                   String vendor, String renderer, String ua) {
        return new DeviceProfile(id, label, model, android, w, h, dpr, cores, mem, vendor, renderer, ua);
    }

    public static DeviceProfile get(int index) {
        return PROFILES[Math.abs(index) % PROFILES.length];
    }

    public static int size() {
        return PROFILES.length;
    }

    public static void inject(WebView view, DeviceProfile d, int seed) {
        if (view == null || d == null) return;
        view.evaluateJavascript(buildJs(d, seed), null);
    }

    public static String buildJs(DeviceProfile d, int seed) {
        String ua = JSONObject.quote(d.ua);
        String vendor = JSONObject.quote(d.webglVendor);
        String renderer = JSONObject.quote("ANGLE (" + d.webglRenderer + ", OpenGL ES 3.2)");

        StringBuilder sb = new StringBuilder();
        sb.append("(function(){");
        sb.append("if(window.__spoofReady)return;window.__spoofReady=true;");
        sb.append("var SEED=").append(seed).append(";");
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
        sb.append("def(nav,'userAgent',").append(ua).append(");");
        sb.append("def(nav,'appVersion',").append(ua).append(".replace('Mozilla/',''));");
        sb.append("try{def(nav,'plugins',[1,2,3,4,5].map(function(i){return {name:'Chrome PDF Plugin '+i,filename:'internal-pdf-viewer',description:'Portable Document Format',length:1};}));}catch(e){}");
        sb.append("try{def(nav,'mimeTypes',[{type:'application/pdf',suffixes:'pdf',description:'Portable Document Format'}].slice(0));}catch(e){}");
        sb.append("try{def(nav,'connection',{effectiveType:'4g',rtt:50,downlink:10,saveData:false});}catch(e){}");
        sb.append("try{nav.getBattery=function(){return Promise.resolve({charging:true,chargingTime:0,dischargingTime:Infinity,level:0.85+Math.floor(rnd(3)*10)/100});};mask(nav.getBattery,'getBattery');}catch(e){}");

        // userAgentData
        sb.append("try{");
        sb.append("var uad={brands:[{brand:'Not)A;Brand',version:'24'},{brand:'Chromium',version:'152'},{brand:'Google Chrome',version:'152'}],mobile:true,platform:'Android'};");
        sb.append("uad.getHighEntropyValues=function(hints){return Promise.resolve({architecture:'arm',bitness:'64',brands:uad.brands,fullVersionList:[{brand:'Not)A;Brand',version:'24.0.0.0'},{brand:'Chromium',version:'152.0.7977.54'},{brand:'Google Chrome',version:'152.0.7977.54'}],mobile:true,model:").append(JSONObject.quote(d.model)).append(",platform:'Android',platformVersion:").append(JSONObject.quote(d.android)).append(",uaFullVersion:'152.0.7977.54'});};mask(uad.getHighEntropyValues,'getHighEntropyValues');");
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

        // timezone
        sb.append("Date.prototype.getTimezoneOffset=function(){return -420;};mask(Date.prototype.getTimezoneOffset,'getTimezoneOffset');");
        sb.append("try{");
        sb.append("var oTZ=Intl.DateTimeFormat.prototype.resolvedOptions;");
        sb.append("Intl.DateTimeFormat.prototype.resolvedOptions=function(){var r=oTZ.apply(this,arguments);r.locale='id-ID';r.timeZone='Asia/Jakarta';r.calendar='gregory';r.numberingSystem='latn';return r;};");
        sb.append("mask(Intl.DateTimeFormat.prototype.resolvedOptions,'resolvedOptions');");
        sb.append("}catch(e){}");

        // WebGL
        sb.append("function hookGL(proto){");
        sb.append("if(!proto)return;");
        sb.append("var oGet=proto.getParameter;");
        sb.append("proto.getParameter=function(p){");
        sb.append("if(p===37445)return ").append(vendor).append(";");
        sb.append("if(p===37446)return ").append(renderer).append(";");
        sb.append("if(p===7938)return 'WebGL 2.0 (OpenGL ES 3.2 Chromium)';");
        sb.append("return oGet.apply(this,arguments);");
        sb.append("};");
        sb.append("mask(proto.getParameter,'getParameter');");
        sb.append("}");
        sb.append("try{hookGL(window.WebGLRenderingContext&&WebGLRenderingContext.prototype);}catch(e){}");
        sb.append("try{hookGL(window.WebGL2RenderingContext&&WebGL2RenderingContext.prototype);}catch(e){}");

        // Canvas
        sb.append("try{");
        sb.append("var cGet=CanvasRenderingContext2D.prototype.getImageData;");
        sb.append("CanvasRenderingContext2D.prototype.getImageData=function(){");
        sb.append("var img=cGet.apply(this,arguments);");
        sb.append("if(img&&img.data&&img.data.length>4){var n=Math.floor(rnd(1)*3);img.data[0]=(img.data[0]+n)%256;img.data[1]=(img.data[1]+n)%256;}");
        sb.append("return img;};mask(CanvasRenderingContext2D.prototype.getImageData,'getImageData');");
        sb.append("var cTo=HTMLCanvasElement.prototype.toDataURL;");
        sb.append("HTMLCanvasElement.prototype.toDataURL=function(){try{var ctx=this.getContext('2d');if(ctx){var img=ctx.getImageData(0,0,1,1);img.data[0]=(img.data[0]+Math.floor(rnd(2)*2))%256;ctx.putImageData(img,0,0);}}catch(e){}return cTo.apply(this,arguments);};");
        sb.append("mask(HTMLCanvasElement.prototype.toDataURL,'toDataURL');");
        sb.append("}catch(e){}");

        // Audio
        sb.append("try{");
        sb.append("var aGet=AudioBuffer.prototype.getChannelData;");
        sb.append("AudioBuffer.prototype.getChannelData=function(){");
        sb.append("var arr=aGet.apply(this,arguments);");
        sb.append("for(var i=0;i<Math.min(arr.length,128);i++){arr[i]+=(rnd(i+5)-0.5)*0.0001;}");
        sb.append("return arr;};mask(AudioBuffer.prototype.getChannelData,'getChannelData');");
        sb.append("}catch(e){}");

        // Fonts & MediaDevices & Permissions
        sb.append("try{var fCheck=document.fonts.check.bind(document.fonts);document.fonts.check=function(f,t){if(/roboto|noto/i.test(f))return true;return fCheck(f,t);};}catch(e){}");
        sb.append("try{var oEnum=navigator.mediaDevices.enumerateDevices.bind(navigator.mediaDevices);navigator.mediaDevices.enumerateDevices=function(){return oEnum().then(function(list){return list.map(function(d,i){return {deviceId:'dev'+i,kind:d.kind,label:d.kind+' '+(i+1),groupId:'grp'+i};});});};}catch(e){}");
        sb.append("try{var oPerm=navigator.permissions.query.bind(navigator.permissions);navigator.permissions.query=function(p){if(p&&p.name==='notifications')return Promise.resolve({state:'default'});return oPerm(p);};}catch(e){}");

        // WebRTC block
        sb.append("try{window.RTCPeerConnection=undefined;window.webkitRTCPeerConnection=undefined;window.RTCDataChannel=undefined;}catch(e){}");
        sb.append("})();");
        return sb.toString();
    }
}
