package com.secret.rustmod;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Gun in main hand: no melee, no block breaking, no block interaction (holster to interact). */
@Mod.EventBusSubscriber(modid = RustMod.MODID)
public class CommonEvents {
    private static boolean gun(EntityPlayer p) { return p.getHeldItemMainhand().getItem() instanceof ItemGun; }

    @SubscribeEvent public static void attack(AttackEntityEvent e) { if (gun(e.getEntityPlayer())) e.setCanceled(true); }
    @SubscribeEvent public static void lmb(PlayerInteractEvent.LeftClickBlock e) { if (gun(e.getEntityPlayer())) e.setCanceled(true); }
    @SubscribeEvent public static void rmb(PlayerInteractEvent.RightClickBlock e) { if (gun(e.getEntityPlayer())) e.setCanceled(true); }
}
