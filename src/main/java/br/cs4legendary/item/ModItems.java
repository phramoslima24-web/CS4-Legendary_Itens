package br.cs4legendary.item;

import br.cs4legendary.CS4LegendaryItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/** Registro de todos os itens lendários e da aba criativa. */
public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();

	public static final Item ESCUDO = add("escudo_lendario", SonicShieldItem::new, base("escudo_lendario", 3));

	public static final Item LAMPIAO = add("lampiao_lendario", Item::new, base("lampiao_lendario", 4));

	public static final Item CAPACETE_GEMEO_1 = add("capacete_gemeo_1",
			properties -> new EnchantedLegendaryItem(properties, LegendaryEnchants.CAPACETE), helmet("capacete_gemeo_1"));

	public static final Item CAPACETE_GEMEO_2 = add("capacete_gemeo_2",
			properties -> new EnchantedLegendaryItem(properties, LegendaryEnchants.CAPACETE), helmet("capacete_gemeo_2"));

	public static final Item DRAGAO = add("dragao_lendario", DragonItem::new, base("dragao_lendario", 3));

	public static final Item ESPADA = add("espada_do_cacador",
			properties -> new EnchantedLegendaryItem(properties, LegendaryEnchants.ESPADA),
			base("espada_do_cacador", 2).sword(ToolMaterial.NETHERITE, 3.0F, -2.4F));

	public static final Item TRIDENTE = add("tridente_lendario", LoyaltyTridentItem::new,
			base("tridente_lendario", 2)
					.attributes(TridentItem.createAttributes())
					.component(DataComponents.TOOL, TridentItem.createToolProperties()));

	public static final Item POCAO = add("pocao_lendaria", BlindingPotionItem::new, base("pocao_lendaria", 2));

	public static final Item BATATA = add("batata_do_bobo", Item::new, base("batata_do_bobo", 1));

	public static final Item PENA = add("pena_lendaria", Item::new, base("pena_lendaria", 1));

	public static final Item PICARETA = add("picareta_lendaria",
			properties -> new EnchantedLegendaryItem(properties,
					new EnchantedLegendaryItem.Entry(Enchantments.EFFICIENCY, 20),
					new EnchantedLegendaryItem.Entry(Enchantments.FORTUNE, 10)),
			base("picareta_lendaria", 2).pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F));

	public static final Item BOTA = add("bota_lendaria",
			properties -> new EnchantedLegendaryItem(properties, LegendaryEnchants.BOTA), boots("bota_lendaria"));

	private ModItems() {
	}

	/** Todos os itens lendários registrados. */
	public static List<Item> all() {
		return List.copyOf(ALL);
	}

	/**
	 * Propriedades comuns. UNBREAKABLE impede qualquer perda de durabilidade;
	 * fireResistant impede que o item caído queime.
	 */
	private static Item.Properties base(String name, int loreLines) {
		List<Component> lore = new ArrayList<>();

		for (int i = 1; i <= loreLines; i++) {
			lore.add(Component.translatable("lore.cs4legendary." + name + "." + i).withStyle(ChatFormatting.GRAY));
		}

		lore.add(Component.translatable("lore.cs4legendary.lendario").withStyle(ChatFormatting.DARK_GRAY));

		return new Item.Properties()
				.stacksTo(1)
				.rarity(Rarity.EPIC)
				.fireResistant()
				.component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
				.component(DataComponents.LORE, new ItemLore(lore));
	}

	private static Item.Properties helmet(String name) {
		// +10 de vida máxima = +5 corações. O próprio jogo aplica e remove o modificador
		// conforme o equipamento, portanto não há como o bônus duplicar.
		ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
				.add(Attributes.MAX_HEALTH, modifier(name + "_vida", 10.0), EquipmentSlotGroup.HEAD)
				.add(Attributes.ARMOR, modifier(name + "_armadura", 3.0), EquipmentSlotGroup.HEAD)
				.add(Attributes.ARMOR_TOUGHNESS, modifier(name + "_resistencia", 3.0), EquipmentSlotGroup.HEAD)
				.build();

		return base(name, 3).attributes(modifiers).component(DataComponents.EQUIPPABLE, equippable(EquipmentSlot.HEAD, EquipmentAssets.TURTLE_SCUTE));
	}

	private static Item.Properties boots(String name) {
		ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
				.add(Attributes.ARMOR, modifier(name + "_armadura", 3.0), EquipmentSlotGroup.FEET)
				.add(Attributes.ARMOR_TOUGHNESS, modifier(name + "_resistencia", 3.0), EquipmentSlotGroup.FEET)
				.build();

		return base(name, 1).attributes(modifiers).component(DataComponents.EQUIPPABLE, equippable(EquipmentSlot.FEET, EquipmentAssets.DIAMOND));
	}

	private static AttributeModifier modifier(String name, double value) {
		return new AttributeModifier(CS4LegendaryItems.id(name), value, AttributeModifier.Operation.ADD_VALUE);
	}

	/** Visual vestido: usa as texturas de armadura do próprio jogo. */
	private static Equippable equippable(EquipmentSlot slot, ResourceKey<EquipmentAsset> key) {
		return Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE).setAsset(key).build();
	}

	private static Item add(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CS4LegendaryItems.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		ALL.add(item);
		return item;
	}

	/** Chave em custom_data que guarda o poder dado pelo comando /cs4. */
	public static final String POWER_KEY = "cs4_poder";

	/** Id do poder dado pelo comando, ou vazio. */
	public static String powerOf(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(POWER_KEY, "");
	}

	/** O item é este lendário, ou recebeu o poder dele pelo comando. */
	public static boolean is(ItemStack stack, Item legendary) {
		return stack.getItem() == legendary
				|| (!stack.isEmpty() && powerOf(stack).equals(BuiltInRegistries.ITEM.getKey(legendary).getPath()));
	}

	public static boolean isLegendary(ItemStack stack) {
		return ALL.contains(stack.getItem()) || !powerOf(stack).isEmpty();
	}

	public static void register() {
		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.cs4legendary"))
				.icon(() -> new ItemStack(DRAGAO))
				.displayItems((parameters, output) -> ALL.forEach(output::accept))
				.build();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
				ResourceKey.create(Registries.CREATIVE_MODE_TAB, CS4LegendaryItems.id("lendarios")), tab);
	}
}
