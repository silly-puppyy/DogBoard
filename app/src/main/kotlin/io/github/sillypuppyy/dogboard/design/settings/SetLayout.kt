package io.github.sillypuppyy.dogboard.design.settings

import io.github.sillypuppyy.dogboard.ime.GeneratedLayouts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sillypuppyy.dogboard.design.CssShadow
import io.github.sillypuppyy.dogboard.design.DText
import io.github.sillypuppyy.dogboard.design.KbProps
import io.github.sillypuppyy.dogboard.design.KbSpec
import io.github.sillypuppyy.dogboard.design.KbView
import io.github.sillypuppyy.dogboard.design.Symbol
import io.github.sillypuppyy.dogboard.design.cssShadow
import io.github.sillypuppyy.dogboard.design.liveDark
import io.github.sillypuppyy.dogboard.design.liveTheme

/**
 * The layout elements (SetLayout.dc.html:96-98): number row, bottom row, long-press hints, space-bar
 * label, action key, letter case.
 */
data class LayoutElements(
    val numRow: String = "off", // off, on, hints
    val bottom: String = "simple", // simple, classic
    val hints: String = "off", // off, accents, symbols
    val space: String = "auto", // auto, lang, space, blank
    val action: String = "icon", // icon, word
    val caseMode: String = "shift", // shift, caps
    // mix and match: the symbol pages and ?123 / action keys as pills
    val symbols: String = "iphone", // iphone (123 / #+=), android (?123 / =\<)
    val pill: Boolean = false,
    /** Gboard's larger function icons (shift, delete, return, emoji) instead of iOS's. */
    val bigIcons: Boolean = false,
    /** When the symbols page goes back to the letters: any, space (default, as on an iPhone), none. */
    val symbolsReturn: String = "space",
    /**
     * The key beside 123: emoji (tap for emoji, hold for the keyboard list), globe (Gboard's: tap for the next language,
     * hold for emoji) or globeEmoji (a globe that opens emoji on a tap and the next language on hold). Not part of the
     * presets: either preset keeps the choice.
     */
    val emojiKey: String = "emoji",
) {
    /** The elements a preset sets (all but [emojiKey]). */
    fun presetPart() = copy(emojiKey = "emoji")

    companion object {
        /** SetLayout.dc.html:96-97: the two presets. */
        /** iPhone-style (was "Simple"). */
        val SIMPLE = LayoutElements()
        // digits on the top row only, as Gboard and the designer's answer (D3) have it; symbol or
        // accent hints stay one choice away (Settings > Layout > Hints)
        /** Android-style (was "Classic"): Gboard's bottom row, symbol pages and pill keys. */
        val CLASSIC = LayoutElements(numRow = "hints", bottom = "classic", hints = "off", symbols = "android", pill = true, bigIcons = true)
        /** What a fresh install has (AppPrefs) and what each element's reset puts back. */
        val DEFAULT = CLASSIC
    }
}

/**
 * A theme preview drawn with the user's layout [e]: bottom row, symbol keys, pills, hints, space label, action key, letter
 * case and the emoji or globe key. Not the number row: a tile keeps its height, and a fifth row would squash its keys.
 */
fun KbProps.inLayout(e: LayoutElements) = copy(
    kstyle = if (e.bottom == "classic") "android" else "ios", numberRow = false, numRow = if (e.numRow == "hints") "hints" else "off",
    hintKind = e.hints, spaceLabel = e.space, actionStyle = e.action, caseMode = e.caseMode, symbols = e.symbols, pillKeys = e.pill, bigIcons = e.bigIcons,
    fnKey = if (e.emojiKey == "emoji") "emoji" else "globe",
)

/** What the live page shows and does: the stored elements and a setter (the screen saves each change). */
class SetLayoutState(
    val elements: LayoutElements,
    val onChange: (LayoutElements) -> Unit,
    val onBack: () -> Unit,
    /** The language and layout under the title ("English (US), QWERTY"). */
    val subtitle: String = "English (US), QWERTY",
    /** The letter layout (gen_layouts.py ids); null hides the choice (previews). */
    val layoutId: String? = null,
    /** A card picked: its layout id and language (the layout becomes that language's; live if it is the active one). */
    val onLayoutId: (String, String) -> Unit = { _, _ -> },
    /** Opens Languages, where each keyboard's letters are picked. */
    val onLanguages: () -> Unit = {},
    /** Each language's chosen layout (LanguageLayouts.layoutOf): the ticked card per language. */
    val layoutOf: (String) -> String? = { null },
    /** The user's languages (codes, "cs"): the Letters group offers their layouts (the full list is 1469). */
    val languages: List<String> = listOf("en"),
    /** Keyboard height in percent (moved here from the home page, settings tree v3); null hides it. */
    val heightPercent: Int? = null,
    val onHeightPercent: (Int) -> Unit = {},
)

/** SetLayout.dc.html:107-112: the note under the preset selector. */
private val PRESET_NOTES = mapOf(
    "simple" to "As on an iPhone: a wide return key, punctuation on the 123 pages and on long-press.",
    "classic" to "As on Android: comma and period beside space, digits on the top row, round ?123 and action keys.",
    "custom" to "Your own mix. Pick iPhone-style or Android-style to start over from a preset.",
)

/** Settings › Layout, mix and match (SetLayout.dc.html, 390 x 1900). */
@Composable
fun SetLayout(state: SetLayoutState) {
    val st = state.elements
    // :105-106 the preset is whichever one every element matches, else Custom
    val preset = when (st.presetPart()) { LayoutElements.SIMPLE -> "simple"; LayoutElements.CLASSIC -> "classic"; else -> "custom" }
    var field by remember { mutableStateOf("text") } // :98 the preview's field, not stored
    var plane by remember { mutableStateOf("base") } // the preview's page: letters or a symbols page, not stored
    Box(Modifier.fillMaxSize().background(SetColors.screen)) {
        // the header sits below the real status bar (the canvas's fixed 40 dp let the
        // status band cover it), and the preview stays in view, at the keyboard's real size, while the
        // options scroll under it (round keys, hold for symbols, space label, action key showed nothing)
        Column(Modifier.fillMaxSize().windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.statusBars)) {
            // :18-22 header: back, title, Reset all while anything differs from Simple (no language line: it named only
            // the first keyboard, "English (US)", though the layout applies to all)
            Row(Modifier.fillMaxWidth().height(64.dp).padding(start = 4.dp, end = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).clickable { state.onBack() }, contentAlignment = Alignment.Center) { Symbol("arrow_back", 24.sp, SetColors.onSurface) }
                DText("Layout", Modifier.weight(1f), style = setText(22f).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Start))
                if (st != LayoutElements.SIMPLE) {
                    Box(Modifier.height(40.dp).clip(RoundedCornerShape(20.dp)).clickable { state.onChange(LayoutElements.SIMPLE) }.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        DText("Reset all", style = setText(14f, 500, SetColors.primary))
                    }
                }
            }
            // :24-29 the preview: field chips and the keyboard as set, full width at its real size
            Column(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((id, label) in listOf("text" to "Message", "email" to "Email", "url" to "Web address")) {
                        val on = field == id
                        Box(
                            Modifier.height(32.dp).clip(RoundedCornerShape(8.dp)).background(if (on) SetColors.secondaryContainer else Color.Transparent)
                                .then(if (on) Modifier else Modifier.cssShadow(listOf(CssShadow(true, 0f, 0f, 0f, 1f, SetColors.outline)), RoundedCornerShape(8.dp)))
                                .clickable { field = id }.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) { DText(label, style = setText(13f, 500, if (on) SetColors.onSecondaryContainer else SetColors.onSurfaceVariant)) }
                    }
                }
                // "The symbols page isn't previewed in the settings": which page the preview shows
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((id, label) in listOf("base" to "Letters", "symbol-1" to "Symbols", "symbol-2" to "More symbols")) {
                        val on = plane == id
                        Box(
                            Modifier.height(32.dp).clip(RoundedCornerShape(8.dp)).background(if (on) SetColors.secondaryContainer else Color.Transparent)
                                .then(if (on) Modifier else Modifier.cssShadow(listOf(CssShadow(true, 0f, 0f, 0f, 1f, SetColors.outline)), RoundedCornerShape(8.dp)))
                                .clickable { plane = id }.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) { DText(label, style = setText(13f, 500, if (on) SetColors.onSecondaryContainer else SetColors.onSurfaceVariant)) }
                    }
                }
                val dark = liveDark()
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // the keyboard's rows at their real pitch (57.9 dp at 100 %, measured on the
                    // emulator, as Gboard's); a number row adds 0.58 of a row, as on the keyboard
                    val rows = 4f + if (st.numRow == "on") 0.58f else 0f
                    val keyH = ROW_PITCH_DP * rows * (state.heightPercent ?: 100) / 100f
                    val props = liveTheme().apply(
                        KbProps(
                            dark = dark, width = maxWidth.value, keyH = keyH, field = field, bar = "bal", plane = plane,
                            ret = when (field) { "url" -> "go"; "email" -> "next"; else -> "send" },
                            kstyle = if (st.bottom == "classic") "android" else "ios",
                            numberRow = st.numRow == "on", numRow = st.numRow, hintKind = st.hints, spaceLabel = st.space,
                            actionStyle = st.action, caseMode = st.caseMode, symbols = st.symbols, pillKeys = st.pill, bigIcons = st.bigIcons,
                            fnKey = if (st.emojiKey == "emoji") "emoji" else "globe",
                        ),
                    )
                    val render = remember(props) { KbSpec.render(props) }
                    KbView(render)
                }
            }
            Column(
                Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
            // DogBoard: the letter layout (moved here from the old Typing screen, 2026-11-17)
            // each keyboard's letters (QWERTY, AZERTY, ...) are on its own page in Languages (moved there 2026-11-24:
            // here they named only the first keyboard's language)
            SetGroup("Letters") {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).background(SetColors.row).clickable { state.onLanguages() }.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        DText("Each keyboard’s letters", style = setText(16f).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Start))
                        DText("QWERTY, AZERTY and others: tap a keyboard in Languages", style = setText(13f, color = SetColors.onSurfaceVariant).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Start), maxLines = 3)
                    }
                    Symbol("chevron_right", 22.sp, SetColors.onSurfaceVariant)
                }
            }
            // :31-41 Preset
            SetGroup("Preset") {
                Column(Modifier.fillMaxWidth().background(SetColors.row).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Segmented(
                        "layout:preset", listOf("Android-style", "iPhone-style", "Custom"), listOf("classic", "simple", "custom").indexOf(preset),
                    ) { i -> if (i == 0) state.onChange(LayoutElements.CLASSIC.copy(emojiKey = st.emojiKey)) else if (i == 1) state.onChange(LayoutElements.SIMPLE.copy(emojiKey = st.emojiKey)) }
                    DText(PRESET_NOTES.getValue(preset), style = setText(13f, color = SetColors.onSurfaceVariant), maxLines = 8)
                }
            }
            // :43-78 Mix and match
            // 16 dp side margins as every other settings page (it ran edge to edge; borders audit)
            SetGroup("Mix and match", Modifier.padding(horizontal = 16.dp)) {
                ElementRow("Number row", "A row of digits above the letters, or each digit on its top-row letter, typed by holding it.", st.numRow != LayoutElements.DEFAULT.numRow, { state.onChange(st.copy(numRow = LayoutElements.DEFAULT.numRow)) }) {
                    ElementSeg("numrow", listOf("off" to "Off", "on" to "Always", "hints" to "On hold"), st.numRow) { state.onChange(st.copy(numRow = it)) }
                }
                ElementRow("Bottom row", "Where comma and period live. Email fields put @ in the comma slot, web addresses /.", st.bottom != LayoutElements.DEFAULT.bottom, { state.onChange(st.copy(bottom = LayoutElements.DEFAULT.bottom)) }) {
                    BottomRowCard(st.bottom == "simple", "123, emoji, space, action", listOf(Mk("123", 1.24f, 'f'), Mk("emo", 1.25f, 'f'), Mk("", 5f, 'k'), Mk("ret", 2.5f, 'a'))) { state.onChange(st.copy(bottom = "simple")) }
                    BottomRowCard(st.bottom == "classic", "?123, comma, emoji, space, period, action", listOf(Mk("?123", 1.5f, 'f'), Mk(",", 1f, 'k'), Mk("emo", 1f, 'f'), Mk("", 4f, 'k'), Mk(".", 1f, 'k'), Mk("ret", 1.5f, 'a'))) { state.onChange(st.copy(bottom = "classic")) }
                }
                ElementRow("Symbol pages", "The punctuation pages behind 123: iPhone-style (123 and #+=) or Android-style (?123 and =\\<).", st.symbols != LayoutElements.DEFAULT.symbols, { state.onChange(st.copy(symbols = LayoutElements.DEFAULT.symbols)) }) {
                    ElementSeg("symbols", listOf("iphone" to "iPhone-style", "android" to "Android-style"), st.symbols) { state.onChange(st.copy(symbols = it)) }
                }
                ElementRow("Return to letters", "After you type on the 123 page, it can switch back to letters by itself: after any key, after a space, or never (you tap ABC).", st.symbolsReturn != LayoutElements.DEFAULT.symbolsReturn, { state.onChange(st.copy(symbolsReturn = LayoutElements.DEFAULT.symbolsReturn)) }) {
                    ElementSeg("symbolsReturn", listOf("any" to "Any key", "space" to "Space", "none" to "Never"), st.symbolsReturn) { state.onChange(st.copy(symbolsReturn = it)) }
                }
                ElementRow("Round keys", "123 and the action key as round pills.", st.pill != LayoutElements.DEFAULT.pill, { state.onChange(st.copy(pill = LayoutElements.DEFAULT.pill)) }) {
                    ElementSeg("pill", listOf("off" to "Off", "on" to "On"), if (st.pill) "on" else "off") { state.onChange(st.copy(pill = it == "on")) }
                }
                ElementRow("Icons", "Shift, delete, return and emoji at Gboard’s larger size, or the iPhone’s smaller one.", st.bigIcons != LayoutElements.DEFAULT.bigIcons, { state.onChange(st.copy(bigIcons = LayoutElements.DEFAULT.bigIcons)) }) {
                    ElementSeg("icons", listOf("small" to "Small", "big" to "Big"), if (st.bigIcons) "big" else "small") { state.onChange(st.copy(bigIcons = it == "big")) }
                }
                ElementRow("Emoji key", if (st.emojiKey == "emoji") "Tap for emoji, hold for your keyboards. A globe switches language instead." else "A globe: holding it does what a tap doesn’t.", st.emojiKey != LayoutElements.DEFAULT.emojiKey, { state.onChange(st.copy(emojiKey = LayoutElements.DEFAULT.emojiKey)) }) {
                    ElementSeg("emojiKey", listOf("emoji" to "Emoji", "globe" to "Globe"), if (st.emojiKey == "emoji") "emoji" else "globe") { state.onChange(st.copy(emojiKey = it)) }
                    if (st.emojiKey != "emoji") {
                        DText("Tap the globe for", style = setText(14f, color = SetColors.onSurfaceVariant), modifier = Modifier.padding(top = 10.dp))
                        ElementSeg("globeTap", listOf("globe" to "Next language", "globeEmoji" to "Emoji"), st.emojiKey) { state.onChange(st.copy(emojiKey = it)) }
                    }
                }
                ElementRow("Key hints", "A symbol or accent in each key’s corner, typed by holding the key.", st.hints != LayoutElements.DEFAULT.hints, { state.onChange(st.copy(hints = LayoutElements.DEFAULT.hints)) }) {
                    ElementSeg("hints", listOf("off" to "Off", "accents" to "Accents", "symbols" to "Whole page"), st.hints) { state.onChange(st.copy(hints = it)) }
                }
                ElementRow("Space-bar label", "Auto shows the language name only when you have more than one.", st.space != LayoutElements.DEFAULT.space, { state.onChange(st.copy(space = LayoutElements.DEFAULT.space)) }) {
                    ElementSeg("space", listOf("auto" to "Auto", "lang" to "Language", "space" to "“space”", "blank" to "Blank"), st.space) { state.onChange(st.copy(space = it)) }
                }
                ElementRow("Action key", "Icons read the same in every language; words say exactly what happens.", st.action != LayoutElements.DEFAULT.action, { state.onChange(st.copy(action = LayoutElements.DEFAULT.action)) }) {
                    ElementSeg("action", listOf("icon" to "Icon", "word" to "Word"), st.action) { state.onChange(st.copy(action = it)) }
                }
                ElementRow("Capital letters on keys", "Whether letters on keys follow shift or always show capitals.", st.caseMode != LayoutElements.DEFAULT.caseMode, { state.onChange(st.copy(caseMode = LayoutElements.DEFAULT.caseMode)) }) {
                    ElementSeg("case", listOf("shift" to "Follows shift", "caps" to "Always capitals"), st.caseMode) { state.onChange(st.copy(caseMode = it)) }
                }
            }
            // settings tree v3: keyboard height (was on the home page)
            state.heightPercent?.let { h ->
                SetGroup("Size") {
                    SetSliderRow(
                        "layout:height", "Keyboard height", "Taller keys are easier to hit; shorter ones leave more room for the app.",
                        h.toFloat(), 100f, 80f..130f, 5f, { v -> "${v.toInt()} %" },
                    ) { v -> state.onHeightPercent(v.toInt()) }
                }
            }
            // :80-83 per-language note
            Row(Modifier.padding(horizontal = 32.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Symbol("translate", 18.sp, SetColors.primary)
                DText(
                    "These choices apply to every language. Languages that need their own (a script without capitals, other digits) will show only what fits them.",
                    style = setText(13f, color = SetColors.onSurfaceVariant), maxLines = 8,
                )
            }
            }
        }
        // :85-90 Try it
        TryItDock(Modifier.align(Alignment.BottomCenter), live = true)
        StatusBarBand()
    }
}

/** The keyboard's row pitch at 100 % height (dp): 57.9, measured on the emulator (Gboard: 57.9). */
private const val ROW_PITCH_DP = 57.9f

/** :47-52 an element: title, sub, and the 44 dp reset disc while it differs from Simple. */
@Composable
private fun ElementRow(title: String, sub: String, changed: Boolean, onReset: () -> Unit, control: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(SetColors.row).padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.heightIn(min = 44.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                DText(title, style = setText(16f))
                DText(sub, style = setText(13f, color = SetColors.onSurfaceVariant), maxLines = 8)
            }
            if (changed) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).background(SetColors.secondaryContainer).clickable(onClick = onReset), contentAlignment = Alignment.Center) {
                    Symbol("restart_alt", 20.sp, SetColors.primary)
                }
            }
        }
        Column(Modifier.padding(end = 8.dp)) { control() } // a Box stacked the two bottom-row cards
    }
}

/** :54-60 an element's segmented choice (13 sp, 16 dp check). */
@Composable
private fun ElementSeg(id: String, options: List<Pair<String, String>>, value: String, onPick: (String) -> Unit) {
    Segmented("layout:$id", options.map { it.second }, options.indexOfFirst { it.first == value }, checkGap = 3) { i -> onPick(options[i].first) }
}

/** :87-89 a mini key in a bottom-row card: label (or icon for emoji / action), width weight, tone. */
private data class Mk(val l: String, val w: Float, val tone: Char)

/** :62-75 a bottom-row choice: a card with the row drawn small and a radio line. */
@Composable
private fun BottomRowCard(selected: Boolean, label: String, keys: List<Mk>, onPick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .cssShadow(listOf(CssShadow(true, 0f, 0f, 0f, if (selected) 2f else 1f, if (selected) SetColors.primary else SetColors.outlineVariant)), shape)
            // the chosen card keeps the card colour with a 2 dp accent outline (the page colour behind it
            // looked like a hole in the page)
            .background(SetColors.row, shape).clip(shape).clickable(onClick = onPick).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (k in keys) {
                val bg = when (k.tone) { 'a' -> SetColors.primary; 'f' -> SetColors.secondaryContainer; else -> SetColors.surfaceContainerHighest }
                val fg = when (k.tone) { 'a' -> Color.White; 'f' -> SetColors.onSecondaryContainer; else -> SetColors.onSurface }
                Box(Modifier.weight(k.w).fillMaxHeight().background(bg, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                    when (k.l) {
                        "emo" -> Symbol("mood", 16.sp, fg)
                        "ret" -> Symbol("send", 16.sp, fg)
                        else -> DText(k.l, style = setText(12f, 500, fg))
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Symbol(if (selected) "radio_button_checked" else "radio_button_unchecked", 18.sp, SetColors.primary, fill = if (selected) 1 else 0)
            DText(label, style = setText(13f, 500))
        }
    }
}


/** A letter layout the Layout page offers: its rows as drawn on the keys (GeneratedLayouts, tools/layouts/gen_layouts.py). */
private class LetterLayout(val id: String, val name: String, val language: String, val rows: List<String>, val note: String? = null, val code: String = "")

private const val TAPS_ONLY = "Swipe typing reads QWERTY only for now, so this layout types by taps; autocorrect and suggestions work as usual."
private const val ENGLISH_ONLY = "Suggestions and autocorrect are English-only for now, so they’re off with this layout; swipe typing too."
private const val NO_DICTIONARY = "No dictionary for this language yet: it types, but suggestions, autocorrect and swipe typing are off."

private val LETTER_LAYOUTS = GeneratedLayouts.all.map { l ->
    LetterLayout(l.id, l.name, l.languageName, l.rows, when (l.note) {
        "taps" -> TAPS_ONLY; "english" -> ENGLISH_ONLY; "nodict" -> NO_DICTIONARY; else -> null
    }, l.language)
}

/** A layout's card: its letter rows as a small keyboard, its name and language; the chosen one outlined and ticked. */
@Composable
private fun LayoutCard(l: LetterLayout, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.clip(shape).background(if (selected) SetColors.secondaryContainer else SetColors.screen)
            .border(if (selected) 2.dp else 1.dp, if (selected) SetColors.primary else SetColors.outlineVariant, shape)
            .clickable(onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // every key as wide as one in the widest row; shorter rows centred, as on the keyboard
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 2.dp
            val widest = l.rows.maxOf { it.length }
            val keyW = (maxWidth - gap * (widest - 1)) / widest
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                l.rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally)) {
                        row.forEach { c ->
                            Box(Modifier.width(keyW).height(18.dp).clip(RoundedCornerShape(3.dp)).background(SetColors.row), contentAlignment = Alignment.Center) {
                                DText(c.toString(), style = setText(9.5f, 500, SetColors.onSurface))
                            }
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                DText(l.name, style = setText(15f, 500, SetColors.onSurface))
                DText(l.language, style = setText(12f, 400, SetColors.onSurfaceVariant))
            }
            if (selected) Symbol("check_circle", 20.sp, SetColors.primary, fill = 1)
        }
    }
}
