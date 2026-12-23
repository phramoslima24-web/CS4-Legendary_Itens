package br.cs4legendary.effect;

import br.cs4legendary.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/** Cansaço de Mineração III por 8 segundos, no arremesso. */
public final class TridentFatigue {
	private TridentFatigue() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			ItemStack weapon = source.getWeaponItem();

			if (!blocked && source.is(DamageTypes.TRIDENT) && weapon != null && ModItems.is(weapon, ModItems.TRIDENTE)) {
				entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 160, 2));
			}
		});
	}
}
