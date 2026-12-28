package com.prsocial.app;

public class DeviceProfile {
    public String id, label, model, android;
    public int screenW, screenH;
    public float pixelRatio;
    public int cores, mem;
    public String webglVendor, webglRenderer;

    public DeviceProfile(String id, String label, String model, String android,
                         int screenW, int screenH, float pixelRatio,
                         int cores, int mem,
                         String webglVendor, String webglRenderer) {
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
    }

    public String platformVersion() {
        if (android == null || android.isEmpty()) return "14.0.0";
        String[] parts = android.split("\\.");
        if (parts.length == 1) return parts[0] + ".0.0";
        if (parts.length == 2) return android + ".0";
        return android;
    }
}
