package com.secret.rustmod;

import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.util.EnumHelper;

@Mod.EventBusSubscriber(modid = RustMod.MODID)
public class ModItems {

    public static final ItemGun AK47 = new ItemGun(GunType.AK47);
    public static final ItemGun THOMPSON = new ItemGun(GunType.THOMPSON);
    public static final ItemGun MP5 = new ItemGun(GunType.MP5);
    public static final ItemGun BOLT = new ItemGun(GunType.BOLT);

    public static final Item AMMO_RIFLE = basic("ammo_rifle");
    public static final Item AMMO_PISTOL = basic("ammo_pistol");

    public static final ItemArmor.ArmorMaterial METAL = EnumHelper.addArmorMaterial(
            "RUST_METAL",
            RustMod.MODID + ":metal",
            28,
            new int[]{3, 5, 7, 3},
            9,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            1.0F
    );

    public static final Item FACEMASK = armor("metal_facemask", EntityEquipmentSlot.HEAD);
    public static final Item CHEST = armor("metal_chestplate", EntityEquipmentSlot.CHEST);
    public static final Item KILT = armor("roadsign_kilt", EntityEquipmentSlot.LEGS);
    public static final Item BOOTS = armor("metal_boots", EntityEquipmentSlot.FEET);

    public static final Item[] ALL = {
            AK47, THOMPSON, MP5, BOLT,
            AMMO_RIFLE, AMMO_PISTOL,
            FACEMASK, CHEST, KILT, BOOTS
    };

    private static Item basic(String id) {
        Item i = new Item();
        i.setRegistryName(RustMod.MODID, id);
        i.setTranslationKey(RustMod.MODID + "." + id);
        i.setCreativeTab(RustMod.TAB);
        return i;
    }

    private static Item armor(String id, EntityEquipmentSlot slot) {
        ItemArmor a = new ItemArmor(METAL, 0, slot);
        a.setRegistryName(RustMod.MODID, id);
        a.setTranslationKey(RustMod.MODID + "." + id);
        a.setCreativeTab(RustMod.TAB);
        return a;
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(ALL);
    }
}
