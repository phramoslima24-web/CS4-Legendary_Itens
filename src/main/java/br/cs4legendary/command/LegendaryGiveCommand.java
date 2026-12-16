package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Comandos para entregar apenas itens decorativos CS4. */
public final class LegendaryGiveCommand {
    private LegendaryGiveCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("cs4give")
                .then(Commands.literal("lampiao").executes(context -> give(context.getSource().getPlayerOrException(), Items.SOUL_LANTERN, LegendaryData.Type.LAMPIAO, "Lampião Lendário", true)))
                .then(Commands.literal("pena").executes(context -> give(context.getSource().getPlayerOrException(), Items.FEATHER, LegendaryData.Type.PENA, "Pena Lendária", true)))
                .then(Commands.literal("batata").executes(context -> give(context.getSource().getPlayerOrException(), Items.POTATO, LegendaryData.Type.BATATA, "Batata do Bobo", true)))
            )
        );
    }

    private static int give(ServerPlayer player, net.minecraft.world.item.Item item,
                            LegendaryData.Type type, String name, boolean glint) {
        ItemStack stack = new ItemStack(item);
        LegendaryData.apply(stack, type);
        Style style = Style.EMPTY.withColor(ChatFormatting.YELLOW).withBold(true)
            .withUnderlined(true).withItalic(false);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(style));
        if (glint) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);

        if (!player.getInventory().add(stack)) {
            player.sendSystemMessage(Component.literal("Inventário cheio. Libere um espaço e tente novamente."));
            return 0;
        }
        player.sendSystemMessage(Component.literal("Você recebeu: ").append(stack.getHoverName()));
        return 1;
    }
}
