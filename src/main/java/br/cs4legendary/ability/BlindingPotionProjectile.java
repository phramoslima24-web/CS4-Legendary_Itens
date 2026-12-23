package br.cs4legendary.ability;

import br.cs4legendary.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Projétil da Poção Lendária e da bola do Dragão. Reaproveita o tipo de entidade da bola de neve: os
 * clientes desenham o ícone da poção sem precisar de um renderizador próprio, e a
 * lógica de impacto roda somente no servidor, nesta classe.
 */
public class BlindingPotionProjectile extends ThrowableItemProjectile {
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
		boolean dragon = ModItems.is(getItem(), ModItems.DRAGAO);
		level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y + 0.3, impact.z, 35, 1.0, 0.3, 1.0, 0.03);
		level.playSound(null, impact.x, impact.y, impact.z,
				dragon ? SoundEvents.ENDER_DRAGON_GROWL : SoundEvents.SPLASH_POTION_BREAK,
				SoundSource.PLAYERS, 1.0F, 1.2F);

		if (getOwner() instanceof ServerPlayer owner) {
			BlindingCloud.spawn(level, impact, owner, dragon);
		}

		discard();
	}
}
