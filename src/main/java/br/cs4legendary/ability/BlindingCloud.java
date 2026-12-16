package br.cs4legendary.ability;

import java.util.ArrayList;
import java.util.List;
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

/** Nuvem que fica no chão onde a Poção Lendária quebrou. Nunca afeta quem lançou. */
public final class BlindingCloud {
	private static final int DURATION_TICKS = 120;
	private static final double RADIUS = 3.0;
	private static final int COLOR = 0xFF385DC6;

	private static final class Cloud {
		private final ServerLevel level;
		private final Vec3 center;
		private final UUID owner;
		private int age;

		private Cloud(ServerLevel level, Vec3 center, UUID owner) {
			this.level = level;
			this.center = center;
			this.owner = owner;
		}
	}

	private static final List<Cloud> CLOUDS = new ArrayList<>();

	private BlindingCloud() {
	}

	static void spawn(ServerLevel level, Vec3 center, ServerPlayer owner) {
		CLOUDS.add(new Cloud(level, center, owner.getUUID()));
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			CLOUDS.removeIf(cloud -> {
				if (cloud.age++ % 5 == 0) {
					pulse(cloud, server.getPlayerList().getPlayer(cloud.owner));
				}

				return cloud.age >= DURATION_TICKS;
			});
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> CLOUDS.clear());
	}

	private static void pulse(Cloud cloud, ServerPlayer owner) {
		Vec3 c = cloud.center;
		cloud.level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, COLOR),
				c.x, c.y + 0.2, c.z, 40, RADIUS * 0.5, 0.1, RADIUS * 0.5, 0.0);

		if (owner == null) {
			return;
		}

		AABB area = new AABB(c, c).inflate(RADIUS, 1.5, RADIUS);

		for (LivingEntity target : cloud.level.getEntitiesOfClass(LivingEntity.class, area,
				target -> AbilityTargets.canAffect(owner, target))) {
			double dx = target.getX() - c.x;
			double dz = target.getZ() - c.z;

			if (dx * dx + dz * dz <= RADIUS * RADIUS) {
				target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), owner);
			}
		}
	}
}
