package br.cs4legendary.ability;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Nuvem deixada pela Poção Lendária (cegueira, raio 3) ou pelo Dragão (dano, raio 4).
 * Dura 5 s, encolhe com o tempo e a cada acerto. Nunca afeta quem lançou.
 */
public final class BlindingCloud {
	private static final int DURATION_TICKS = 100;
	private static final int BLIND_COLOR = 0xFF000000;
	private static final int DRAGON_COLOR = 0xFFA020F0;

	private static final class Cloud {
		private final ServerLevel level;
		private final Vec3 center;
		private final UUID owner;
		private final boolean dragon;
		private final Map<UUID, Integer> lastHit = new HashMap<>();
		private double radius;
		private int age;

		private Cloud(ServerLevel level, Vec3 center, UUID owner, boolean dragon) {
			this.level = level;
			this.center = center;
			this.owner = owner;
			this.dragon = dragon;
			this.radius = dragon ? 4.0 : 3.0;
		}
	}

	private static final List<Cloud> CLOUDS = new ArrayList<>();

	private BlindingCloud() {
	}

	static void spawn(ServerLevel level, Vec3 center, ServerPlayer owner, boolean dragon) {
		CLOUDS.add(new Cloud(level, center, owner.getUUID(), dragon));
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> CLOUDS.removeIf(cloud -> {
			if (cloud.age % 5 == 0) {
				pulse(cloud, server.getPlayerList().getPlayer(cloud.owner));
			}

			cloud.age++;
			cloud.radius -= 0.005;
			return cloud.age >= DURATION_TICKS || cloud.radius < 0.5;
		}));

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> CLOUDS.clear());
	}

	private static void pulse(Cloud cloud, ServerPlayer owner) {
		Vec3 c = cloud.center;
		double r = cloud.radius;
		cloud.level.sendParticles(
				ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, cloud.dragon ? DRAGON_COLOR : BLIND_COLOR),
				c.x, c.y + 0.2, c.z, 40, r * 0.5, 0.1, r * 0.5, 0.0);

		if (owner == null) {
			return;
		}

		AABB area = new AABB(c, c).inflate(r, 1.5, r);

		for (LivingEntity target : cloud.level.getEntitiesOfClass(LivingEntity.class, area,
				target -> AbilityTargets.canAffect(owner, target))) {
			double dx = target.getX() - c.x;
			double dz = target.getZ() - c.z;
			Integer last = cloud.lastHit.get(target.getUUID());

			// Cada alvo é atingido no máximo a cada 10 ticks.
			if (dx * dx + dz * dz > r * r || (last != null && cloud.age - last < 10)) {
				continue;
			}

			cloud.lastHit.put(target.getUUID(), cloud.age);

			if (cloud.dragon) {
				target.hurtServer(cloud.level, cloud.level.damageSources().indirectMagic(owner, owner), 3.0F);
			} else {
				target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0), owner);
			}

			cloud.radius -= 0.25;
		}
	}
}
