package br.cs4legendary.client.mixin;

import br.cs4legendary.item.LegendaryData;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Atua no renderizador de JOGADORES. Cada cliente executa isto para todos os jogadores
 * que desenha, usando os itens na mão e a invisibilidade que o servidor já sincroniza.
 *
 * O jogo continua desenhando a armadura de quem está invisível; aqui ela é esvaziada
 * apenas no estado de renderização (o inventário não muda). Cabeças de mobs e de
 * jogadores e os élitros são preservados.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	// Descritor completo: a classe é genérica e possui métodos-ponte com o mesmo nome.
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
			+ "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void cs4legendary$hideArmor(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
		boolean lantern = LegendaryData.is(avatar.getMainHandItem(), LegendaryData.Type.LAMPIAO)
				|| LegendaryData.is(avatar.getOffhandItem(), LegendaryData.Type.LAMPIAO);

		if (!lantern || !avatar.isInvisible()) {
			return;
		}

		state.headEquipment = cs4legendary$withoutArmor(state.headEquipment);
		state.chestEquipment = cs4legendary$withoutArmor(state.chestEquipment);
		state.legsEquipment = cs4legendary$withoutArmor(state.legsEquipment);
		state.feetEquipment = cs4legendary$withoutArmor(state.feetEquipment);
	}

	/**
	 * Só remove o que é desenhado como armadura (componente EQUIPPABLE com asset de
	 * equipamento). Cabeças de mobs e de jogadores não têm asset e são devolvidas
	 * intactas; élitros têm asset, mas são identificados pelo componente GLIDER.
	 */
	@Unique
	private static ItemStack cs4legendary$withoutArmor(ItemStack stack) {
		if (stack.has(DataComponents.GLIDER)) {
			return stack;
		}

		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.assetId().isPresent() ? ItemStack.EMPTY : stack;
	}
}
