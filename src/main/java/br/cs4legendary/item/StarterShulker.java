package br.cs4legendary.item;

import br.cs4legendary.CS4LegendaryItems;
import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Ao entrar no mundo (novo ou já existente), cada jogador recebe uma única vez
 * uma caixa de shulker preta com todos os itens lendários.
 */
public final class StarterShulker {
	/** Fica salvo nos dados do jogador, inclusive depois de morrer. */
	private static final AttachmentType<Boolean> RECEIVED = AttachmentRegistry.create(
			CS4LegendaryItems.id("recebeu_shulker"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	private StarterShulker() {
	}

	public static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				// Executa na thread do servidor, depois que o jogador terminou de entrar.
				server.execute(() -> give(handler.getPlayer())));
	}

	private static void give(ServerPlayer player) {
		if (player.hasAttached(RECEIVED)) {
			return;
		}

		// Sem espaço livre, não marca como recebido: tenta de novo na próxima entrada.
		if (player.getInventory().getFreeSlot() == -1) {
			player.sendSystemMessage(Component.literal(
					"Inventário cheio. Libere um espaço, saia e entre no mundo para receber os itens lendários."));
			return;
		}

		List<ItemStack> items = ModItems.all().stream().map(ItemStack::new).toList();
		ItemStack box = new ItemStack(BuiltInRegistries.ITEM.getValue(
				Identifier.withDefaultNamespace("black_shulker_box")));
		box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));

		if (player.getInventory().add(box)) {
			player.setAttached(RECEIVED, true);
			player.sendSystemMessage(Component.literal("Você recebeu a caixa com os itens lendários!"));
		}
	}
}
