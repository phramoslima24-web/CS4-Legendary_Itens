package br.cs4legendary.effect;

import br.cs4legendary.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Efeitos contínuos. Cada efeito dura pouco e é renovado enquanto a condição vale;
 * ao largar o item ele expira sozinho em até 2 segundos. Assim nada precisa ser
 * removido à força, e efeitos de poções ou comandos não são apagados por engano.
 */
public final class HeldEffectsTicker {
	private static final int SHORT = 20;
	private static final int LONG = 40;

	private HeldEffectsTicker() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.isAlive() && !player.isSpectator()) {
					tick(player);
				}
			}
		});
	}

	private static void tick(ServerPlayer player) {
		// Lampião: invisibilidade sem partículas e sem ícone.
		if (holding(player, ModItems.LAMPIAO)) {
			keep(player, MobEffects.INVISIBILITY, 0, SHORT, false, false);
		}

		// Espada: Mau Presságio com partículas e ícone.
		if (holding(player, ModItems.ESPADA)) {
			keep(player, MobEffects.BAD_OMEN, 0, LONG, true, true);
		}

		if (holding(player, ModItems.PENA)) {
			keep(player, MobEffects.LEVITATION, 9, SHORT, false, true);
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

		if (ModItems.is(head, ModItems.CAPACETE_GEMEO_1) || ModItems.is(head, ModItems.CAPACETE_GEMEO_2)) {
			keep(player, MobEffects.WATER_BREATHING, 0, LONG, false, false);
		}

		if (ModItems.is(player.getItemBySlot(EquipmentSlot.FEET), ModItems.BOTA)) {
			keep(player, MobEffects.SPEED, 4, LONG, false, true);
		}

		if (carries(player, ModItems.BATATA)) {
			keep(player, MobEffects.SLOWNESS, 3, LONG, false, true);
		}
	}

	private static boolean holding(ServerPlayer player, Item item) {
		return ModItems.is(player.getMainHandItem(), item) || ModItems.is(player.getOffhandItem(), item);
	}

	/** Inventário inteiro (com armadura e segunda mão), grade de criação 2x2 ou cursor. */
	private static boolean carries(ServerPlayer player, Item item) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (ModItems.is(player.getInventory().getItem(i), item)) {
				return true;
			}
		}

		// Os espaços 1 a 4 da tela de inventário são a grade de criação.
		for (int i = 1; i <= 4; i++) {
			if (ModItems.is(player.inventoryMenu.getSlot(i).getItem(), item)) {
				return true;
			}
		}

		return ModItems.is(player.containerMenu.getCarried(), item);
	}

	private static void keep(ServerPlayer player, Holder<MobEffect> effect, int amplifier, int duration,
			boolean particles, boolean icon) {
		MobEffectInstance current = player.getEffect(effect);

		if (current != null) {
			boolean stronger = current.getAmplifier() > amplifier;
			boolean stillLasting = current.getAmplifier() == amplifier
					&& (current.isInfiniteDuration() || current.getDuration() > duration / 2);

			if (stronger || stillLasting) {
				return;
			}
		}

		player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, particles, icon));
	}
}
