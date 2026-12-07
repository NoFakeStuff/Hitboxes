package com.example.hitboxmod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class HitboxCommand {
    public static void register(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("hitboxes")
            .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
            // /hitboxes reset
            .then(CommandManager.literal("reset").executes(c -> {
                LivingEntity e = living(c);
                if (e == null) return 0;
                e.removeAttached(HitboxMod.HITBOX);
                e.calculateDimensions();
                c.getSource().sendFeedback(() -> Text.literal("Hitbox reset"), true);
                return 1;
            }))
            // /hitboxes <size>  -> width in blocks, height scales proportionally
            .then(CommandManager.argument("size", FloatArgumentType.floatArg(0.1f, 64f))
                .executes(c -> {
                    LivingEntity e = living(c);
                    if (e == null) return 0;
                    float w = FloatArgumentType.getFloat(c, "size");
                    EntityDimensions def = e.getType().getDimensions();
                    return apply(c, e, w, w * def.height() / def.width());
                })
                // /hitboxes <size> <height>
                .then(CommandManager.argument("height", FloatArgumentType.floatArg(0.1f, 64f))
                    .executes(c -> {
                        LivingEntity e = living(c);
                        if (e == null) return 0;
                        return apply(c, e, FloatArgumentType.getFloat(c, "size"), FloatArgumentType.getFloat(c, "height"));
                    }))));
    }

    private static LivingEntity living(CommandContext<ServerCommandSource> c) {
        Entity e = c.getSource().getEntity();
        if (e instanceof LivingEntity le) return le;
        c.getSource().sendError(Text.literal("Must be run by a mob or player (use /execute as <entity> run hitboxes <size>)"));
        return null;
    }

    private static int apply(CommandContext<ServerCommandSource> c, LivingEntity e, float w, float h) {
        e.setAttached(HitboxMod.HITBOX, new HitboxData(w, h));
        e.calculateDimensions();
        c.getSource().sendFeedback(() -> Text.literal("Hitbox set to " + w + " wide x " + h + " tall"), true);
        return 1;
    }
}
