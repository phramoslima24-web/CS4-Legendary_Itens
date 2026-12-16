package br.cs4legendary.ability;

import br.cs4legendary.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/** Clique direito de itens que ganharam o poder do escudo, dragão ou poção pelo comando. */
public final class PowerUse {
	private PowerUse() {
	}

	public static void register() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (player.isSpectator() || ModItems.powerOf(stack).isEmpty()) {
				return InteractionResult.PASS;
			}

			if (ModItems.is(stack, ModItems.ESCUDO)) {
				return ModItems.ESCUDO.use(level, player, hand);
			}

			if (ModItems.is(stack, ModItems.DRAGAO)) {
				return ModItems.DRAGAO.use(level, player, hand);
			}

			if (ModItems.is(stack, ModItems.POCAO)) {
				return ModItems.POCAO.use(level, player, hand);
			}

			return InteractionResult.PASS;
		});
	}
}
