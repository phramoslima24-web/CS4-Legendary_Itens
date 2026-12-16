package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

/** Comando administrativo: /iten CS4:Escudo_Lendario */
public final class LegendaryCommand {
    private LegendaryCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            // Desde o 26.4, requires() precisa de uma verificação do próprio jogo.
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("iten")
                    .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));

            // Um literal por item: aceita ':' e já aparece no autocompletar, sem argumentos nem sugestões próprias.
            for (LegendaryData.Type type : LegendaryData.Type.values()) {
                root.then(Commands.literal("CS4:" + type.command())
                        .executes(context -> apply(context.getSource(), type)));
            }

            dispatcher.register(root);
        });
    }

    private static int apply(CommandSourceStack source, LegendaryData.Type type) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Este comando só pode ser usado por um jogador."));
            return 0;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            source.sendFailure(Component.literal("Segure um item na mão principal primeiro."));
            return 0;
        }

        LegendaryData.apply(stack, type);
        source.sendSuccess(() -> Component.literal("Poder " + type.command() + " aplicado ao item segurado!"), false);
        return 1;
    }
}
