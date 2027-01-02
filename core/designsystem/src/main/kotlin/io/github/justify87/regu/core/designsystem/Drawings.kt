package io.github.justify87.regu.core.designsystem

import android.content.Context
import android.content.res.AssetManager
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import kotlin.math.pow

/** Je Stil eine Datei in `assets/motifs`. Woher die Zeichnungen stammen: `docs/icons/herkunft.txt`. */
enum class DrawingStyle(internal val file: String) {
    STRONG("strong"),
    COLORFUL("colorful"),

    /** [COLORFUL] für Stellen, an denen nur eine Farbe erlaubt ist. */
    COLORFUL_PLAIN("colorful_plain"),
    DUOTONE("duotone"),
    CLEAR("clear"),
}

/** Zeichnet ein Motiv in [tint]. Nur [DrawingStyle.COLORFUL] bringt eigene Farben mit. Der Name für die Vorlesehilfe steht außen. */
@Composable
fun MotifDrawing(motif: String, style: DrawingStyle, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val drawing = remember(motif, style) { Drawings.of(context, motif, style) }
    val deep = !darkPage()
    Spacer(modifier.size(size).drawBehind { drawing?.draw(this, tint, deep) })
}

/** Liest jede Datei nur einmal und wandelt jede Zeichnung erst um, wenn sie zu sehen ist. */
internal object Drawings {
    private val files = HashMap<DrawingStyle, Map<String, String>>()
    private val ready = HashMap<Pair<String, DrawingStyle>, Drawing?>()

    @Synchronized
    fun of(context: Context, motif: String, style: DrawingStyle): Drawing? =
        ready.getOrPut(motif to style) { lines(context.assets, style)[motif]?.let(::Drawing) }

    private fun lines(assets: AssetManager, style: DrawingStyle) = files.getOrPut(style) {
        assets.open("motifs/${style.file}.txt").bufferedReader().useLines { all -> all.associate { it.substringBefore('\t') to it.substringAfter('\t') } }
    }
}

/**
 * Eine Zeile aus der Datei: Kantenlänge, Tabulator, dann Teile, getrennt mit `|`. Jeder Teil besteht aus Angaben, einem `;` und dem Pfad.
 * Angaben: `F<Farbe>:<Deckkraft>` füllt, `S<Farbe>:<Deckkraft>:<Breite>` zieht eine Linie, `E` lässt Überlappungen frei. Farbe `c` ist die Schriftfarbe.
 */
internal class Drawing(line: String) {
    private val side = line.substringBefore('\t').toFloat()
    val parts: List<Part> = line.substringAfter('\t').split('|').map(::part)

    /** Mit [deep] sind die eigenen Farben satter: Auf hellem Grund wären sie sonst zu blass. */
    fun draw(scope: DrawScope, tint: Color, deep: Boolean) = with(scope) {
        scale(size.minDimension / side, Offset.Zero) { parts.forEach { it.draw(this, tint, deep) } }
    }

    private fun part(text: String): Part {
        val marks = text.substringBefore(';').split(' ')
        val path = PathParser().parsePathString(text.substringAfter(';')).toPath()
        if ("E" in marks) path.fillType = PathFillType.EvenOdd
        return Part(path, marks.find { it[0] == 'F' }?.let(::Ink), marks.find { it[0] == 'S' }?.let(::Ink))
    }
}

internal class Part(val path: Path, private val fill: Ink?, private val line: Ink?) {
    fun draw(scope: DrawScope, tint: Color, deep: Boolean) {
        if (fill != null) scope.drawPath(path, fill.on(tint, deep), fill.alpha)
        if (line != null) scope.drawPath(path, line.on(tint, deep), line.alpha, line.stroke)
    }
}

/** Weiß bleibt weiß, alles andere wird kräftiger. */
private const val DEEPER = 2f

internal class Ink(mark: String) {
    private val values = mark.drop(1).split(':')
    private val own = values[0].takeIf { it != "c" }?.let { Color(android.graphics.Color.parseColor(it)) }
    private val ownDeep = own?.run { Color(red.pow(DEEPER), green.pow(DEEPER), blue.pow(DEEPER)) }
    val alpha = values[1].toFloat()
    val stroke = Stroke(values.getOrNull(2)?.toFloat() ?: 0f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun on(tint: Color, deep: Boolean) = (if (deep) ownDeep else own) ?: tint
}
