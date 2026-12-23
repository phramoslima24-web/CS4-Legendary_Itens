package br.cs4legendary.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Rajada sônica do Escudo Lendário. Como a do Warden, atravessa paredes. */
public final class SonicBlast {
	private static final double RANGE = 12.0;
	/** 20 = 10 corações. Usa dano mágico: o sônico muda com a dificuldade (6 no Fácil). */
	private static final float DAMAGE = 20.0F;

	private SonicBlast() {
	}

	public static void fire(ServerPlayer player) {
		ServerLevel level = player.level();
		Vec3 direction = player.getLookAngle();
		Vec3 start = player.getEyePosition();
		Vec3 end = start.add(direction.scale(RANGE));

		for (int i = 1; i <= (int) RANGE; i++) {
			Vec3 point = start.add(direction.scale(i));
			level.sendParticles(ParticleTypes.SONIC_BOOM, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
		}

		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 1.0F);

		for (LivingEntity target : AbilityTargets.alongLine(level, player, start, end, 1.15)) {
			if (target.hurtServer(level, level.damageSources().indirectMagic(player, player), DAMAGE)) {
				target.setDeltaMovement(direction.x * 1.25, 0.35, direction.z * 1.25);
				target.hurtMarked = true;

				// Jogadores controlam o próprio movimento: é preciso avisar o cliente.
				if (target instanceof ServerPlayer other) {
					other.connection.send(new ClientboundSetEntityMotionPacket(other));
				}
			}
		}
	}
}
