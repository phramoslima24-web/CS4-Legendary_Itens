package br.cs4legendary.item;

import br.cs4legendary.ability.CooldownKeeper;
import br.cs4legendary.ability.SonicBlast;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Escudo ofensivo: não bloqueia nada, apenas dispara a rajada sônica. */
public class SonicShieldItem extends Item {
	private static final int COOLDOWN_TICKS = 100;

	public SonicShieldItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}

		// Só o servidor causa dano e inicia a recarga.
		if (player instanceof ServerPlayer serverPlayer) {
			SonicBlast.fire(serverPlayer);
			CooldownKeeper.start(serverPlayer, stack, COOLDOWN_TICKS);
		}

		return InteractionResult.SUCCESS;
	}
}
