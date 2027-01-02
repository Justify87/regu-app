package io.github.justify87.regu.core.domain

import java.io.Serializable

/** Wie ein Motiv gezeichnet ist. Gilt für die ganze App, ein einzelnes Icon darf abweichen. */
enum class IconStyle { STRONG, COLORFUL, DUOTONE, CLEAR }

/** Ein gewähltes Icon. Ohne [style] gilt der Stil der App. Serializable, damit es auf einer offenen Seite das Drehen übersteht. */
data class IconChoice(val motif: String, val style: IconStyle? = null) : Serializable {
    /** Fehlt nur, wenn eine neuere Version von Regu das Icon gewählt hat. */
    val known: Motif? get() = Motifs.byId[motif]
}

/** Gelb, Orange und Rot fehlen: Die gehören der Dringlichkeit. */
enum class CategoryColor { BLUE, TURQUOISE, GREEN, VIOLET, PINK, GREY }

/** Icon und Farbe einer Kategorie. Ohne Icon gibt es keinen Eintrag. */
data class CategoryLook(val icon: IconChoice, val color: CategoryColor) : Serializable

/** Die Themen der Auswahl. [color] bekommt eine Kategorie, die ein Motiv daraus wählt. */
enum class IconTheme(val color: CategoryColor) {
    CLEANING(CategoryColor.BLUE),
    KITCHEN(CategoryColor.TURQUOISE),
    HOME(CategoryColor.GREY),
    GARDEN(CategoryColor.GREEN),
    ANIMALS(CategoryColor.GREEN),
    BODY(CategoryColor.PINK),
    HEALTH(CategoryColor.PINK),
    SPORT(CategoryColor.VIOLET),
    TRAVEL(CategoryColor.GREY),
    MONEY(CategoryColor.TURQUOISE),
    TECH(CategoryColor.BLUE),
    FAMILY(CategoryColor.VIOLET),
    GENERAL(CategoryColor.BLUE),
}

/** [id] ist zugleich der deutsche Name. Er steht in den Daten der Nutzer und darf sich nie ändern. */
class Motif internal constructor(
    val id: String,
    val english: String,
    internal val keywords: String,
    val theme: IconTheme,
    /** In diesen Stilen gibt es eine Zeichnung, mindestens in einem. */
    val styles: Set<IconStyle>,
) {
    /** Der gewünschte Stil, sonst der nächste, den es gibt. So bleibt nie eine Stelle leer. */
    fun styleFor(wanted: IconStyle): IconStyle = (listOf(wanted) + Fallback).first { it in styles }

    private companion object {
        val Fallback = listOf(IconStyle.STRONG, IconStyle.CLEAR, IconStyle.DUOTONE, IconStyle.COLORFUL)
    }
}
