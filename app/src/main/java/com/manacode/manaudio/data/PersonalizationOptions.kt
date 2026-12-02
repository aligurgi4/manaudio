package com.manacode.manaudio.data

/** Catalog for the personalization previews shown in Settings. */
enum class PersonalizationCategory(val title: String) {
    APPEARANCE("Appearance"),
    LAYOUT("Layout Studio"),
    VISUALIZER("Visualizer Lab"),
    MOTION("Motion Studio"),
    TYPOGRAPHY("Typography"),
}

data class PersonalizationOption(
    val id: String,
    val category: PersonalizationCategory,
    val title: String,
    val description: String,
    val preview: String,
) {
    companion object {
        val catalog = listOf(
            PersonalizationOption("background_color", PersonalizationCategory.APPEARANCE, "Background color", "Choose a custom canvas color while preserving readable contrast.", "Deep graphite"),
            PersonalizationOption("card_color", PersonalizationCategory.APPEARANCE, "Card surfaces", "Tune card and panel colors independently from the page background.", "Layered surfaces"),
            PersonalizationOption("text_icon_color", PersonalizationCategory.APPEARANCE, "Text and icon colors", "Set primary and secondary text colors with an accessibility preview.", "Silver · muted"),
            PersonalizationOption("icon_color", PersonalizationCategory.APPEARANCE, "Icon color", "Set a dedicated icon tone independently from text.", "Soft silver"),
            PersonalizationOption("border_style", PersonalizationCategory.APPEARANCE, "Border style", "Adjust outline color and strength across the interface.", "Subtle edge"),
            PersonalizationOption("corner_radius", PersonalizationCategory.APPEARANCE, "Corner radius", "Set consistent corner curves for cards and controls.", "12 dp"),
            PersonalizationOption("visual_intensity", PersonalizationCategory.APPEARANCE, "Visual intensity", "Fine-tune contrast, texture, and background ornament strength.", "Soft texture"),
            PersonalizationOption("visual_density", PersonalizationCategory.APPEARANCE, "Visual density", "Adjust visual element density while keeping text readable.", "Comfortable spacing"),
            PersonalizationOption("home_layout", PersonalizationCategory.LAYOUT, "Home layout", "Choose a compact or editorial home layout.", "Editorial"),
            PersonalizationOption("home_cards", PersonalizationCategory.LAYOUT, "Home card studio", "Choose card shapes, spacing, and artwork treatment.", "Wide artwork cards"),
            PersonalizationOption("artwork_size", PersonalizationCategory.LAYOUT, "Artwork size", "Set precise artwork scale for album and track surfaces.", "Large · 1:1"),
            PersonalizationOption("artwork_position", PersonalizationCategory.LAYOUT, "Artwork placement", "Adjust alignment and crop behavior for artwork.", "Centered · fit"),
            PersonalizationOption("mini_player_layout", PersonalizationCategory.LAYOUT, "Mini player layout", "Choose compact, expanded, and artwork-led player layouts.", "Compact with cover"),
            PersonalizationOption("now_playing_layout", PersonalizationCategory.LAYOUT, "Now Playing layout", "Arrange artwork, metadata, queue controls, and visualizer.", "Artwork first"),
            PersonalizationOption("home_sections", PersonalizationCategory.LAYOUT, "Home sections", "Choose which supported sections appear on your home page.", "Recently added · albums"),
            PersonalizationOption("visualizer_color", PersonalizationCategory.VISUALIZER, "Visualizer colors", "Set a custom palette for bars, waves, and playback accents.", "Silver gradient"),
            PersonalizationOption("visualizer_sensitivity", PersonalizationCategory.VISUALIZER, "Sensitivity and intensity", "Tune response strength for the live audio visualizer.", "Balanced"),
            PersonalizationOption("visualizer_density", PersonalizationCategory.VISUALIZER, "Height and density", "Control visualizer height and the number of elements.", "24 elements · 64 dp"),
            PersonalizationOption("visualizer_motion", PersonalizationCategory.VISUALIZER, "Visualizer speed and style", "Adjust motion speed, decay, and rendering details.", "Smooth decay"),
            PersonalizationOption("animation_set", PersonalizationCategory.MOTION, "Animation set", "Choose a coordinated set of interface motion effects.", "Organic ink"),
            PersonalizationOption("transition_style", PersonalizationCategory.MOTION, "Page transitions", "Choose fades, short slides, or softer page transitions.", "Fade + drift"),
            PersonalizationOption("animation_speed", PersonalizationCategory.MOTION, "Animation speed", "Set the duration and pacing of supported transitions.", "320 ms"),
            PersonalizationOption("motion_range", PersonalizationCategory.MOTION, "Motion range", "Adjust the distance and amplitude of ambient movement.", "Low"),
            PersonalizationOption("font_family", PersonalizationCategory.TYPOGRAPHY, "Font family", "Choose compatible fonts while retaining Persian and English shaping.", "IranNastaliq · Sans"),
            PersonalizationOption("font_scale", PersonalizationCategory.TYPOGRAPHY, "Text size", "Set independent display and body text sizes.", "Body 14 sp"),
            PersonalizationOption("font_weight", PersonalizationCategory.TYPOGRAPHY, "Font weight", "Tune title and metadata weight for each supported font.", "Regular · medium"),
            PersonalizationOption("text_style", PersonalizationCategory.TYPOGRAPHY, "Text appearance", "Adjust letter spacing and metadata hierarchy.", "Quiet metadata"),
        )
    }
}
