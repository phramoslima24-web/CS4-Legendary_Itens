package br.cs4legendary.mixin;

import br.cs4legendary.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Item lendário caído só é destruído por cacto ou pelo void. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void cs4legendary$protect(ServerLevel level, DamageSource source, float damage,
			CallbackInfoReturnable<Boolean> cir) {
		ItemEntity self = (ItemEntity) (Object) this;

		if (ModItems.isLegendary(self.getItem())
				&& !source.is(DamageTypes.CACTUS)
				&& !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
			cir.setReturnValue(false);
		}
	}
}
