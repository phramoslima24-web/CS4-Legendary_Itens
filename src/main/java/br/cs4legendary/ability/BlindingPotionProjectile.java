package br.cs4legendary.ability;

import br.cs4legendary.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Projétil da Poção Lendária. Reaproveita o tipo de entidade da bola de neve: os
 * clientes desenham o ícone da poção sem precisar de um renderizador próprio, e a
 * lógica de impacto roda somente no servidor, nesta classe.
 */
public class BlindingPotionProjectile extends ThrowableItemProjectile {
	private static final double RADIUS = 3.0;
	private static final int BLIND_TICKS = 160;

	public BlindingPotionProjectile(ServerLevel level, ServerPlayer owner, ItemStack stack) {
		super(EntityTypes.SNOWBALL, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.POCAO;
	}

	@Override
	protected void onHit(HitResult hit) {
		if (!(level() instanceof ServerLevel level)) {
			return;
		}

		Vec3 impact = hit.getLocation();
		level.sendParticles(ParticleTypes.SQUID_INK, impact.x, impact.y + 0.3, impact.z, 40, 1.0, 0.5, 1.0, 0.05);
		level.sendParticles(ParticleTypes.WITCH, impact.x, impact.y + 0.3, impact.z, 40, 1.2, 0.6, 1.2, 0.1);
		level.playSound(null, impact.x, impact.y, impact.z,
				SoundEvents.SPLASH_POTION_BREAK, SoundSource.PLAYERS, 1.0F, 0.9F);

		if (getOwner() instanceof ServerPlayer owner) {
			BlindingCloud.spawn(level, impact, owner);

			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
					getBoundingBox().inflate(RADIUS), target -> AbilityTargets.canAffect(owner, target))) {
				if (target.distanceToSqr(impact) <= RADIUS * RADIUS + 1.0) {
					target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0), owner);
				}
			}
		}

		discard();
	}
}
