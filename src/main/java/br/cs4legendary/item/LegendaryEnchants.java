package br.cs4legendary.item;

import net.minecraft.world.item.enchantment.Enchantments;

/** Encantamentos de cada lendário (a picareta continua definida em ModItems). */
public final class LegendaryEnchants {
	private LegendaryEnchants() {
	}

	/** Sem Aspecto Flamejante. Repulsão X já fazia parte da espada. */
	public static final EnchantedLegendaryItem.Entry[] ESPADA = {
			new EnchantedLegendaryItem.Entry(Enchantments.KNOCKBACK, 10),
			new EnchantedLegendaryItem.Entry(Enchantments.SHARPNESS, 5),
			new EnchantedLegendaryItem.Entry(Enchantments.SMITE, 5)
	};

	/** Capacetes gêmeos. */
	public static final EnchantedLegendaryItem.Entry[] CAPACETE = {
			new EnchantedLegendaryItem.Entry(Enchantments.PROTECTION, 4),
			new EnchantedLegendaryItem.Entry(Enchantments.RESPIRATION, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.AQUA_AFFINITY, 1),
			new EnchantedLegendaryItem.Entry(Enchantments.THORNS, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.UNBREAKING, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.MENDING, 1)
	};

	/** Bota lendária. */
	public static final EnchantedLegendaryItem.Entry[] BOTA = {
			new EnchantedLegendaryItem.Entry(Enchantments.PROTECTION, 4),
			new EnchantedLegendaryItem.Entry(Enchantments.FEATHER_FALLING, 4),
			new EnchantedLegendaryItem.Entry(Enchantments.DEPTH_STRIDER, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.SOUL_SPEED, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.THORNS, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.UNBREAKING, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.MENDING, 1)
	};

	/** Sem Correnteza, que impediria o arremesso com Lealdade. */
	public static final EnchantedLegendaryItem.Entry[] TRIDENTE = {
			new EnchantedLegendaryItem.Entry(Enchantments.LOYALTY, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.IMPALING, 5),
			new EnchantedLegendaryItem.Entry(Enchantments.CHANNELING, 1),
			new EnchantedLegendaryItem.Entry(Enchantments.UNBREAKING, 3),
			new EnchantedLegendaryItem.Entry(Enchantments.MENDING, 1)
	};
}
