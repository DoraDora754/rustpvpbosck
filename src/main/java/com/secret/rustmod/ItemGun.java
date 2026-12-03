package com.secret.rustmod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemGun extends Item {
    public final GunType type;

    public ItemGun(GunType t) {
        this.type = t;
        setRegistryName(RustMod.MODID, t.id);
        setUnlocalizedName(RustMod.MODID + "." + t.id);
        setMaxStackSize(1);
        setCreativeTab(RustMod.TAB);
    }

    public static NBTTagCompound tag(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return s.getTagCompound();
    }
    public static int ammo(ItemStack s)        { return s.hasTagCompound() ? s.getTagCompound().getInteger("ammo") : 0; }
    public static long reloadEnd(ItemStack s)   { return s.hasTagCompound() ? s.getTagCompound().getLong("reloadEnd") : 0; }
    public static long reloadStart(ItemStack s) { return s.hasTagCompound() ? s.getTagCompound().getLong("reloadStart") : 0; }

    @Override
    public void onUpdate(ItemStack s, World w, Entity e, int slot, boolean sel) {
        if (w.isRemote || !s.hasTagCompound()) return;
        NBTTagCompound n = s.getTagCompound();
        long now = w.getTotalWorldTime();
        if (n.hasKey("pending") && now >= n.getLong("reloadEnd")) {
            n.setInteger("ammo", Math.min(type.mag, n.getInteger("ammo") + n.getInteger("pending")));
            n.removeTag("pending");
            w.playSound(null, e.posX, e.posY, e.posZ, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.PLAYERS, 0.8f, 1.8f);
        }
        if (n.hasKey("boltAt") && now >= n.getLong("boltAt")) {
            n.removeTag("boltAt");
            w.playSound(null, e.posX, e.posY, e.posZ, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.PLAYERS, 0.7f, 1.7f);
        }
    }

    @Override public boolean shouldCauseReequipAnimation(ItemStack o, ItemStack n, boolean slotChanged) {
        return slotChanged || o.getItem() != n.getItem();
    }
    @Override public boolean shouldCauseBlockBreakReset(ItemStack o, ItemStack n) { return false; }
    @Override public boolean onEntitySwing(EntityLivingBase e, ItemStack s) { return true; }
    @Override public boolean onBlockStartBreak(ItemStack s, BlockPos pos, EntityPlayer p) { return true; }
    @Override public boolean canDestroyBlockInCreative(World w, BlockPos pos, ItemStack s, EntityPlayer p) { return false; }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            ItemStack s = new ItemStack(this);
            tag(s).setInteger("ammo", type.mag);
            items.add(s);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, @Nullable World w, List<String> tip, ITooltipFlag f) {
        tip.add("Ammo: " + ammo(s) + "/" + type.mag);
        tip.add(type.auto ? "Fire mode: auto" : "Fire mode: bolt action");
        tip.add("R - reload, RMB - aim, ALT - free look");
    }
}
