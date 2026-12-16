package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

/** Comando para entregar os itens CS4 já montados, com aparência vanilla e poder aplicado. */
public final class LegendaryGiveCommand {
    private static final List<String> ITEM_IDS = List.of(
            "escudo", "picareta", "bota", "capacete_1", "capacete_2", "lampiao",
            "espada", "dragao", "pocao", "pena", "batata", "tridente");

    private static final SuggestionProvider<net.minecraft.commands.CommandSourceStack> SUGGEST_ITEMS =
            (context, builder) -> SharedSuggestionProvider.suggest(ITEM_IDS, builder);

    private LegendaryGiveCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("cs4give")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("item", StringArgumentType.word())
                                .suggests(SUGGEST_ITEMS)
                                // /cs4give <item> entrega ao próprio jogador.
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(context, "item");
                                    ItemStack stack = create(id);
                                    if (stack == null) {
                                        context.getSource().sendFailure(Component.literal("Item CS4 desconhecido. Use /cs4give e escolha um item da lista."));
                                        return 0;
                                    }
                                    Component itemName = stack.getHoverName();
                                    give(player, stack);
                                    context.getSource().sendSuccess(() -> Component.literal("Você recebeu: ").append(itemName), false);
                                    return 1;
                                })
                                // /cs4give <item> <targets> permite usar @a, @p, nomes etc.
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> {
                                            String id = StringArgumentType.getString(context, "item");
                                            ItemStack template = create(id);
                                            if (template == null) {
                                                context.getSource().sendFailure(Component.literal("Item CS4 desconhecido. Opções: " + String.join(", ", ITEM_IDS)));
                                                return 0;
                                            }
                                            var targets = EntityArgument.getPlayers(context, "targets");
                                            for (ServerPlayer player : targets) {
                                                give(player, template.copy());
                                            }
                                            int count = targets.size();
                                            context.getSource().sendSuccess(() -> Component.literal("Item CS4 entregue a " + count + " jogador(es)."), true);
                                            return count;
                                        })))));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static ItemStack create(String id) {
        Item item;
        LegendaryData.Type type;
        String name;
        boolean glint;
        boolean unbreakable;

        switch (id) {
            case "escudo" -> { item = Items.SHIELD; type = LegendaryData.Type.ESCUDO; name = "Escudo Lendário"; glint = true; unbreakable = true; }
            case "picareta" -> { item = Items.IRON_PICKAXE; type = LegendaryData.Type.PICARETA; name = "Picareta Lendária"; glint = true; unbreakable = true; }
            case "bota" -> { item = Items.DIAMOND_BOOTS; type = LegendaryData.Type.BOTA; name = "Bota Lendária"; glint = false; unbreakable = false; }
            case "capacete_1" -> { item = Items.TURTLE_HELMET; type = LegendaryData.Type.CAPACETE_1; name = "Capacete dos gemeos"; glint = false; unbreakable = false; }
            case "capacete_2" -> { item = Items.TURTLE_HELMET; type = LegendaryData.Type.CAPACETE_2; name = "Capacete dos gemeos"; glint = false; unbreakable = false; }
            case "lampiao" -> { item = Items.SOUL_LANTERN; type = LegendaryData.Type.LAMPIAO; name = "Lampião Lendário"; glint = true; unbreakable = true; }
            case "espada" -> { item = Items.GOLDEN_SWORD; type = LegendaryData.Type.ESPADA; name = "Espada do caçador"; glint = true; unbreakable = true; }
            case "dragao" -> { item = Items.DRAGON_HEAD; type = LegendaryData.Type.DRAGAO; name = "Dragão Lendário"; glint = true; unbreakable = true; }
            case "pocao" -> { item = Items.SPLASH_POTION; type = LegendaryData.Type.POCAO; name = null; glint = true; unbreakable = true; }
            case "pena" -> { item = Items.FEATHER; type = LegendaryData.Type.PENA; name = "Pena Lendária"; glint = true; unbreakable = true; }
            case "batata" -> { item = Items.POTATO; type = LegendaryData.Type.BATATA; name = "Batata do Bobo"; glint = true; unbreakable = true; }
            case "tridente" -> { item = Items.TRIDENT; type = LegendaryData.Type.TRIDENTE; name = "Tridente Lendário"; glint = true; unbreakable = true; }
            default -> { return null; }
        }

        ItemStack stack = new ItemStack(item);
        LegendaryData.apply(stack, type);
        if (name != null) {
            Style style = Style.EMPTY.withColor(ChatFormatting.YELLOW).withBold(true).withUnderlined(true).withItalic(false);
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(style));
        }
        if (glint) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        if (unbreakable) stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        if (type == LegendaryData.Type.POCAO) {
            stack.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY.withColor(14824567));
        }
        return stack;
    }
}
