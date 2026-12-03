package com.secret.rustmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

/** Client: input, recoil, ADS, ALT free-look, procedural first-person animations, HUD. */
@Mod.EventBusSubscriber(modid = RustMod.MODID, value = Side.CLIENT)
public class ClientHandler {
    public static final KeyBinding RELOAD   = new KeyBinding("key.rustmod.reload", Keyboard.KEY_R, "key.categories.rustmod");
    public static final KeyBinding FREELOOK = new KeyBinding("key.rustmod.freelook", Keyboard.KEY_LMENU, "key.categories.rustmod");
    private static final Minecraft mc = Minecraft.getMinecraft();

    // ---- config ----
    static final float FREE_MAX_YAW = 130f, FREE_MAX_PITCH = 75f;
    static final float PX = 0.56f, PY = -0.5f, PZ = -0.7f; // rotation pivot ~ grip, view space

    // ---- state ----
    static boolean freeActive;
    static float freeYaw, freePitch, lockYaw, lockPitch;
    static float ads, prevAds, sprint, prevSprint, pt, dt;
    static float pendPitch, pendYaw;
    static int shots;
    static long lastShotWorld = -100, clientNext;
    static long lastNano = System.nanoTime(), shotNano = 0;
    static boolean prevAttack;

    public static void init() {
        ClientRegistry.registerKeyBinding(RELOAD);
        ClientRegistry.registerKeyBinding(FREELOOK);
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        for (Item i : ModItems.ALL)
            ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }

    static float smooth(float x) { x = MathHelper.clamp(x, 0f, 1f); return x * x * (3f - 2f * x); }
    static void rot(float a, float x, float y, float z) {
        GlStateManager.translate(PX, PY, PZ);
        GlStateManager.rotate(a, x, y, z);
        GlStateManager.translate(-PX, -PY, -PZ);
    }
    static ItemGun heldGun() {
        EntityPlayerSP p = mc.player;
        if (p == null) return null;
        Item i = p.getHeldItemMainhand().getItem();
        return i instanceof ItemGun ? (ItemGun) i : null;
    }
    /** 0..1 while reloading, -1 otherwise */
    static float reloadProgress(ItemStack s, float partial) {
        long end = ItemGun.reloadEnd(s), start = ItemGun.reloadStart(s);
        double now = mc.world.getTotalWorldTime() + partial;
        if (end > now && end > start) return MathHelper.clamp((float) ((now - start) / (end - start)), 0f, 1f);
        return -1f;
    }

    // ================= logic tick =================
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        EntityPlayerSP p = mc.player;
        if (p == null || mc.world == null) { freeActive = false; return; }
        ItemStack s = p.getHeldItemMainhand();
        boolean gun = s.getItem() instanceof ItemGun;
        boolean noGui = mc.currentScreen == null;
        long now = p.world.getTotalWorldTime();

        boolean want = FREELOOK.isKeyDown() && noGui && mc.gameSettings.thirdPersonView == 0;
        if (want && !freeActive) { lockYaw = p.rotationYaw; lockPitch = p.rotationPitch; }
        freeActive = want;

        boolean reloading = gun && ItemGun.reloadEnd(s) > now;
        boolean aim = gun && noGui && !reloading && !p.isSprinting() && mc.gameSettings.keyBindUseItem.isKeyDown();
        prevAds = ads; prevSprint = sprint;
        ads += ((aim ? 1f : 0f) - ads) * 0.45f;
        sprint += ((gun && p.isSprinting() ? 1f : 0f) - sprint) * 0.3f;

        if (!gun) { prevAttack = false; return; }
        GunType t = ((ItemGun) s.getItem()).type;

        boolean down = noGui && mc.gameSettings.keyBindAttack.isKeyDown();
        boolean trigger = down && (t.auto || !prevAttack);
        prevAttack = down;
        if (down) mc.playerController.resetBlockRemoving();

        if (trigger && !p.isSprinting() && !reloading && now >= clientNext) {
            RustMod.NET.sendToServer(new PacketFire(ads > 0.5f));
            if (ItemGun.ammo(s) > 0) {
                clientNext = now + t.delay;
                shotNano = System.nanoTime();
                if (now - lastShotWorld > t.delay + 8) shots = 0;
                shots++;
                lastShotWorld = now;
                float climb = Math.min(shots, 10) / 10f;
                float adsMul = 1f - 0.35f * ads;
                pendPitch += t.rPitch * (0.8f + 0.6f * climb) * adsMul;                       // vertical climb
                pendYaw += (float) Math.sin(shots * 0.85) * t.rYaw * Math.min(1f, shots / 5f) * adsMul; // lateral sway
            } else {
                clientNext = now + 6;
            }
        }
        while (RELOAD.isPressed()) {
            if (noGui) RustMod.NET.sendToServer(new PacketReload());
        }
    }

    // ================= per-frame =================
    @SubscribeEvent
    public static void render(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        long n = System.nanoTime();
        dt = Math.min((n - lastNano) / 1e9f, 0.1f);
        lastNano = n;
        pt = e.renderTickTime;
        EntityPlayerSP p = mc.player;
        if (p == null) return;
        if (pendPitch != 0f || pendYaw != 0f) {
            float f = 1f - (float) Math.exp(-dt * 20f);
            float dp = pendPitch * f, dy = pendYaw * f;
            pendPitch -= dp; pendYaw -= dy;
            if (Math.abs(pendPitch) < 0.001f) pendPitch = 0f;
            if (Math.abs(pendYaw) < 0.001f) pendYaw = 0f;
            p.rotationPitch = MathHelper.clamp(p.rotationPitch - dp, -90f, 90f);
            p.prevRotationPitch = MathHelper.clamp(p.prevRotationPitch - dp, -90f, 90f);
            p.rotationYaw += dy;
            p.prevRotationYaw += dy;
            if (freeActive) { lockYaw = p.rotationYaw; lockPitch = p.rotationPitch; }
        }
    }

    // ================= ALT free-look =================
    @SubscribeEvent
    public static void camera(EntityViewRenderEvent.CameraSetup e) {
        EntityPlayerSP p = mc.player;
        if (p == null || e.getEntity() != p) return;
        if (freeActive) {
            float dY = MathHelper.wrapDegrees(p.rotationYaw - lockYaw);
            float dP = p.rotationPitch - lockPitch;
            freeYaw = MathHelper.clamp(freeYaw + dY, -FREE_MAX_YAW, FREE_MAX_YAW);
            freePitch = MathHelper.clamp(freePitch + dP, -FREE_MAX_PITCH, FREE_MAX_PITCH);
            // body (real aim) stays locked
            p.rotationYaw = p.prevRotationYaw = lockYaw;
            p.rotationPitch = p.prevRotationPitch = lockPitch;
            e.setYaw(e.getYaw() - dY + freeYaw);
            e.setPitch(MathHelper.clamp(e.getPitch() - dP + freePitch, -90f, 90f));
        } else if (freeYaw != 0f || freePitch != 0f) {
            float k = (float) Math.exp(-dt * 14f);
            freeYaw *= k; freePitch *= k;
            if (Math.abs(freeYaw) < 0.05f) freeYaw = 0f;
            if (Math.abs(freePitch) < 0.05f) freePitch = 0f;
            e.setYaw(e.getYaw() + freeYaw);
            e.setPitch(MathHelper.clamp(e.getPitch() + freePitch, -90f, 90f));
        }
    }

    // ================= ADS zoom =================
    @SubscribeEvent
    public static void fov(FOVUpdateEvent e) {
        ItemGun g = heldGun();
        if (g == null || e.getEntity() != mc.player) return;
        float a = smooth(prevAds + (ads - prevAds) * pt);
        e.setNewfov(e.getNewfov() * (1f + (g.type.zoom - 1f) * a));
    }

    // ================= first-person animation =================
    @SubscribeEvent
    public static void hand(RenderSpecificHandEvent e) {
        EntityPlayerSP p = mc.player;
        ItemGun g = heldGun();
        if (g == null) return;
        if (e.getHand() == EnumHand.OFF_HAND) { e.setCanceled(true); return; }
        e.setCanceled(true);

        GunType t = g.type;
        ItemStack s = e.getItemStack();
        float partial = e.getPartialTicks();
        float a = smooth(prevAds + (ads - prevAds) * partial);
        float sp = smooth(prevSprint + (sprint - prevSprint) * partial);
        float since = shotNano == 0 ? 99f : (System.nanoTime() - shotNano) / 1e9f;
        float kick = (float) Math.exp(-since * 16f);
        float rp = reloadProgress(s, partial);

        GlStateManager.pushMatrix();

        // free-look: weapon stays on the body. flip signs here if it swings the wrong way
        GlStateManager.rotate(freePitch, 1, 0, 0);
        GlStateManager.rotate(freeYaw, 0, 1, 0);

        // ADS: pull to screen centre
        GlStateManager.translate(-0.56f * a, 0.12f * a, 0.12f * a);

        // idle breathing
        float tt = (mc.world.getTotalWorldTime() + partial) * 0.1f;
        GlStateManager.translate(0f, (float) Math.sin(tt) * 0.002f * (1f - a), 0f);

        // sprint pose
        if (sp > 0f) {
            GlStateManager.translate(0.05f * sp, -0.12f * sp, 0f);
            rot(-30f * sp, 1, 0, 0);
            rot(-25f * sp, 0, 1, 0);
        }

        // recoil kick
        if (kick > 0.01f) {
            float k = kick * (1f - 0.4f * a);
            GlStateManager.translate(0f, 0.01f * k, (0.05f + t.rPitch * 0.02f) * k);
            rot(k * (2.5f + t.rPitch * 1.2f), 1, 0, 0);
        }

        // bolt cycle (after the shot)
        if (t.bolt) {
            float cyc = since / (t.delay * 0.05f);
            if (cyc < 1f) {
                float u = MathHelper.clamp((cyc - 0.15f) / 0.6f, 0f, 1f);
                float b = (float) Math.sin(u * Math.PI);
                GlStateManager.translate(0f, 0f, 0.07f * b);
                rot(-30f * b, 0, 0, 1);
                rot(8f * b, 1, 0, 0);
            }
        }

        // reload: lower, roll, shake while swapping mag, raise
        if (rp >= 0f) {
            float env = rp < 0.15f ? rp / 0.15f : rp > 0.85f ? (1f - rp) / 0.15f : 1f;
            env = smooth(env);
            float mid = (rp > 0.25f && rp < 0.7f) ? 1f : 0f;
            GlStateManager.translate(-0.12f * env, -0.30f * env, 0.05f * env);
            rot(35f * env, 0, 0, 1);
            rot(-20f * env, 0, 1, 0);
            rot(-18f * env, 1, 0, 0);
            GlStateManager.translate(0f, (float) Math.sin(rp * 38f) * 0.012f * mid, 0f);
        }

        mc.getItemRenderer().renderItemInFirstPerson(p, partial, e.getInterpolatedPitch(), e.getHand(), 0f, s, e.getEquipProgress());
        GlStateManager.popMatrix();
    }

    // ================= HUD =================
    @SubscribeEvent
    public static void hudPre(RenderGameOverlayEvent.Pre e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.CROSSHAIRS && heldGun() != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void hud(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        ItemGun g = heldGun();
        EntityPlayerSP p = mc.player;
        if (g == null || p == null || mc.currentScreen != null) return;
        GunType t = g.type;
        ItemStack s = p.getHeldItemMainhand();
        ScaledResolution r = e.getResolution();
        int w = r.getScaledWidth(), h = r.getScaledHeight(), cx = w / 2, cy = h / 2;
        float a = smooth(prevAds + (ads - prevAds) * e.getPartialTicks());

        // dynamic crosshair (gap grows with real spread)
        boolean moving = Math.hypot(p.motionX, p.motionZ) > 0.05;
        float spread = t.spread * (1f - 0.5f * a) * (moving ? 1.6f : 1f) * (p.onGround ? 1f : 3f);
        int gap = 2 + (int) (spread * 3f);
        int col = 0xDDFFFFFF;
        Gui.drawRect(cx, cy, cx + 1, cy + 1, col);
        if (a < 0.6f) {
            Gui.drawRect(cx - gap - 4, cy, cx - gap, cy + 1, col);
            Gui.drawRect(cx + gap + 1, cy, cx + gap + 5, cy + 1, col);
            Gui.drawRect(cx, cy - gap - 4, cx + 1, cy - gap, col);
            Gui.drawRect(cx, cy + gap + 1, cx + 1, cy + gap + 5, col);
        }

        // ammo
        Item ai = t.rifle ? ModItems.AMMO_RIFLE : ModItems.AMMO_PISTOL;
        int reserve = 0;
        for (ItemStack st : p.inventory.mainInventory) if (st.getItem() == ai) reserve += st.getCount();
        int mag = ItemGun.ammo(s);
        FontRenderer f = mc.fontRenderer;
        GlStateManager.pushMatrix();
        GlStateManager.scale(2f, 2f, 1f);
        f.drawStringWithShadow(String.valueOf(mag), (w - 70) / 2f, (h - 40) / 2f, mag == 0 ? 0xFF5555 : 0xFFFFFF);
        GlStateManager.popMatrix();
        f.drawStringWithShadow("/ " + (p.capabilities.isCreativeMode ? "inf" : String.valueOf(reserve)), w - 40, h - 30, 0xAAAAAA);
        f.drawStringWithShadow(t.bolt ? "BOLT" : "AUTO", w - 70, h - 52, 0x88AAAAAA);

        float rp = reloadProgress(s, e.getPartialTicks());
        if (rp >= 0f) {
            Gui.drawRect(w - 110, h - 14, w - 10, h - 11, 0x66000000);
            Gui.drawRect(w - 110, h - 14, w - 110 + (int) (100 * rp), h - 11, 0xFFFFFFFF);
        }
    }
}
