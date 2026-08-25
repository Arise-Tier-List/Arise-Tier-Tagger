package com.arise.arisetierlist.model;

import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;

import java.util.List;
import java.util.Optional;

public record GameMode(String id, String title, Section section) {
    public enum Section { TIER_LIST, SUBTIER }

    public static final GameMode NONE = new GameMode("none", "None", Section.TIER_LIST);

    public static final List<GameMode> TIER_LISTS = List.of(
            new GameMode("crystal", "Crystal", Section.TIER_LIST),
            new GameMode("sword", "Sword", Section.TIER_LIST),
            new GameMode("uhc", "UHC", Section.TIER_LIST),
            new GameMode("pot", "Pot", Section.TIER_LIST),
            new GameMode("nethpot", "NethPot", Section.TIER_LIST),
            new GameMode("smp", "SMP", Section.TIER_LIST),
            new GameMode("axe", "Axe", Section.TIER_LIST),
            new GameMode("mace", "Mace", Section.TIER_LIST)
    );

    public static final List<GameMode> SUBTIERS = List.of(
            new GameMode("dia_smp", "DiaSMP", Section.SUBTIER),
            new GameMode("og_vanilla", "OGV", Section.SUBTIER),
            new GameMode("speed", "Speed", Section.SUBTIER),
            new GameMode("minecart", "Cart", Section.SUBTIER),
            new GameMode("creeper", "Creeper", Section.SUBTIER),
            new GameMode("bed", "Bed", Section.SUBTIER),
            new GameMode("elytra", "Elytra", Section.SUBTIER),
            new GameMode("debuff", "Debuff", Section.SUBTIER),
            new GameMode("bow", "Bow", Section.SUBTIER),
            new GameMode("manhunt", "Manhunt", Section.SUBTIER),
            new GameMode("dia_crystal", "DiaCrystal", Section.SUBTIER),
            new GameMode("trident", "Trident", Section.SUBTIER)
    );

    public static List<GameMode> all() {
        return java.util.stream.Stream.concat(TIER_LISTS.stream(), SUBTIERS.stream()).toList();
    }

    public boolean isNone() { return this == NONE || id.equals("none"); }
    public boolean isTierList() { return section == Section.TIER_LIST; }
    public boolean isSubtier() { return section == Section.SUBTIER; }

    public static Optional<GameMode> find(String id) {
        if (id == null) return Optional.empty();
        return all().stream().filter(m -> m.id.equalsIgnoreCase(normalize(id))).findFirst();
    }

    public static String normalize(String id) {
        return switch (id.toLowerCase(java.util.Locale.ROOT)) {
            case "crystal", "crystals" -> "crystal";
            case "nethop", "neth_pot", "nethpot", "netheritepot", "netherite_pot" -> "nethpot";
            case "ogv", "ogvanilla", "og_vanilla" -> "og_vanilla";
            case "diasmp", "dia_smp" -> "dia_smp";
            case "diacrystal", "dia_crystal" -> "dia_crystal";
            case "cart", "minecart" -> "minecart";
            default -> id.toLowerCase(java.util.Locale.ROOT);
        };
    }

    private Pair<Character, TextColor> iconAndColor() {
        return switch (normalize(this.id)) {
            case "crystal" -> new Pair<>('\uE708', TextColor.fromFormatting(Formatting.LIGHT_PURPLE));
            case "axe" -> new Pair<>('\uE701', TextColor.fromFormatting(Formatting.GREEN));
            case "mace" -> new Pair<>('\uE702', TextColor.fromFormatting(Formatting.GRAY));
            case "nethpot" -> new Pair<>('\uE703', TextColor.fromRgb(0x7d4a40));
            case "pot" -> new Pair<>('\uE704', TextColor.fromRgb(0xff0000));
            case "smp" -> new Pair<>('\uE705', TextColor.fromRgb(0xeccb45));
            case "sword" -> new Pair<>('\uE706', TextColor.fromRgb(0xa4fdf0));
            case "uhc" -> new Pair<>('\uE707', TextColor.fromFormatting(Formatting.RED));
            case "bed" -> new Pair<>('\uE801', TextColor.fromRgb(0xff0000));
            case "bow" -> new Pair<>('\uE802', TextColor.fromRgb(0x663d10));
            case "creeper" -> new Pair<>('\uE803', TextColor.fromFormatting(Formatting.GREEN));
            case "debuff" -> new Pair<>('\uE804', TextColor.fromFormatting(Formatting.DARK_GRAY));
            case "dia_crystal" -> new Pair<>('\uE805', TextColor.fromFormatting(Formatting.AQUA));
            case "dia_smp" -> new Pair<>('\uE806', TextColor.fromRgb(0x8c668b));
            case "elytra" -> new Pair<>('\uE807', TextColor.fromRgb(0x8d8db1));
            case "manhunt" -> new Pair<>('\uE808', TextColor.fromFormatting(Formatting.RED));
            case "minecart" -> new Pair<>('\uE809', TextColor.fromFormatting(Formatting.GRAY));
            case "og_vanilla" -> new Pair<>('\uE810', TextColor.fromFormatting(Formatting.GOLD));
            case "speed" -> new Pair<>('\uE811', TextColor.fromRgb(0x43a9d1));
            case "trident" -> new Pair<>('\uE812', TextColor.fromRgb(0x579b8c));
            default -> new Pair<>('•', TextColor.fromFormatting(Formatting.WHITE));
        };
    }

    public Optional<Character> icon() {
        Pair<Character, TextColor> pair = iconAndColor();
        return pair.getRight().getRgb() == 0xFFFFFF ? Optional.empty() : Optional.of(pair.getLeft());
    }

    public Text asStyled(boolean withDefaultDot) {
        Pair<Character, TextColor> pair = iconAndColor();
        if (pair.getRight().getRgb() == 0xFFFFFF && !withDefaultDot) return Text.of(title);
        Text name = Text.literal(title).styled(s -> s.withColor(pair.getRight()));
        return Text.literal(pair.getLeft() + " ").append(name);
    }
}
