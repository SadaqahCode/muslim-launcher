
package com.sadaqahcode.muslimlauncher.ui.settings

internal data class ColorPreset(
    val name: String,
    val hex: String,
)

internal data class GradientPreset(
    val name: String,
    val start: String,
    val end: String,
)

// ══════════════════════════════════════════════════════════════════════
// PERSONALIZATION COLOR COLLECTION
// ══════════════════════════════════════════════════════════════════════
//
// Solid wallpapers    : 24 presets
// Gradient wallpapers : 36 presets
// Theme seed colors   : 36 presets
//
// Color format: #AARRGGBB
//
// The default application theme follows Quiet Earth.
// Personalization supports a broader range of visual preferences.
//
// ══════════════════════════════════════════════════════════════════════


// ══════════════════════════════════════════════════════════════════════
// SOLID WALLPAPER COLORS
// ══════════════════════════════════════════════════════════════════════

internal val ColorPresets: List<ColorPreset> = listOf(

    // ── 01. Neutral ────────────────────────────────────────────────
    // Clean, understated, and achromatic backgrounds.

    ColorPreset("White",         "#FFFFFFFF"),
    ColorPreset("Ivory",         "#FFF8F3E4"),
    ColorPreset("Slate",         "#FF414B59"),
    ColorPreset("AMOLED",        "#FF000000"),

    // ── 02. Earth ──────────────────────────────────────────────────
    // Warm colors inspired by soil, minerals, and natural materials.

    ColorPreset("Sand",          "#FFD9BC8C"),
    ColorPreset("Copper",        "#FF98502B"),
    ColorPreset("Clay",          "#FF762E37"),
    ColorPreset("Espresso",      "#FF382719"),

    // ── 03. Green ──────────────────────────────────────────────────
    // Botanical, refreshing, and organic shades.

    ColorPreset("Pistachio",     "#FFD6EAA6"),
    ColorPreset("Seafoam",       "#FF7EDDC4"),
    ColorPreset("Jade",          "#FF17644D"),
    ColorPreset("Forest",        "#FF101613"),

    // ── 04. Blue ───────────────────────────────────────────────────
    // Cool, atmospheric, and aquatic tones.

    ColorPreset("Ice Blue",      "#FFB9E4FA"),
    ColorPreset("Azure",         "#FF55BCFF"),
    ColorPreset("Cobalt",        "#FF244AC1"),
    ColorPreset("Midnight",      "#FF111D38"),

    // ── 05. Floral ─────────────────────────────────────────────────
    // Soft blossoms, rich berries, and expressive violet shades.

    ColorPreset("Blush",         "#FFFFC4D5"),
    ColorPreset("Lilac",         "#FFDCC6FA"),
    ColorPreset("Plum",          "#FF79305E"),
    ColorPreset("Indigo",        "#FF43258F"),

    // ── 06. Vibrant ────────────────────────────────────────────────
    // Bold, energetic, and highly saturated colors.

    ColorPreset("Cherry",        "#FFB82045"),
    ColorPreset("Tangerine",     "#FFFF9B32"),
    ColorPreset("Sunshine",      "#FFFFE32D"),
    ColorPreset("Electric Lime", "#FFAFFF00"),
)


// ══════════════════════════════════════════════════════════════════════
// GRADIENT WALLPAPER COLORS
// ══════════════════════════════════════════════════════════════════════

internal val GradientPresets: List<GradientPreset> = listOf(

    // ── 01. Natural ────────────────────────────────────────────────
    // Earth, minerals, vegetation, and organic materials.

    GradientPreset("Golden Sand",    "#FFEEDDB5", "#FFC6A06F"),
    GradientPreset("Canyon Clay",    "#FF9E492B", "#FF5E263F"),
    GradientPreset("Moss & Bark",    "#FF34482F", "#FF6B5028"),
    GradientPreset("Silver Sage",    "#FFD5E3C7", "#FF92B5AD"),
    GradientPreset("Redwood",        "#FF63291E", "#FF8A543B"),
    GradientPreset("Riverstone",     "#FFD1D4DB", "#FF8CAFB7"),

    // ── 02. Pastel ─────────────────────────────────────────────────
    // Soft, airy, delicate, and comforting color combinations.

    GradientPreset("Apricot Milk",   "#FFFFE5BA", "#FFF6AD9C"),
    GradientPreset("Lilac Mist",     "#FFF2E2FF", "#FFADB7EF"),
    GradientPreset("Sorbet",         "#FFFFD4E9", "#FFFBCB83"),
    GradientPreset("Pistachio Cream","#FFEDF7C4", "#FFA8DDA6"),
    GradientPreset("Ice Petal",      "#FFD7F5FF", "#FFE4D2FF"),
    GradientPreset("Ballet Rose",    "#FFFFE6F1", "#FFDCA7CE"),

    // ── 03. Deep ───────────────────────────────────────────────────
    // Dark, refined backgrounds with rich chromatic depth.

    GradientPreset("Forest Night",   "#FF101613", "#FF285B40"),
    GradientPreset("Abyss",          "#FF071526", "#FF143F78"),
    GradientPreset("Black Cherry",   "#FF260921", "#FF8C274D"),
    GradientPreset("Midnight Iris",  "#FF20193D", "#FF514785"),
    GradientPreset("Smoked Copper",  "#FF201D26", "#FF80522D"),
    GradientPreset("Obsidian",       "#FF101014", "#FF4E5059"),

    // ── 04. Vibrant ────────────────────────────────────────────────
    // Expressive, fresh, and saturated color combinations.

    GradientPreset("Marigold",       "#FFFFE83D", "#FFFF9C28"),
    GradientPreset("Lagoon",         "#FF55D9F4", "#FF80F0BC"),
    GradientPreset("Berry Punch",    "#FFFF95C1", "#FFE5A4FF"),
    GradientPreset("Papaya",         "#FFFFB76B", "#FFFF8D98"),
    GradientPreset("Kiwi Splash",    "#FFB9F547", "#FF69D6A2"),
    GradientPreset("Royal Violet",   "#FF5120BC", "#FF9B2764"),

    // ── 05. Electric ───────────────────────────────────────────────
    // High-energy, futuristic, and digitally inspired colors.

    GradientPreset("Cyberpunk",      "#FFB80065", "#FF006C80"),
    GradientPreset("Voltage",        "#FFB4FF00", "#FFFFFF24"),
    GradientPreset("Hyperdrive",     "#FF2200B8", "#FF0055A5"),
    GradientPreset("Laser Mint",     "#FF00F2B1", "#FF71BAFF"),
    GradientPreset("Infrared",       "#FFA51D28", "#FF9A4A00"),
    GradientPreset("Ultraviolet",    "#FF30066D", "#FF9D2B92"),

    // ── 06. Atmospheric ────────────────────────────────────────────
    // Landscapes, celestial phenomena, weather, and ambient light.

    GradientPreset("Northern Lights","#FF09203F", "#FF246D54"),
    GradientPreset("Morning Halo",   "#FFA7C8FF", "#FFFFE4AD"),
    GradientPreset("Moonstone",      "#FFB7C9E2", "#FFF0F4EC"),
    GradientPreset("Dust Storm",     "#FF61574D", "#FF5F4160"),
    GradientPreset("Event Horizon", "#FF1A0C30", "#FF4F247B"),
    GradientPreset("Rainforest",     "#FF004C52", "#FF506322"),
    GradientPreset("Ember Sky",      "#FF8D2C24", "#FF784478"),
    GradientPreset("Polar Twilight", "#FF1D4059", "#FF4F4C80"),
    GradientPreset("Cloudbreak",     "#FFB5D8F5", "#FFFFE0E6"),
    GradientPreset("Champagne",      "#FFFFF5D6", "#FFE7D18A"),
)


// ══════════════════════════════════════════════════════════════════════
// CUSTOM THEME SEED PALETTE
// ══════════════════════════════════════════════════════════════════════
//
// Seed colors are inputs for custom Material 3 color scheme generation.
//
// ══════════════════════════════════════════════════════════════════════

internal val ColorPalletePresets: List<ColorPreset> = listOf(

    // ── 01. Neutral ────────────────────────────────────────────────

    ColorPreset("Carbon",      "#FF303030"),
    ColorPreset("Slate",       "#FF64748B"),
    ColorPreset("Stone",       "#FF8D8174"),
    ColorPreset("Silver",      "#FF9CA3AF"),
    ColorPreset("Taupe",       "#FFA58C9B"),
    ColorPreset("Pearl",       "#FFE7E5E4"),

    // ── 02. Red & Pink ─────────────────────────────────────────────

    ColorPreset("Crimson",     "#FFD32F2F"),
    ColorPreset("Ruby",        "#FFE11D48"),
    ColorPreset("Rose",        "#FFBD7889"),
    ColorPreset("Magenta",     "#FFD81B60"),
    ColorPreset("Fuchsia",     "#FFE040FB"),
    ColorPreset("Blush",       "#FFF48FB1"),

    // ── 03. Orange & Yellow ────────────────────────────────────────

    ColorPreset("Terracotta",  "#FFB76048"),
    ColorPreset("Orange",      "#FFFF6D00"),
    ColorPreset("Coral",       "#FFFF7660"),
    ColorPreset("Amber",       "#FFFFA000"),
    ColorPreset("Gold",        "#FFC5A028"),
    ColorPreset("Lemon",       "#FFD4D900"),

    // ── 04. Green ──────────────────────────────────────────────────

    ColorPreset("Olive",       "#FF808B32"),
    ColorPreset("Forest",      "#FF28634F"),
    ColorPreset("Emerald",     "#FF168569"),
    ColorPreset("Leaf",        "#FF43A047"),
    ColorPreset("Lime",        "#FF76C900"),
    ColorPreset("Mint",        "#FF39C9A0"),

    // ── 05. Cyan & Blue ────────────────────────────────────────────

    ColorPreset("Teal",        "#FF008577"),
    ColorPreset("Turquoise",   "#FF00B8B8"),
    ColorPreset("Cyan",        "#FF00B8D4"),
    ColorPreset("Sky",         "#FF039BE5"),
    ColorPreset("Cobalt",      "#FF2962FF"),
    ColorPreset("Navy",        "#FF243B78"),

    // ── 06. Indigo & Purple ────────────────────────────────────────

    ColorPreset("Indigo",      "#FF3F51B5"),
    ColorPreset("Periwinkle",  "#FF8588D8"),
    ColorPreset("Violet",      "#FF7C4DFF"),
    ColorPreset("Amethyst",    "#FF9566BB"),
    ColorPreset("Purple",      "#FF9C27B0"),
    ColorPreset("Plum",        "#FF713D73"),
)
