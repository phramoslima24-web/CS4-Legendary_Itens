package br.cs4legendary.item;

import br.cs4legendary.ability.BlindingPotionProjectile;
import br.cs4legendary.ability.CooldownKeeper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Poção arremessável que não é consumida. */
public class BlindingPotionItem extends Item {
	private static final int COOLDOWN_TICKS = 60;

	public BlindingPotionItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}

		if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
			// O projétil recebe uma CÓPIA do item; o original continua no inventário.
			BlindingPotionProjectile projectile = new BlindingPotionProjectile(serverLevel, serverPlayer, stack.copyWithCount(1));
			projectile.shootFromRotation(serverPlayer, serverPlayer.getXRot(), serverPlayer.getYRot(), -20.0F, 0.7F, 1.0F);
			serverLevel.addFreshEntity(projectile);

			serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1.0F, 0.8F);
			CooldownKeeper.start(serverPlayer, stack, COOLDOWN_TICKS);
		}

		return InteractionResult.SUCCESS;
	}
}
