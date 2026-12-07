package com.example.hitboxmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.util.Identifier;

public class HitboxMod implements ModInitializer {
    public static final String ID = "hitboxmod";

    /** Saved with the entity and synced to every client that can see it. */
    public static final AttachmentType<HitboxData> HITBOX = AttachmentRegistry.create(
            Identifier.of(ID, "hitbox"),
            b -> b.persistent(HitboxData.CODEC).syncWith(HitboxData.PACKET_CODEC, AttachmentSyncPredicate.all()));

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> HitboxCommand.register(dispatcher));
    }
}
