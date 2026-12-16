package br.cs4legendary.effect;

import br.cs4legendary.item.LegendaryData;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Efeitos de combate dos itens marcados com tridente e espada lendários. */
public final class TridentFatigue {
    private TridentFatigue() {}

    private static boolean isWeaponHit(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || source.is(DamageTypes.TRIDENT);
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            ItemStack weapon = source.getWeaponItem();
            if (blocked || !isWeaponHit(source) || weapon == null) return;
            if (LegendaryData.is(weapon, LegendaryData.Type.TRIDENTE)) {
                entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 200, 2));
            }
            if (LegendaryData.is(weapon, LegendaryData.Type.ESPADA) && source.getEntity() instanceof Player attacker) {
                var direction = entity.position().subtract(attacker.position()).normalize();
                entity.push(direction.x * 1.5, 0.35, direction.z * 1.5);
                if (entity instanceof ServerPlayer target) target.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(target));
            }
        });
    }
}
