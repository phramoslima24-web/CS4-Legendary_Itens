package br.cs4legendary.item;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipDisplay;

/** Monta cada item lendário já com o item base, o nome e os componentes. */
public final class LegendaryStacks {
    private LegendaryStacks() {}

    public static ItemStack create(LegendaryData.Type type) {
        return switch (type) {
            case ESCUDO -> full(type, Items.SHIELD, "Escudo Lendário");
            case PICARETA -> full(type, Items.IRON_PICKAXE, "Picareta Lendária");
            case LAMPIAO -> full(type, Items.SOUL_LANTERN, "Lampião Lendário");
            case ESPADA -> full(type, Items.GOLDEN_SWORD, "Espada do caçador");
            case DRAGAO -> full(type, Items.DRAGON_HEAD, "Dragão Lendário");
            case PENA -> full(type, Items.FEATHER, "Pena Lendária");
            case TRIDENTE -> full(type, Items.TRIDENT, "Tridente Lendário");
            case BATATA -> {
                ItemStack stack = full(type, Items.POTATO, "Batata do Bobo");
                stack.set(DataComponents.CUSTOM_NAME, name("Batata do Bobo", false));
                yield stack;
            }
            case POCAO -> {
                ItemStack stack = full(type, Items.SPLASH_POTION, "Poção Lendária");
                stack.set(DataComponents.POTION_CONTENTS,
                        new PotionContents(Optional.empty(), Optional.of(14824567), List.of(), Optional.empty()));
                yield stack;
            }
            case BOTA -> simple(type, Items.DIAMOND_BOOTS, name("Bota Lendária", true));
            case CAPACETE_1, CAPACETE_2 -> simple(type, Items.TURTLE_HELMET, name("Capacete dos gemeos", false));
        };
    }

    /** Só o nome, sem brilho (botas e capacete). */
    private static ItemStack simple(LegendaryData.Type type, Item item, Component name) {
        ItemStack stack = new ItemStack(item);
        LegendaryData.apply(stack, type);
        stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        stack.set(DataComponents.CUSTOM_NAME, name);
        return stack;
    }

    /** Nome, brilho, inquebrável e descrição sem encantamentos. */
    private static ItemStack full(LegendaryData.Type type, Item item, String title) {
        ItemStack stack = simple(type, item, name(title, true));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        stack.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT
                .withHidden(DataComponents.ENCHANTMENTS, true)
                .withHidden(DataComponents.UNBREAKABLE, true));
        return stack;
    }

    private static Component name(String text, boolean italic) {
        return Component.literal(text)
                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD, ChatFormatting.UNDERLINE)
                .withStyle(style -> style.withItalic(italic));
    }
}
