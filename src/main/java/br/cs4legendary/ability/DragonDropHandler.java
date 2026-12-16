package br.cs4legendary.ability;

import br.cs4legendary.item.LegendaryData;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Trata itens lendários caídos: nunca somem por tempo, e o Dragão dispara ao ser
 * lançado no chão por um jogador. O disparo é adiado para o fim do tick, para não
 * causar dano enquanto o jogo ainda está adicionando a entidade.
 */
public final class DragonDropHandler {
	private record Drop(ServerPlayer player, ItemEntity item) {
	}

	private static final List<Drop> PENDING = new ArrayList<>();

	private DragonDropHandler() {
	}

	public static void register() {
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof ItemEntity item && LegendaryData.isLegendary(item.getItem())) {
				// Ler a idade ANTES de setUnlimitedLifetime(), que a torna negativa. Um item
				// recém-lançado tem idade 0; um recarregado do disco já está negativo.
				boolean justDropped = item.getAge() == 0;
				item.setUnlimitedLifetime();

				if (justDropped && LegendaryData.is(item.getItem(), LegendaryData.Type.DRAGAO)
						&& item.getOwner() instanceof ServerPlayer player) {
					PENDING.add(new Drop(player, item));
				}
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (Drop drop : PENDING) {
				if (drop.player().isAlive() && !drop.player().hasDisconnected() && drop.item().isAlive()) {
					DragonBreath.tryFire(drop.player(), drop.item().getItem());
				}
			}

			PENDING.clear();
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());
	}
}
