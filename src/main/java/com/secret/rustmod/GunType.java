package com.secret.rustmod;

public enum GunType {
    //          id         mag delay dmg    spread rPitch rYaw reload auto   bolt   range head zoom   rifleAmmo
    AK47     ("ak47",      30, 3,   6.0f,  1.4f,  1.5f,  0.6f, 50,   true,  false, 120,  2.0f, 0.85f, true),
    THOMPSON ("thompson",  20, 3,   4.0f,  1.0f,  1.0f,  0.5f, 50,   true,  false, 90,   2.0f, 0.88f, false),
    MP5      ("mp5",       30, 2,   3.5f,  0.9f,  0.8f,  0.4f, 40,   true,  false, 90,   2.0f, 0.88f, false),
    BOLT     ("bolt",      4,  30,  16.0f, 0.05f, 4.5f,  0.3f, 60,   false, true,  300,  3.0f, 0.35f, true);

    public final String id;
    public final int mag, delay, reload, range;       // delay/reload in ticks
    public final float dmg, spread, rPitch, rYaw, head, zoom;
    public final boolean auto, bolt, rifle;

    GunType(String id, int mag, int delay, float dmg, float spread, float rPitch, float rYaw, int reload,
            boolean auto, boolean bolt, int range, float head, float zoom, boolean rifle) {
        this.id = id; this.mag = mag; this.delay = delay; this.dmg = dmg; this.spread = spread;
        this.rPitch = rPitch; this.rYaw = rYaw; this.reload = reload; this.auto = auto; this.bolt = bolt;
        this.range = range; this.head = head; this.zoom = zoom; this.rifle = rifle;
    }
}
