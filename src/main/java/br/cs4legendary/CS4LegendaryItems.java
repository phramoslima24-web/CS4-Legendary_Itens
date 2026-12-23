package br.cs4legendary;

import br.cs4legendary.ability.BlindingCloud;
import br.cs4legendary.ability.CooldownKeeper;
import br.cs4legendary.ability.DragonDropHandler;
import br.cs4legendary.ability.PowerUse;
import br.cs4legendary.ability.TwinLink;
import br.cs4legendary.command.Cs4Command;
import br.cs4legendary.effect.HeldEffectsTicker;
import br.cs4legendary.effect.TridentFatigue;
import br.cs4legendary.item.ModItems;
import br.cs4legendary.item.StarterShulker;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class CS4LegendaryItems implements ModInitializer {
	public static final String MOD_ID = "cs4legendary";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModItems.register();
		StarterShulker.register();
		HeldEffectsTicker.register();
		TridentFatigue.register();
		CooldownKeeper.register();
		DragonDropHandler.register();
		BlindingCloud.register();
		PowerUse.register();
		TwinLink.register();
		Cs4Command.register();
	}
}
