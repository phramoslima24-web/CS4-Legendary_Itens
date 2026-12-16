
package br.cs4legendary.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Marca um ItemStack comum com o poder CS4 escolhido. A marca acompanha o item em inventários, baús e multiplayer. */
public final class LegendaryData {
    public static final String COMPONENT_KEY = "CS4Legendary";

    public enum Type {
        ESCUDO("Escudo_Lendario", true),
        LAMPIAO("Lampiao_Lendario", false),
        CAPACETE_1("Capacete_Lendario_1", false),
        CAPACETE_2("Capacete_Lendario_2", false),
        DRAGAO("Dragao_Lendario", false),
        ESPADA("Espada_do_Cacador", true),
        TRIDENTE("Tridente_Lendario", false),
        POCAO("Pocao_Lendaria", false),
        BATATA("Batata_do_Bobo", false),
        PENA("Pena_Lendaria", false),
        PICARETA("Picareta_Lendaria", true),
        BOTA("Bota_Lendaria", true);

        private final String command;
        private final boolean glint;

        Type(String command, boolean glint) {
            this.command = command;
            this.glint = glint;
        }

        public String command() {
            return command;
        }

        public boolean glint() {
            return glint;
        }

        public static Type fromCommand(String value) {
            for (Type type : values()) {
                if (type.command.equals(value)) return type;
            }
            return null;
        }
    }

    private LegendaryData() {}

    public static void apply(ItemStack stack, Type type) {
        CustomData.update(
            DataComponents.CUSTOM_DATA,
            stack,
            tag -> tag.putString(COMPONENT_KEY, type.command())
        );

        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, type.glint());
    }

    public static Type get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;

        CompoundTag tag = data.copyTag();

        // Minecraft 26.4: getString retorna Optional<String>.
        String command = tag.getString(COMPONENT_KEY).orElse("");

        return Type.fromCommand(command);
    }

    public static boolean isLegendary(ItemStack stack) {
        return get(stack) != null;
    }

    public static boolean is(ItemStack stack, Type type) {
        return get(stack) == type;
    }
}
