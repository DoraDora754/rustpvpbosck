package com.secret.rustmod;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketReload implements IMessage {
    public PacketReload() {}
    @Override public void fromBytes(ByteBuf b) {}
    @Override public void toBytes(ByteBuf b) {}

    public static class Handler implements IMessageHandler<PacketReload, IMessage> {
        @Override public IMessage onMessage(PacketReload m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> GunLogic.reload(p));
            return null;
        }
    }
}
