package br.cs4legendary.mixin;

import br.cs4legendary.ability.BlindingPotionProjectile;
import br.cs4legendary.ability.CooldownKeeper;
import br.cs4legendary.ability.DragonBreath;
import br.cs4legendary.ability.SonicBlast;
import br.cs4legendary.item.LegendaryData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Faz os poderes de clique direito funcionarem mesmo quando o poder está aplicado a um item vanilla comum. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    /** Impede colocar o lampião ou o dragão no chão, e plantar a batata. */
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void cs4legendary$noPlacing(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        LegendaryData.Type type = LegendaryData.get((ItemStack) (Object) this);
        if (type == LegendaryData.Type.LAMPIAO || type == LegendaryData.Type.DRAGAO
                || type == LegendaryData.Type.BATATA) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void cs4legendary$usePower(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        LegendaryData.Type type = LegendaryData.get(stack);
        if (type == null) return;
        if (!(player instanceof ServerPlayer serverPlayer)) {
            // No cliente: impede o uso normal (ex.: a poção sumir da mão); o servidor faz o resto.
            if (type == LegendaryData.Type.ESCUDO || type == LegendaryData.Type.DRAGAO
                    || type == LegendaryData.Type.POCAO) {
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
            return;
        }

        switch (type) {
            case ESCUDO -> {
                if (player.getCooldowns().isOnCooldown(stack)) { cir.setReturnValue(InteractionResult.FAIL); return; }
                SonicBlast.fire(serverPlayer);
                CooldownKeeper.start(serverPlayer, stack, 100);
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
            case DRAGAO -> {
                DragonBreath.tryFire(serverPlayer, stack);
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
            case POCAO -> {
                if (player.getCooldowns().isOnCooldown(stack)) { cir.setReturnValue(InteractionResult.FAIL); return; }
                if (level instanceof ServerLevel serverLevel) {
                    BlindingPotionProjectile projectile = new BlindingPotionProjectile(serverLevel, serverPlayer, stack.copyWithCount(1));
                    projectile.shootFromRotation(serverPlayer, serverPlayer.getXRot(), serverPlayer.getYRot(), 0.0F, 0.7F, 1.0F);
                    serverLevel.addFreshEntity(projectile);
                    CooldownKeeper.start(serverPlayer, stack, 60);
                }
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
            default -> { }
        }
    }
}
