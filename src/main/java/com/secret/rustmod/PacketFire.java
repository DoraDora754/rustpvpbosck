package com.secret.rustmod;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketFire implements IMessage {
    public boolean aim;
    public PacketFire() {}
    public PacketFire(boolean aim) { this.aim = aim; }
    @Override public void fromBytes(ByteBuf b) { aim = b.readBoolean(); }
    @Override public void toBytes(ByteBuf b) { b.writeBoolean(aim); }

    public static class Handler implements IMessageHandler<PacketFire, IMessage> {
        @Override public IMessage onMessage(PacketFire m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            final boolean aim = m.aim;
            p.getServerWorld().addScheduledTask(() -> GunLogic.fire(p, aim));
            return null;
        }
    }
}
