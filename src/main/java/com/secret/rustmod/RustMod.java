package com.secret.rustmod;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = RustMod.MODID, name = "Rust Arsenal", version = "1.0.0", acceptedMinecraftVersions = "[1.12.2]")
public class RustMod {

    public static final String MODID = "rustmod";

    public static final SimpleNetworkWrapper NET =
            NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    public static final CreativeTabs TAB = new CreativeTabs("rustmod") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.AK47);
        }
    };

    @SidedProxy(
            clientSide = "com.secret.rustmod.ClientProxy",
            serverSide = "com.secret.rustmod.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        NET.registerMessage(PacketFire.Handler.class, PacketFire.class, 0, Side.SERVER);
        NET.registerMessage(PacketReload.Handler.class, PacketReload.class, 1, Side.SERVER);
        proxy.preInit();
    }
}
