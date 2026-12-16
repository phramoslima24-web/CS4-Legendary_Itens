package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

/** Comando administrativo: /iten CS4:Escudo_Lendario */
public final class LegendaryCommand {
    private LegendaryCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("iten")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                // greedyString: word() não aceita o caractere ':' de "CS4:Nome".
                .then(Commands.argument("tipo", StringArgumentType.greedyString())
                    .suggests((context, builder) -> {
                        for (LegendaryData.Type type : LegendaryData.Type.values()) {
                            String option = "CS4:" + type.command();
                            if (option.toLowerCase(java.util.Locale.ROOT).startsWith(builder.getRemainingLowerCase())) {
                                builder.suggest(option);
                            }
                        }
                        return builder.buildFuture();
                    })
                    .executes(context -> {
                        var source = context.getSource();
                        if (!(source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) {
                            source.sendFailure(Component.literal("Este comando só pode ser usado por um jogador."));
                            return 0;
                        }
                        ItemStack stack = player.getMainHandItem();
                        if (stack.isEmpty()) {
                            source.sendFailure(Component.literal("Segure um item na mão principal primeiro."));
                            return 0;
                        }
                        String input = StringArgumentType.getString(context, "tipo").trim();
                        if (!input.startsWith("CS4:")) {
                            source.sendFailure(Component.literal("Use o formato /iten CS4:Nome_Do_Item."));
                            return 0;
                        }
                        LegendaryData.Type type = LegendaryData.Type.fromCommand(input.substring(4));
                        if (type == null) {
                            source.sendFailure(Component.literal("Tipo lendário desconhecido: " + input));
                            return 0;
                        }
                        LegendaryData.apply(stack, type);
                        source.sendSuccess(() -> Component.literal("Poder " + type.command() + " aplicado ao item segurado!"), false);
                        return 1;
                    }))));
    }
}
