package br.cs4legendary.command;

import br.cs4legendary.item.LegendaryData;
import br.cs4legendary.item.LegendaryStacks;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

/** Comando administrativo: /iten CS4:Escudo_Lendario */
public final class LegendaryCommand {
    private LegendaryCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            // requires() usa a verificação de permissão do próprio jogo (Commands.hasPermission).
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

        // Exige um espaço livre: assim nada cai no chão (o Dragão dispararia ao cair).
        if (player.getInventory().getFreeSlot() == -1) {
            source.sendFailure(Component.literal("Libere um espaço no inventário primeiro."));
            return 0;
        }

        player.getInventory().add(LegendaryStacks.create(type));
        source.sendSuccess(() -> Component.literal("Item " + type.command() + " recebido!"), false);
        return 1;
    }
}
