package net.mcreator.uranium.network;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.uranium.UraniumMod;

@EventBusSubscriber
public record TechtreekeyMessage(int eventType, int pressedms) implements CustomPacketPayload {
	public static final Type<TechtreekeyMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumMod.MODID, "key_techtreekey"));
	public static final StreamCodec<RegistryFriendlyByteBuf, TechtreekeyMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, TechtreekeyMessage message) -> {
		buffer.writeInt(message.eventType);
		buffer.writeInt(message.pressedms);
	}, (RegistryFriendlyByteBuf buffer) -> new TechtreekeyMessage(buffer.readInt(), buffer.readInt()));

	@Override
	public Type<TechtreekeyMessage> type() {
		return TYPE;
	}

	public static void handleData(final TechtreekeyMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.SERVERBOUND) {
			context.enqueueWork(() -> {
			}).exceptionally(e -> {
				context.connection().disconnect(Component.literal(e.getMessage()));
				return null;
			});
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		UraniumMod.addNetworkMessage(TechtreekeyMessage.TYPE, TechtreekeyMessage.STREAM_CODEC, TechtreekeyMessage::handleData);
	}
}