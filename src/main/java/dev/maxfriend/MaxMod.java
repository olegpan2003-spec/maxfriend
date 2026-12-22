package dev.maxfriend;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class MaxMod implements ModInitializer {
    public static final EntityType<MaxEntity> MAX = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("maxfriend", "max"),
            EntityType.Builder.create(MaxEntity::new, SpawnGroup.CREATURE).dimensions(0.6f, 1.4f).build("max"));

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(MAX, MaxEntity.attributes());
        PayloadTypeRegistry.playS2C().register(Net.Open.ID, Net.Open.CODEC);
        PayloadTypeRegistry.playC2S().register(Net.Learn.ID, Net.Learn.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Net.Learn.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            if (player.getServerWorld().getEntityById(payload.entity()) instanceof MaxEntity max
                    && max.squaredDistanceTo(player) < 100) {
                max.learn(payload.skill(), player);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayerEntity player = handler.player;
            if (player.getCommandTags().contains("maxfriend_met")) return;
            MaxEntity max = MAX.create(player.getServerWorld());
            if (max == null) return;
            max.refreshPositionAndAngles(player.getX() + 1, player.getY(), player.getZ() + 1, 0, 0);
            if (player.getServerWorld().spawnEntity(max)) {
                player.addCommandTag("maxfriend_met");
                max.say(player, "Мяу! Привет. Я Макс, буду жить рядом.");
            }
        }));
    }
}
