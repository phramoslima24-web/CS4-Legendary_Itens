package br.cs4legendary.item;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jspecify.annotations.Nullable;

/**
 * Item que mantém encantamentos acima do limite normal. São aplicados pelo servidor
 * assim que o item entra num inventário, então também funcionam com /give.
 */
public class EnchantedLegendaryItem extends Item {
	public record Entry(ResourceKey<Enchantment> key, int level) {
	}

	private final Entry[] entries;

	public EnchantedLegendaryItem(Properties properties, Entry... entries) {
		super(properties);
		this.entries = entries;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		apply(stack, level, entries);
	}

	public static void apply(ItemStack stack, ServerLevel level, Entry... entries) {
		for (Entry entry : entries) {
			Holder<Enchantment> holder = level.registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT)
					.getOrThrow(entry.key());

			if (stack.getEnchantments().getLevel(holder) < entry.level()) {
				EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.set(holder, entry.level()));
			}
		}
	}
}
