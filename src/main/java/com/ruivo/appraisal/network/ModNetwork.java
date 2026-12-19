package com.ruivo.appraisal.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final SimpleChannel BUS = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("appraisal","main"),()->"1","1"::equals,"1"::equals);

    public static void register(net.minecraftforge.eventbus.api.IEventBus ignored) {
        BUS.messageBuilder(SharingPayload.class,0,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SharingPayload::write).decoder(SharingPayload::read)
                .consumerMainThread((packet,ctx)->Client.update(packet)).add();
        BUS.messageBuilder(SharingHighlights.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SharingHighlights::write).decoder(SharingHighlights::read)
                .consumerMainThread((packet,ctx)->Client.show(packet)).add();
        BUS.messageBuilder(StorageScrollPayload.class,2,NetworkDirection.PLAY_TO_SERVER)
                .encoder((packet,buf)->buf.writeVarInt(packet.scroll()))
                .decoder(buf->new StorageScrollPayload(buf.readVarInt()))
                .consumerMainThread((packet,ctx)->{
                    var player=ctx.get().getSender();
                    if(player!=null && player.containerMenu instanceof com.ruivo.appraisal.machine.AppraisalMachineMenu menu
                            && menu.stillValid(player)) menu.handleStoragePage(packet.scroll());
                }).add();
    }
    public static void sendToPlayer(ServerPlayer target,Object packet){
        BUS.send(PacketDistributor.PLAYER.with(()->target),packet);
    }
    public static void sendToServer(StorageScrollPayload packet){BUS.sendToServer(packet);}

    private static class Client {
        static void update(SharingPayload packet){
            var player=net.minecraft.client.Minecraft.getInstance().player;
            if(player!=null && player.containerMenu instanceof com.ruivo.appraisal.machine.SharingMenu menu
                    && menu.containerId==packet.menuId())menu.receive(packet.view());
        }
        static void show(SharingHighlights packet){com.ruivo.appraisal.client.SharingOverlay.show(packet);}
    }
}
