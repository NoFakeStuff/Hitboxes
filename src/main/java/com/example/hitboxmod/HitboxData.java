package com.example.hitboxmod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record HitboxData(float width, float height) {
    public static final Codec<HitboxData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("width").forGetter(HitboxData::width),
            Codec.FLOAT.fieldOf("height").forGetter(HitboxData::height)
    ).apply(i, HitboxData::new));

    public static final PacketCodec<RegistryByteBuf, HitboxData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, HitboxData::width,
            PacketCodecs.FLOAT, HitboxData::height,
            HitboxData::new);
                                                                            }
