package br.cs4legendary.ability;

import br.cs4legendary.item.ModItems;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Se um jogador com capacete de gêmeo morre, os outros que usam um também morrem. */
public final class TwinLink {
	private static final Set<UUID> PENDING = new HashSet<>();
	private static boolean killing;

	private TwinLink() {
	}

	private static boolean wearsTwin(ServerPlayer player) {
		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		return ModItems.is(head, ModItems.CAPACETE_GEMEO_1) || ModItems.is(head, ModItems.CAPACETE_GEMEO_2);
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			// Uma morte causada pela ligação não dispara outra.
			if (killing || !(entity instanceof ServerPlayer dead) || !wearsTwin(dead)) {
				return;
			}

			MinecraftServer server = dead.level().getServer();

			for (ServerPlayer other : server.getPlayerList().getPlayers()) {
				if (other != dead && !other.isSpectator() && wearsTwin(other)) {
					PENDING.add(other.getUUID());
				}
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (PENDING.isEmpty()) {
				return;
			}

			killing = true;

			for (UUID id : PENDING) {
				ServerPlayer player = server.getPlayerList().getPlayer(id);

				if (player != null && player.isAlive()) {
					player.hurtServer(player.level(), player.damageSources().genericKill(), Float.MAX_VALUE);
				}
			}

			PENDING.clear();
			killing = false;
		});
	}
}
