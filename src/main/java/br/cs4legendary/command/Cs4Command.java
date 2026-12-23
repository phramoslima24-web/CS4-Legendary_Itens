package br.cs4legendary.command;

import br.cs4legendary.item.EnchantedLegendaryItem;
import br.cs4legendary.item.LegendaryEnchants;
import br.cs4legendary.item.ModItems;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

/** /cs4 atributs:Nome dá o poder de um lendário ao item da mão principal. */
public final class Cs4Command {
	private Cs4Command() {
	}

	private static Map<String, Item> powers() {
		Map<String, Item> map = new LinkedHashMap<>();
		map.put("Escudo_Lendario", ModItems.ESCUDO);
		map.put("Lampiao_Lendario", ModItems.LAMPIAO);
		map.put("Capacete_Gemeo_1", ModItems.CAPACETE_GEMEO_1);
		map.put("Capacete_Gemeo_2", ModItems.CAPACETE_GEMEO_2);
		map.put("Dragao_Lendario", ModItems.DRAGAO);
		map.put("Espada_Do_Cacador", ModItems.ESPADA);
		map.put("Tridente_Lendario", ModItems.TRIDENTE);
		map.put("Pocao_Lendaria", ModItems.POCAO);
		map.put("Batata_Do_Bobo", ModItems.BATATA);
		map.put("Pena_Lendaria", ModItems.PENA);
		map.put("Picareta_Lendaria", ModItems.PICARETA);
		map.put("Bota_Lendaria", ModItems.BOTA);
		return map;
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("cs4")
					.requires(Commands.hasPermission(
						new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(2)))));

			powers().forEach((name, legendary) -> root.then(Commands.literal("atributs:" + name)
					.executes(context -> give(context.getSource(), name, legendary))));

			Map<String, Item> ids = new LinkedHashMap<>();
			String[] shortNames = {"escudo", "lampiao", "gemeo1", "gemeo2", "dragao", "espada",
					"tridente", "pocao", "batata", "pena", "picareta", "bota"};
			int index = 0;

			for (Item item : powers().values()) {
				ids.put(shortNames[index++], item);
			}

			LiteralArgumentBuilder<CommandSourceStack> give = Commands.literal("give");
			ids.forEach((id, item) -> give.then(giveNode(id, List.of(item))));
			give.then(giveNode("all", List.copyOf(ids.values())));
			root.then(give);

			dispatcher.register(root);
		});
	}

	private static LiteralArgumentBuilder<CommandSourceStack> giveNode(String id, List<Item> items) {
		return Commands.literal(id)
				.executes(context -> deliver(context.getSource(), context.getSource().getPlayerOrException(), items))
				.then(Commands.argument("jogador", EntityArgument.player())
						.executes(context -> deliver(context.getSource(),
								EntityArgument.getPlayer(context, "jogador"), items)));
	}

	private static int deliver(CommandSourceStack source, ServerPlayer target, List<Item> items) {
		int delivered = 0;

		for (Item item : items) {
			if (target.getInventory().add(new ItemStack(item))) {
				delivered++;
			}
		}

		int total = delivered;
		source.sendSuccess(() -> Component.literal(total + " de " + items.size() + " itens entregues."), false);
		return delivered;
	}

	private static int give(CommandSourceStack source, String name, Item legendary) throws CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		ItemStack stack = player.getMainHandItem();

		if (stack.isEmpty()) {
			source.sendFailure(Component.literal("Segure um item na mão principal."));
			return 0;
		}

		if (ModItems.isLegendary(stack)) {
			source.sendFailure(Component.literal("Esse item já tem um poder lendário. Use outro item."));
			return 0;
		}

		if (stack.getCount() != 1) {
			source.sendFailure(Component.literal("Segure só 1 item (não uma pilha)."));
			return 0;
		}

		// Nome e aparência do item ficam como estão; só os poderes são adicionados.
		CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		tag.putString(ModItems.POWER_KEY, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(legendary).getPath());
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.MAX_STACK_SIZE, 1);

		if (stack.isDamageableItem()) {
			stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
		}

		ItemStack model = new ItemStack(legendary);
		stack.set(DataComponents.LORE, model.get(DataComponents.LORE));

		if (legendary == ModItems.ESPADA) {
			copyAttributes(model, stack);
			EnchantedLegendaryItem.apply(stack, player.level(), LegendaryEnchants.ESPADA);
		} else if (legendary == ModItems.TRIDENTE) {
			copyAttributes(model, stack);
			EnchantedLegendaryItem.apply(stack, player.level(), LegendaryEnchants.TRIDENTE);
		} else if (legendary == ModItems.PICARETA) {
			copyAttributes(model, stack);
			stack.set(DataComponents.TOOL, model.get(DataComponents.TOOL));
			EnchantedLegendaryItem.apply(stack, player.level(),
					new EnchantedLegendaryItem.Entry(Enchantments.EFFICIENCY, 20),
					new EnchantedLegendaryItem.Entry(Enchantments.FORTUNE, 10));
		} else if (legendary == ModItems.CAPACETE_GEMEO_1 || legendary == ModItems.CAPACETE_GEMEO_2) {
			wearable(model, stack, EquipmentSlot.HEAD);
			EnchantedLegendaryItem.apply(stack, player.level(), LegendaryEnchants.CAPACETE);
		} else if (legendary == ModItems.BOTA) {
			wearable(model, stack, EquipmentSlot.FEET);
			EnchantedLegendaryItem.apply(stack, player.level(), LegendaryEnchants.BOTA);
		}

		source.sendSuccess(() -> Component.literal("Poder de " + name + " adicionado ao item."), false);
		return 1;
	}

	private static void copyAttributes(ItemStack from, ItemStack to) {
		to.set(DataComponents.ATTRIBUTE_MODIFIERS, from.get(DataComponents.ATTRIBUTE_MODIFIERS));
	}

	/** Deixa qualquer item vestível no espaço certo e soma os bônus do lendário. */
	private static void wearable(ItemStack model, ItemStack stack, EquipmentSlot slot) {
		Equippable current = stack.get(DataComponents.EQUIPPABLE);
		boolean alreadyArmor = current != null && current.slot() == slot;

		if (!alreadyArmor) {
			stack.set(DataComponents.EQUIPPABLE, Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE).build());
		}

		ItemAttributeModifiers result = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

		for (ItemAttributeModifiers.Entry entry : model.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,
				ItemAttributeModifiers.EMPTY).modifiers()) {
			// Numa armadura de verdade, só a vida extra: a proteção dela já existe.
			if (!alreadyArmor || entry.attribute().equals(Attributes.MAX_HEALTH)) {
				result = result.withModifierAdded(entry.attribute(), entry.modifier(), entry.slot());
			}
		}

		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, result);
	}
}
