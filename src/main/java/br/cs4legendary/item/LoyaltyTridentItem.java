package br.cs4legendary.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jspecify.annotations.Nullable;

/** Tridente que sempre tem Lealdade III (volta para a mão depois de arremessado). */
public class LoyaltyTridentItem extends TridentItem {
	public LoyaltyTridentItem(Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		EnchantedLegendaryItem.apply(stack, level, new EnchantedLegendaryItem.Entry(Enchantments.LOYALTY, 3));
	}
}
