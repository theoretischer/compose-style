package dev.theoretischer.style

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/** Zählt die offenen Fenster, damit der Hintergrund weiß, wann er verschwimmt. */
class Backdrop {
    internal var open by mutableIntStateOf(0)
}

private val LocalBackdrop = staticCompositionLocalOf { Backdrop() }

/** Gehört um die ganze App: verschwimmt, solange ein [SoftDialog] offen ist. */
@Composable
fun BlurBehindDialogs(content: @Composable () -> Unit) {
    val backdrop = remember { Backdrop() }
    val radius by animateDpAsState(if (backdrop.open > 0) 16.dp else 0.dp, tween(260))
    CompositionLocalProvider(LocalBackdrop provides backdrop) {
        Box(Modifier.fillMaxSize().blur(radius)) { content() }
    }
}

/** Schließt das Fenster mit Animation und führt danach die Aktion aus. */
fun interface DialogCloser {
    fun close(then: () -> Unit)
}

/** Schwebendes Fenster über abgedunkeltem, verschwommenem Hintergrund. */
@Composable
fun SoftDialog(
    onClose: () -> Unit,
    alignment: Alignment = Alignment.Center,
    maxWidth: Dp = 480.dp,
    fill: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.(DialogCloser) -> Unit,
) {
    val backdrop = LocalBackdrop.current
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }

    DisposableEffect(leaving) {
        if (!leaving) backdrop.open++
        val counted = !leaving
        onDispose { if (counted) backdrop.open-- }
    }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 420f)) }

    val closer = DialogCloser { then ->
        if (!leaving) {
            leaving = true
            scope.launch {
                shown.animateTo(0f, tween(130, easing = FastOutSlowInEasing))
                onClose()
                then()
            }
        }
    }

    Dialog({ closer.close {} }, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { closer.close {} } }.imePadding().padding(20.dp),
            contentAlignment = alignment,
        ) {
            Column(
                Modifier.widthIn(max = maxWidth).fillMaxWidth()
                    .graphicsLayer {
                        val size = 0.92f + 0.08f * shown.value
                        scaleX = size
                        scaleY = size
                        alpha = shown.value.coerceIn(0f, 1f)
                    }
                    .clip(Corners.dialog)
                    .background(fill)
                    // Tippen im Fenster soll es nicht schließen.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content(closer) }
            }
        }
    }
}

/** Fenster mit Titel und zwei gleich breiten Knöpfen; [cross] zeigt oben rechts ein Kreuz. */
@Composable
fun ActionDialog(
    title: String,
    yes: String,
    onClose: () -> Unit,
    onYes: () -> Unit,
    no: String? = "Abbrechen",
    onNo: () -> Unit = {},
    enabled: Boolean = true,
    noEnabled: Boolean = true,
    danger: Boolean = false,
    cross: Boolean = false,
    content: @Composable ColumnScope.(DialogCloser) -> Unit = {},
) = SoftDialog(onClose) { closer ->
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        if (cross) IconTap(Symbols.Close, "Schließen", size = 36.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant) {
            closer.close {}
        }
    }
    Column(
        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content(closer) }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (no != null) PillButton(no, accent = false, Modifier.weight(1f), enabled = noEnabled) { closer.close(onNo) }
        PillButton(yes, accent = true, Modifier.weight(1f), danger, enabled) { closer.close(onYes) }
    }
}

/** Fragt nach einem Namen. */
@Composable
fun NameDialog(
    title: String,
    hint: String,
    onClose: () -> Unit,
    initial: String = "",
    yes: String = "Speichern",
    allowEmpty: Boolean = false,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    val valid = allowEmpty || name.isNotBlank()
    ActionDialog(title, yes, onClose, { onSave(name.trim()) }, enabled = valid) { closer ->
        LaunchedEffect(Unit) { focus.requestFocus() }
        SoftField(
            name, { name = it }, hint, Modifier.focusRequester(focus),
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            actions = KeyboardActions(onDone = { if (valid) closer.close { onSave(name.trim()) } }),
        )
    }
}

/** Rückfrage vor etwas, das sich nicht zurücknehmen lässt. */
@Composable
fun ConfirmDialog(title: String, text: String, yes: String, onClose: () -> Unit, danger: Boolean = true, onYes: () -> Unit) =
    ActionDialog(title, yes, onClose, onYes, danger = danger) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
