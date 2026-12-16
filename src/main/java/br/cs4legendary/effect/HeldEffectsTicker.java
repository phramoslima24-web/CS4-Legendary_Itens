package br.cs4legendary.effect;

import br.cs4legendary.item.LegendaryData;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import br.cs4legendary.CS4LegendaryItems;
import net.minecraft.util.Unit;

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
		applyStackProperties(player);
		// Lampião: invisibilidade sem partículas e sem ícone.
		if (holding(player, LegendaryData.Type.LAMPIAO)) {
			keep(player, MobEffects.INVISIBILITY, 0, SHORT, false, false);
		}

		// Espada: Mau Presságio com partículas, sem ícone na HUD.
		if (holding(player, LegendaryData.Type.ESPADA)) {
			keep(player, MobEffects.BAD_OMEN, 0, LONG, true, false);
		}

		if (holding(player, LegendaryData.Type.PENA)) {
			keep(player, MobEffects.LEVITATION, 9, SHORT, false, true);
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

		boolean wearingLegendaryHelmet = LegendaryData.is(head, LegendaryData.Type.CAPACETE_1)
				|| LegendaryData.is(head, LegendaryData.Type.CAPACETE_2);
		var maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		var healthBonusId = CS4LegendaryItems.id("capacete_lendario_vida");
		if (wearingLegendaryHelmet) {
			maxHealth.addOrUpdateTransientModifier(new AttributeModifier(healthBonusId, 10.0,
					AttributeModifier.Operation.ADD_VALUE));
			keep(player, MobEffects.WATER_BREATHING, 0, LONG, false, false);
		} else {
			maxHealth.removeModifier(healthBonusId);
		}

		if (LegendaryData.is(player.getItemBySlot(EquipmentSlot.FEET), LegendaryData.Type.BOTA)) {
			keep(player, MobEffects.SPEED, 4, LONG, false, true);
		}

		if (carries(player, LegendaryData.Type.BATATA)) {
			keep(player, MobEffects.SLOWNESS, 3, LONG, false, true);
		}
	}

	/** Aplica componentes que os itens lendários originais já possuíam, agora na própria pilha marcada. */
	private static void applyStackProperties(ServerPlayer player) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			applyStackProperties(player, player.getInventory().getItem(i));
		}
		applyStackProperties(player, player.getOffhandItem());
		applyStackProperties(player, player.containerMenu.getCarried());
	}

	private static void applyStackProperties(ServerPlayer player, ItemStack stack) {
		LegendaryData.Type type = LegendaryData.get(stack);
		if (type == null) return;
		if (!stack.has(DataComponents.UNBREAKABLE)) stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
		if (type != LegendaryData.Type.ESPADA && type != LegendaryData.Type.PICARETA) return;
		var lookup = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		var enchantments = stack.getEnchantments();
		if (type == LegendaryData.Type.ESPADA) {
			var knockback = lookup.getOrThrow(Enchantments.KNOCKBACK);
			if (enchantments.getLevel(knockback) < 10) {
				EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(knockback, 10));
			}
		} else {
			var efficiency = lookup.getOrThrow(Enchantments.EFFICIENCY);
			var fortune = lookup.getOrThrow(Enchantments.FORTUNE);
			if (enchantments.getLevel(efficiency) < 20 || enchantments.getLevel(fortune) < 10) {
				EnchantmentHelper.updateEnchantments(stack, mutable -> {
					mutable.set(efficiency, 20);
					mutable.set(fortune, 10);
				});
			}
		}
	}

	private static boolean holding(ServerPlayer player, LegendaryData.Type type) {
		return LegendaryData.is(player.getMainHandItem(), type) || LegendaryData.is(player.getOffhandItem(), type);
	}

	/** Inventário inteiro (com armadura e segunda mão), grade de criação 2x2 ou cursor. */
	private static boolean carries(ServerPlayer player, LegendaryData.Type type) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (LegendaryData.is(player.getInventory().getItem(i), type)) {
				return true;
			}
		}

		// Os espaços 1 a 4 da tela de inventário são a grade de criação.
		for (int i = 1; i <= 4; i++) {
			if (LegendaryData.is(player.inventoryMenu.getSlot(i).getItem(), type)) {
				return true;
			}
		}

		return LegendaryData.is(player.containerMenu.getCarried(), type);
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
