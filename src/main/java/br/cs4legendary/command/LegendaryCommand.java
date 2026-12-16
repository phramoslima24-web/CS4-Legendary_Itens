
package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.minecraft.server.level.ServerPlayer;

/** Comando administrativo: /iten CS4:Escudo_Lendario */
public final class LegendaryCommand {
    private LegendaryCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("iten")
                .then(Commands.argument("tipo", StringArgumentType.word())
                    .requires(source -> source.permissions().hasPermission(2))
                    .executes(context -> {
                        var source = context.getSource();

                        if (!(source.getEntity() instanceof ServerPlayer player)) {
                            source.sendFailure(Component.literal(
                                "Este comando só pode ser usado por um jogador."
                            ));
                            return 0;
                        }

                        ItemStack stack = player.getMainHandItem();

                        if (stack.isEmpty()) {
                            source.sendFailure(Component.literal(
                                "Segure um item na mão principal primeiro."
                            ));
                            return 0;
                        }

                        String input = StringArgumentType.getString(context, "tipo");

                        if (!input.startsWith("CS4:")) {
                            source.sendFailure(Component.literal(
                                "Use o formato /iten CS4:Nome_Do_Item."
                            ));
                            return 0;
                        }

                        LegendaryData.Type type =
                            LegendaryData.Type.fromCommand(input.substring(4));

                        if (type == null) {
                            source.sendFailure(Component.literal(
                                "Tipo lendário desconhecido: " + input
                            ));
                            return 0;
                        }

                        LegendaryData.apply(stack, type);

                        source.sendSuccess(
                            () -> Component.literal(
                                "Poder " + type.command() +
                                " aplicado ao item segurado!"
                            ),
                            false
                        );

                        return 1;
                    })
                )
            )
        );
    }
}
