package br.cs4legendary.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/** Bafo do Dragão Lendário: 10 blocos, dano mágico fixo, bloqueado por paredes. */
public final class DragonBreath {
	private static final double RANGE = 10.0;
	/** 20 de vida / 5 = 4 acertos em um jogador sem proteção. */
	private static final float DAMAGE = 5.0F;
	private static final int COOLDOWN_TICKS = 200;

	private DragonBreath() {
	}

	public static void tryFire(ServerPlayer player, ItemStack stack) {
		if (player.isSpectator() || player.getCooldowns().isOnCooldown(stack)) {
			return;
		}

		CooldownKeeper.start(player, stack, COOLDOWN_TICKS);

		ServerLevel level = player.level();
		Vec3 start = player.getEyePosition();
		Vec3 direction = player.getLookAngle();
		Vec3 end = level.clip(new ClipContext(start, start.add(direction.scale(RANGE)),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
		double length = start.distanceTo(end);

		for (double d = 1.0; d <= length; d += 0.5) {
			Vec3 point = start.add(direction.scale(d));
			double spread = 0.08 + d * 0.04;
			level.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F),
					point.x, point.y - 0.2, point.z, 6, spread, spread, spread, 0.01);
		}

		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 1.5F, 1.0F);

		for (LivingEntity target : AbilityTargets.alongLine(level, player, start, end, 0.5)) {
			// Regra de altura: portador um bloco (ou mais) acima do alvo não acerta.
			if (player.getY() - target.getY() >= 1.0) {
				continue;
			}

			target.hurtServer(level, level.damageSources().indirectMagic(player, player), DAMAGE);
		}
	}
}
