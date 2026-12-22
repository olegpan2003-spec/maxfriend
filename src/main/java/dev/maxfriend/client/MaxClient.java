package dev.maxfriend.client;

import dev.maxfriend.MaxMod;
import dev.maxfriend.Net;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class MaxClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(MaxModel.LAYER, MaxModel::data);
        EntityRendererRegistry.register(MaxMod.MAX, MaxRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(Net.Open.ID, (p, context) -> {
            if (context.client().currentScreen instanceof SkillScreen screen) screen.update(p);
            else context.client().setScreen(new SkillScreen(p));
        });
    }
}
