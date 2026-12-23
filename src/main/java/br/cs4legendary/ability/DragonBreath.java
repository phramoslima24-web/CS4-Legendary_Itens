package br.cs4legendary.ability;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** O Dragão Lendário lança uma bola que deixa uma nuvem de bafo no impacto. */
public final class DragonBreath {
	private static final int COOLDOWN_TICKS = 200;

	private DragonBreath() {
	}

	public static void tryFire(ServerPlayer player, ItemStack stack) {
		if (player.isSpectator() || player.getCooldowns().isOnCooldown(stack)) {
			return;
		}

		CooldownKeeper.start(player, stack, COOLDOWN_TICKS);

		ServerLevel level = player.level();
		BlindingPotionProjectile orb = new BlindingPotionProjectile(level, player, stack.copyWithCount(1));
		orb.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.35F, 0.0F);
		level.addFreshEntity(orb);

		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 1.0F, 1.1F);
	}
}
