package br.cs4legendary.client.mixin;

import br.cs4legendary.client.LanternState;
import br.cs4legendary.item.ModItems;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Com o Lampião em qualquer mão, o jogador é desenhado sem armadura, élitros,
 * cabeça e itens nas mãos. Só o desenho muda: o inventário continua igual.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	// Descritor completo: a classe é genérica e possui métodos-ponte com o mesmo nome.
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
			+ "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void cs4legendary$hideArmor(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
		boolean lantern = ModItems.is(avatar.getMainHandItem(), ModItems.LAMPIAO)
				|| ModItems.is(avatar.getOffhandItem(), ModItems.LAMPIAO);

		// O estado é reaproveitado entre quadros: a marca é sempre atualizada.
		((LanternState) state).cs4legendary$setHidden(lantern);

		if (!lantern) {
			return;
		}

		state.headEquipment = ItemStack.EMPTY;
		state.chestEquipment = ItemStack.EMPTY;
		state.legsEquipment = ItemStack.EMPTY;
		state.feetEquipment = ItemStack.EMPTY;
		state.headItem.clear();
		state.wornHeadType = null;
	}
}
