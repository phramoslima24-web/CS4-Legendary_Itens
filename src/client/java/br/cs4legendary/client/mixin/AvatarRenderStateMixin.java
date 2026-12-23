package br.cs4legendary.client.mixin;

import br.cs4legendary.client.LanternState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements LanternState {
	@Unique
	private boolean cs4legendary$hidden;

	@Override
	public boolean cs4legendary$hidden() {
		return cs4legendary$hidden;
	}

	@Override
	public void cs4legendary$setHidden(boolean hidden) {
		cs4legendary$hidden = hidden;
	}
}
