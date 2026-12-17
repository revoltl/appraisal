package com.ruivo.appraisal.network;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    private ModNetwork() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetwork::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(SharingPayload.TYPE, SharingPayload.CODEC, SharingPayload::handle);
        registrar.playToClient(SharingHighlights.TYPE, SharingHighlights.CODEC,
                (packet, context) -> com.ruivo.appraisal.client.SharingOverlay.show(packet));
        registrar.playToServer(StorageScrollPayload.TYPE, StorageScrollPayload.STREAM_CODEC,
                StorageScrollPayload::handle);
    }
}
