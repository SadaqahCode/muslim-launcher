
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

    ColorPreset("White",       "#FFFFFFFF"),
    ColorPreset("Parchment",   "#FFF5F3EC"),
    ColorPreset("Graphite",    "#FF42464B"),
    ColorPreset("AMOLED",      "#FF000000"),

    // ── 02. Earth ──────────────────────────────────────────────────

    ColorPreset("Linen",       "#FFE3D9C8"),
    ColorPreset("Ochre",       "#FFB69A55"),
    ColorPreset("Terracotta",  "#FFB47D65"),
    ColorPreset("Umber",       "#FF654536"),

    // ── 03. Green ──────────────────────────────────────────────────

    ColorPreset("Sage",        "#FFA4B4A0"),
    ColorPreset("Olive",       "#FF737C4C"),
    ColorPreset("Evergreen",   "#FF28634F"),
    ColorPreset("Deep Forest", "#FF101613"),

    // ── 04. Blue ───────────────────────────────────────────────────

    ColorPreset("Mist",        "#FFAEC4CE"),
    ColorPreset("Lagoon",      "#FF397A80"),
    ColorPreset("Cobalt",      "#FF2962FF"),
    ColorPreset("Midnight",    "#FF14213D"),

    // ── 05. Floral ─────────────────────────────────────────────────

    ColorPreset("Dusty Rose",  "#FFBD929C"),
    ColorPreset("Lavender",    "#FFB8A9D9"),
    ColorPreset("Mulberry",    "#FF79536B"),
    ColorPreset("Violet",      "#FF7C4DFF"),

    // ── 06. Vibrant ────────────────────────────────────────────────

    ColorPreset("Crimson",     "#FFE53935"),
    ColorPreset("Tangerine",   "#FFFF7900"),
    ColorPreset("Sunshine",    "#FFFFD600"),
    ColorPreset("Electric Lime","#FF76FF03"),
)


// ══════════════════════════════════════════════════════════════════════
// GRADIENT WALLPAPER COLORS
// ══════════════════════════════════════════════════════════════════════

internal val GradientPresets: List<GradientPreset> = listOf(

    // ── 01. Natural ────────────────────────────────────────────────
    // Earth, vegetation, and organic color combinations.

    GradientPreset("Desert Dune",    "#FFD8B78A", "#FFA36B38"),
    GradientPreset("Terracotta",     "#FFD58A68", "#FF864331"),
    GradientPreset("Olive Grove",    "#FF394329", "#FF929D61"),
    GradientPreset("Eucalyptus",     "#FFB7D3CB", "#FF527F73"),
    GradientPreset("Autumn",         "#FFA63D24", "#FFE5AE48"),
    GradientPreset("Earth & Water",  "#FF956444", "#FF397F83"),

    // ── 02. Pastel ─────────────────────────────────────────────────
    // Light, playful, and soft colors.

    GradientPreset("Peach Bloom",    "#FFFFD4B8", "#FFF1A5B5"),
    GradientPreset("Lavender Sky",   "#FFD9C2F0", "#FFA3BCEB"),
    GradientPreset("Mint Cloud",     "#FFBDEBD0", "#FF9BDDE8"),
    GradientPreset("Rosewater",      "#FFF5C4D5", "#FFD99EAE"),
    GradientPreset("Lemon Cream",    "#FFFFE69A", "#FFF5C49B"),
    GradientPreset("Cotton Candy",   "#FFF4AFE4", "#FFB2B8FA"),

    // ── 03. Deep ───────────────────────────────────────────────────
    // Dark backgrounds with rich chromatic character.

    GradientPreset("Forest Night",   "#FF101613", "#FF285B40"),
    GradientPreset("Deep Ocean",     "#FF08172E", "#FF234D80"),
    GradientPreset("Blue Hour",      "#FF242B50", "#FF657BAB"),
    GradientPreset("Mulberry",       "#FF32152F", "#FF84466E"),
    GradientPreset("Crimson Night",  "#FF300B1B", "#FFA32945"),
    GradientPreset("Amber Noir",     "#FF291B12", "#FFA47730"),

    // ── 04. Vibrant ────────────────────────────────────────────────
    // Saturated, energetic, and expressive colors.

    GradientPreset("Tropical Sunset","#FFFF512F", "#FFDD2476"),
    GradientPreset("Pacific",        "#FF0072FF", "#FF00C6FF"),
    GradientPreset("Spring Meadow",  "#FF11998E", "#FFA8E063"),
    GradientPreset("Mango",          "#FFFF8008", "#FFFFD200"),
    GradientPreset("Orchid",         "#FFDA22FF", "#FF9733EE"),
    GradientPreset("Coral Reef",     "#FFFF6B6B", "#FFFFB347"),

    // ── 05. Electric ───────────────────────────────────────────────
    // Neon, futuristic, and high-saturation combinations.

    GradientPreset("Cyberpunk",      "#FFFF007F", "#FF00FFFF"),
    GradientPreset("Synthwave",      "#FF7928CA", "#FFFF0080"),
    GradientPreset("Electric Dream", "#FF00F260", "#FF0575E6"),
    GradientPreset("Acid Lime",      "#FF39FF14", "#FFE6FF00"),
    GradientPreset("Laser Blue",     "#FF2400FF", "#FF00E5FF"),
    GradientPreset("Neon Flame",     "#FFFF0055", "#FFFF6B00"),

    // ── 06. Atmospheric ────────────────────────────────────────────
    // Cross-hue transitions inspired by natural phenomena.

    GradientPreset("Aurora",        "#FF09203F", "#FF57E6A1"),
    GradientPreset("Dawn",          "#FF6750A4", "#FFFFBC80"),
    GradientPreset("Solar Flare",   "#FF781C48", "#FFFFD166"),
    GradientPreset("Nebula",        "#FF142B66", "#FFC94BA8"),
    GradientPreset("Glacier",       "#FF245B8E", "#FFB4E4E6"),
    GradientPreset("Supernova",     "#FFFF3366", "#FF5328D7"),
    GradientPreset("Tropical Rain", "#FF006D77", "#FFD4E157"),
    GradientPreset("Afterglow",     "#FFE76F51", "#FF5546A3"),
    GradientPreset("Monsoon",       "#FF36455F", "#FF36B8A5"),
    GradientPreset("Sun Pillar",    "#FFF9D423", "#FFE65C00"),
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
