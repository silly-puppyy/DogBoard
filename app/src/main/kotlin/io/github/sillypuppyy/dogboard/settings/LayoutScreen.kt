package io.github.sillypuppyy.dogboard.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import dev.patrickgold.florisboard.app.FlorisPreferenceModel
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.app.LocalNavController
import dev.patrickgold.florisboard.subtypeManager
import io.github.sillypuppyy.dogboard.ime.LanguageLayouts
import dev.patrickgold.jetpref.datastore.model.collectAsState
import io.github.sillypuppyy.dogboard.design.settings.LayoutElements
import io.github.sillypuppyy.dogboard.design.settings.SetLayout
import io.github.sillypuppyy.dogboard.design.settings.SetLayoutState
import kotlinx.coroutines.launch
import dev.patrickgold.florisboard.ime.keyboard3.ImeActions
import dev.patrickgold.florisboard.ime.keyboard3.touch.FnKeyAction
import dev.patrickgold.florisboard.ime.keyboard3.touch.FnKeyArrangement

/** The layout elements as stored (FlorisPreferenceModel.keyboard): numberRow / numberRowLongPress, bottomRow, hintKind, spaceLabel, actionKeyWords, capsLabels. */
object LayoutPrefs {
    fun read(prefs: FlorisPreferenceModel) = LayoutElements(
        numRow = if (prefs.keyboard.numberRow.get()) "on" else if (prefs.keyboard.numberRowLongPress.get()) "hints" else "off",
        bottom = prefs.keyboard.bottomRow.get(),
        hints = prefs.keyboard.hintKind.get(),
        space = prefs.keyboard.spaceLabel.get(),
        action = if (prefs.keyboard.actionKeyWords.get()) "word" else "icon",
        caseMode = if (prefs.keyboard.capsLabels.get()) "caps" else "shift",
        symbols = prefs.keyboard.symbolPages.get(),
        pill = prefs.keyboard.pillKeys.get(),
        bigIcons = prefs.keyboard.bigIcons.get(),
        symbolsReturn = prefs.keyboard.symbolsReturn.get(),
        emojiKey = prefs.keyboard.fnKeyArrangement.get().let { a ->
            if (a.simpleAction.output == ImeActions.SwitchToNextSubtype) "globe"
            else if (a.longPressActions.any { it.output == ImeActions.SwitchToNextSubtype }) "globeEmoji" else "emoji"
        },
    )

    suspend fun write(prefs: FlorisPreferenceModel, e: LayoutElements) {
        prefs.keyboard.numberRow.set(e.numRow == "on")
        prefs.keyboard.numberRowLongPress.set(e.numRow == "hints")
        prefs.keyboard.bottomRow.set(e.bottom)
        prefs.keyboard.hintKind.set(e.hints)
        prefs.keyboard.spaceLabel.set(e.space)
        prefs.keyboard.actionKeyWords.set(e.action == "word")
        prefs.keyboard.capsLabels.set(e.caseMode == "caps")
        prefs.keyboard.symbolPages.set(e.symbols)
        prefs.keyboard.pillKeys.set(e.pill)
        prefs.keyboard.bigIcons.set(e.bigIcons)
        prefs.keyboard.symbolsReturn.set(e.symbolsReturn)
        prefs.keyboard.fnKeyArrangement.set(when (e.emojiKey) {
            "globe" -> FnKeyArrangement(FnKeyAction(ImeActions.SwitchToNextSubtype), listOf(FnKeyAction(ImeActions.ShowMediaPanel), FnKeyAction(ImeActions.ShowSubtypePicker)))
            "globeEmoji" -> FnKeyArrangement(FnKeyAction(ImeActions.ShowMediaPanel), listOf(FnKeyAction(ImeActions.SwitchToNextSubtype), FnKeyAction(ImeActions.ShowSubtypePicker)))
            else -> FnKeyArrangement.Default
        })
    }

    /**
     * The layout elements as set, for the theme previews (Themes, Photo, Gradient, the editor): they draw the keyboard
     * the user has, not the iPhone-style default (user 2026-11-30). Followed as they change.
     */
    @Composable
    fun current(): LayoutElements {
        val prefs by FlorisPreferenceStore
        prefs.keyboard.numberRow.collectAsState().value; prefs.keyboard.numberRowLongPress.collectAsState().value
        prefs.keyboard.bottomRow.collectAsState().value; prefs.keyboard.hintKind.collectAsState().value
        prefs.keyboard.spaceLabel.collectAsState().value; prefs.keyboard.actionKeyWords.collectAsState().value
        prefs.keyboard.capsLabels.collectAsState().value; prefs.keyboard.symbolPages.collectAsState().value
        prefs.keyboard.pillKeys.collectAsState().value; prefs.keyboard.fnKeyArrangement.collectAsState().value
        prefs.keyboard.bigIcons.collectAsState().value
        return read(prefs)
    }

    /** Settings home "Layout style": 0 iPhone-style, 1 Android-style, 2 Custom (any mix). */
    fun presetIndex(e: LayoutElements) = when (e.presetPart()) { LayoutElements.SIMPLE -> 0; LayoutElements.CLASSIC -> 1; else -> 2 }
}

/** Settings › Layout, live (design SetLayout.dc.html): the mix-and-match elements, saved as they change. */
@Composable
fun LayoutScreen() {
    val prefs by FlorisPreferenceStore
    io.github.sillypuppyy.dogboard.design.MaterialYouTheme.Remember() // previews in the default look
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val subtypeManager by LocalContext.current.subtypeManager()
    val subtypes by subtypeManager.subtypesFlow.collectAsState()
    val active by subtypeManager.activeSubtypeFlow.collectAsState()
    val memory by prefs.keyboard.layoutByLanguage.collectAsState()
    // read the stored values through their flows so the page follows every change
    prefs.keyboard.numberRow.collectAsState().value
    prefs.keyboard.numberRowLongPress.collectAsState().value
    prefs.keyboard.bottomRow.collectAsState().value
    prefs.keyboard.hintKind.collectAsState().value
    prefs.keyboard.spaceLabel.collectAsState().value
    prefs.keyboard.actionKeyWords.collectAsState().value
    prefs.keyboard.capsLabels.collectAsState().value
    prefs.keyboard.symbolPages.collectAsState().value
    prefs.keyboard.pillKeys.collectAsState().value
    prefs.keyboard.bigIcons.collectAsState().value
    prefs.keyboard.symbolsReturn.collectAsState().value
    prefs.keyboard.fnKeyArrangement.collectAsState().value
    SetLayout(SetLayoutState(
        elements = LayoutPrefs.read(prefs),
        onChange = { e -> scope.launch { LayoutPrefs.write(prefs, e) } },
        onBack = { navController.popBackStack() },
        onLanguages = { navController.navigate(dev.patrickgold.florisboard.app.Routes.Settings.Localization) },
        layoutId = prefs.keyboard.layoutId.collectAsState().value,
        languages = subtypes.map { it.primaryLocale.language }.ifEmpty { listOf("en") },
        onLayoutId = { id, lang ->
            scope.launch {
                prefs.keyboard.layoutByLanguage.set(LanguageLayouts.remember(prefs.keyboard.layoutByLanguage.get(), lang, id))
                // the live keyboard changes when the layout is for the language in use; an entry added with its own
                // layout (one language, several layouts) keeps the change as its own
                if (active.primaryLocale.language == lang) {
                    prefs.keyboard.layoutId.set(id)
                    if (active.layoutId != null && active.id >= 0) subtypeManager.modifySubtypeWithSameId(active.copy(layoutId = id))
                }
            }
        },
        layoutOf = { lang -> active.layoutId?.takeIf { active.primaryLocale.language == lang } ?: LanguageLayouts.layoutOf(lang, memory) },
        heightPercent = prefs.keyboard.heightPercent.collectAsState().value,
        onHeightPercent = { v -> scope.launch { prefs.keyboard.heightPercent.set(v) } },
    ))
}
