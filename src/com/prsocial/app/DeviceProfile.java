package com.prsocial.app;

public class DeviceProfile {
    public String id, label, model, android;
    public int screenW, screenH;
    public float pixelRatio;
    public int cores, mem;
    public String webglVendor, webglRenderer, ua;

    public DeviceProfile(String id, String label, String model, String android,
                         int screenW, int screenH, float pixelRatio,
                         int cores, int mem,
                         String webglVendor, String webglRenderer, String ua) {
        this.id = id;
        this.label = label;
        this.model = model;
        this.android = android;
        this.screenW = screenW;
        this.screenH = screenH;
        this.pixelRatio = pixelRatio;
        this.cores = cores;
        this.mem = mem;
        this.webglVendor = webglVendor;
        this.webglRenderer = webglRenderer;
        this.ua = ua;
    }
}
