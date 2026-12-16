package br.cs4legendary.ability;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Regras comuns para escolher alvos no servidor. */
final class AbilityTargets {
	private AbilityTargets() {
	}

	/** Nunca o próprio jogador, nem mortos, espectadores ou quem as regras de PvP/equipe protegem. */
	static boolean canAffect(ServerPlayer owner, LivingEntity target) {
		if (target == owner || !target.isAlive() || target.isSpectator()) {
			return false;
		}

		return !(target instanceof Player other) || owner.canHarmPlayer(other);
	}

	/** Entidades vivas cuja caixa (alargada por radius) é atravessada pelo segmento. */
	static List<LivingEntity> alongLine(ServerLevel level, ServerPlayer owner, Vec3 from, Vec3 to, double radius) {
		AABB area = new AABB(from, to).inflate(radius + 1.0);

		return level.getEntitiesOfClass(LivingEntity.class, area, target -> {
			if (!canAffect(owner, target)) {
				return false;
			}

			AABB box = target.getBoundingBox().inflate(radius);
			return box.contains(from) || box.clip(from, to).isPresent();
		});
	}
}
