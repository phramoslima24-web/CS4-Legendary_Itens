package br.cs4legendary.ability;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Recargas validadas no servidor. O jogo sincroniza a animação com o cliente, mas
 * esquece a recarga ao reconectar ou renascer; este mapa a restaura, impedindo burlas.
 */
public final class CooldownKeeper {
	private static final Map<UUID, Map<Item, Long>> ENDS = new HashMap<>();

	private CooldownKeeper() {
	}

	public static void start(ServerPlayer player, ItemStack stack, int ticks) {
		player.getCooldowns().addCooldown(stack, ticks);
		long end = player.level().getServer().overworld().getGameTime() + ticks;
		ENDS.computeIfAbsent(player.getUUID(), id -> new HashMap<>()).put(stack.getItem(), end);
	}

	private static void restore(ServerPlayer player) {
		Map<Item, Long> items = ENDS.get(player.getUUID());

		if (items == null) {
			return;
		}

		long now = player.level().getServer().overworld().getGameTime();
		items.values().removeIf(end -> end <= now);
		items.forEach((item, end) -> player.getCooldowns().addCooldown(new ItemStack(item), (int) (end - now)));

		if (items.isEmpty()) {
			ENDS.remove(player.getUUID());
		}
	}

	public static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> restore(handler.getPlayer()));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> restore(newPlayer));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ENDS.clear());
	}
}
