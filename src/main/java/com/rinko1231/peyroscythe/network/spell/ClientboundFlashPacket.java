package com.rinko1231.peyroscythe.network.spell;

import com.rinko1231.peyroscythe.PeyroScythe;
import com.rinko1231.peyroscythe.client.FlashOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端 -> 客户端：控制白屏闪光。
 * 分两段发送，保证"传送那一刻屏幕一定是全白"：
 * 1. {@link #MODE_START}：开始淡入并一直保持纯白；
 * 2. 服务端真正执行传送的同一 tick 再发送 {@link #MODE_END}：开始淡出。
 */
public class ClientboundFlashPacket implements CustomPacketPayload {

    public static final byte MODE_START = 0;
    public static final byte MODE_END = 1;

    public static final CustomPacketPayload.Type<ClientboundFlashPacket> TYPE =
            new CustomPacketPayload.Type<>(PeyroScythe.id("flash_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundFlashPacket> STREAM_CODEC =
            CustomPacketPayload.codec(ClientboundFlashPacket::write, ClientboundFlashPacket::new);

    private final byte mode;
    private final int durationTicks;
    private final int argb;

    public ClientboundFlashPacket(byte mode, int durationTicks, int argb) {
        this.mode = mode;
        this.durationTicks = durationTicks;
        this.argb = argb;
    }

    public ClientboundFlashPacket(FriendlyByteBuf buf) {
        this.mode = buf.readByte();
        this.durationTicks = buf.readVarInt();
        this.argb = buf.readInt();
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(this.mode);
        buf.writeVarInt(this.durationTicks);
        buf.writeInt(this.argb);
    }

    public static void handle(ClientboundFlashPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (packet.mode == MODE_END) {
                FlashOverlay.end(packet.durationTicks);
            } else {
                FlashOverlay.start(packet.durationTicks, packet.argb);
            }
        });
    }

    public static ClientboundFlashPacket start(int fadeInTicks, int argb) {
        return new ClientboundFlashPacket(MODE_START, fadeInTicks, argb);
    }

    public static ClientboundFlashPacket end(int fadeOutTicks) {
        return new ClientboundFlashPacket(MODE_END, fadeOutTicks, 0xFFFFFFFF);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
