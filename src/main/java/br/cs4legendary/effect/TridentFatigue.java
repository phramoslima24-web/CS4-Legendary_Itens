package br.cs4legendary.effect;

import br.cs4legendary.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/** Cansaço de Mineração III por 10 segundos, no golpe corpo a corpo ou no arremesso. */
public final class TridentFatigue {
	private TridentFatigue() {
	}

	/**
	 * getWeaponItem() também devolve o item da mão em habilidades cujo autor é o jogador
	 * (rajada sônica, bafo). Só golpes diretos e o tridente arremessado contam.
	 */
	private static boolean isTridentHit(DamageSource source) {
		return source.is(DamageTypes.PLAYER_ATTACK)
				|| source.is(DamageTypes.MOB_ATTACK)
				|| source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
				|| source.is(DamageTypes.TRIDENT);
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			ItemStack weapon = source.getWeaponItem();

			if (!blocked && isTridentHit(source) && weapon != null && ModItems.is(weapon, ModItems.TRIDENTE)) {
				entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 200, 2));
			}
		});
	}
}
