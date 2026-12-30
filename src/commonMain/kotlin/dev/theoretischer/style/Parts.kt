@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
)

package dev.theoretischer.style

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Antippbare Fläche, die beim Drücken leicht nachgibt. */
@Composable
fun Modifier.softClick(
    shape: Shape,
    color: Color = Color.Transparent,
    enabled: Boolean = true,
    label: String? = null,
    give: Float = 0.97f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) give else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clip(shape)
        .background(color)
        .combinedClickable(
            interactionSource = touch,
            indication = ripple(),
            enabled = enabled,
            onClickLabel = label,
            role = Role.Button,
            onLongClick = onLongClick,
            onClick = onClick,
        )
}

/** Symbol ohne Fläche, mit großzügigem Tippbereich. */
@Composable
fun IconTap(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = Box(
    modifier.size(size).softClick(CircleShape, enabled = enabled, give = 0.88f, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Icon(icon, label, Modifier.size(iconSize), if (enabled) tint else tint.copy(alpha = 0.38f)) }

/** Runder Knopf: blau für die Hauptaktion, sonst grau. */
@Composable
fun RoundButton(
    icon: ImageVector,
    label: String,
    accent: Boolean,
    size: Dp = 56.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strong = accent && enabled
    Box(
        Modifier.size(size).softClick(
            CircleShape, if (strong) colors.primary else inputFillColor(), enabled, label, give = 0.9f, onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = if (strong) colors.onPrimary else if (enabled) colors.onSurface else colors.onSurfaceVariant) }
}

@Composable
fun PillButton(
    label: String,
    accent: Boolean,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (fill, text) = when {
        !enabled -> inputFillColor().copy(alpha = 0.5f) to colors.onSurfaceVariant
        danger -> colors.errorContainer to colors.onErrorContainer
        accent -> colors.primary to colors.onPrimary
        else -> inputFillColor() to colors.onSurface
    }
    Text(
        label,
        modifier.softClick(CircleShape, fill, enabled, onClick = onClick).padding(horizontal = 18.dp, vertical = 13.dp),
        color = text,
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Kopf einer Seite: Menü oder Zurück, großer Titel, rechts die Aktion. */
@Composable
fun PageHeader(
    title: String,
    icon: ImageVector? = null,
    iconLabel: String = "",
    onIcon: () -> Unit = {},
    large: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) = Row(
    Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(start = 8.dp, end = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    if (icon != null) IconTap(icon, iconLabel, onClick = onIcon)
    Text(
        title,
        Modifier.weight(1f).padding(horizontal = 8.dp),
        style = if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    actions()
}

/** Kleine blaue Überschrift; mit [count] steht die Anzahl gedämpft dahinter. */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    onClick: (() -> Unit)? = null,
    action: @Composable RowScope.() -> Unit = {},
) = Row(
    modifier.fillMaxWidth().heightIn(min = if (onClick != null) 44.dp else 30.dp)
        .then(if (onClick != null) Modifier.softClick(Corners.tile, onClick = onClick) else Modifier)
        .padding(start = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    val style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp)
    Text(title.uppercase(), style = style, color = MaterialTheme.colorScheme.primary)
    if (count != null) Text(" · $count", style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    action()
}

/** Karte; mehrere Zeilen darin trennt [CardDivider]. */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val fill = MaterialTheme.colorScheme.surface
    Column(
        modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.softClick(Corners.card, fill, give = 0.98f, onLongClick = onLongClick, onClick = onClick)
            else Modifier.clip(Corners.card).background(fill)
        ),
        content = content,
    )
}

@Composable
fun CardDivider() = HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant)

/** Zeile einer Karte: links ein Symbol, Titel mit Erklärung, rechts Pfeil, Schalter oder Knöpfe. */
@Composable
fun CardRow(
    title: String,
    detail: String? = null,
    leading: (@Composable () -> Unit)? = null,
    detailColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    titleColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    titleLines: Int = 2,
    detailLines: Int = 3,
    trailing: @Composable RowScope.() -> Unit = {},
) = Row(
    Modifier.fillMaxWidth()
        .then(if (onClick != null) Modifier.combinedClickable(onClick = onClick) else Modifier)
        .heightIn(min = 60.dp).padding(horizontal = 18.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    leading?.invoke()
    Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor, maxLines = titleLines, overflow = TextOverflow.Ellipsis)
        if (!detail.isNullOrBlank()) Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = detailColor,
            maxLines = detailLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
    trailing()
}

/** Zeile, die auf eine Unterseite führt. */
@Composable
fun LinkRow(title: String, detail: String? = null, icon: ImageVector? = null, onClick: () -> Unit) = CardRow(
    title, detail,
    leading = icon?.let { { Icon(it, null) } },
    onClick = onClick,
    detailLines = 1,
) { Icon(Symbols.ChevronRight, null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant) }

@Composable
fun SwitchRow(title: String, detail: String? = null, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) =
    CardRow(title, detail, onClick = { if (enabled) onChange(!checked) }) { SoftSwitch(checked, enabled, onChange) }

/** Schalter, dessen Knopf in beiden Stellungen gleich groß bleibt. */
@Composable
fun SoftSwitch(checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val move by animateFloatAsState(if (checked) 1f else 0f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow))
    val track by animateColorAsState(if (checked) colors.primary else inputFillColor())
    val knob by animateColorAsState(if (checked) colors.onPrimary else colors.onSurfaceVariant)
    Box(
        Modifier.graphicsLayer { alpha = if (enabled) 1f else 0.4f }
            .size(52.dp, 32.dp).clip(CircleShape).background(track)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(4.dp),
    ) { Box(Modifier.graphicsLayer { translationX = move * 20.dp.toPx() }.size(24.dp).clip(CircleShape).background(knob)) }
}

@Composable
fun SoftSlider(value: Float, onChange: (Float) -> Unit, onDone: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Slider(
        value, onChange,
        onValueChangeFinished = onDone,
        thumb = { Box(Modifier.size(24.dp).clip(CircleShape).background(colors.primary)) },
        track = {
            SliderDefaults.Track(
                it,
                Modifier.height(6.dp),
                colors = SliderDefaults.colors(activeTrackColor = colors.primary, inactiveTrackColor = colors.primaryContainer),
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp,
            )
        },
    )
}

/** Farbiges Quadrat mit Symbol, etwa vor einer Sammlung. */
@Composable
fun IconTile(icon: ImageVector) = Box(
    Modifier.size(48.dp).clip(Corners.tile).background(MaterialTheme.colorScheme.primaryContainer),
    contentAlignment = Alignment.Center,
) { Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }

/** Karte für leere Listen: sagt, was hier stehen wird und wie es dorthin kommt. */
@Composable
fun EmptyCard(icon: ImageVector, title: String, hint: String) = SoftCard {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, null, Modifier.padding(bottom = 8.dp).size(28.dp), MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Text(
            hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SoftField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    lines: Int = 1,
    maxLines: Int = if (lines == 1) 1 else 8,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
    transformation: VisualTransformation = VisualTransformation.None,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) = TextField(
    value, onChange, modifier.fillMaxWidth(),
    label = label?.let { { Text(it) } },
    placeholder = { Text(placeholder) },
    leadingIcon = leading,
    trailingIcon = trailing,
    singleLine = maxLines == 1,
    minLines = lines,
    maxLines = maxLines,
    keyboardOptions = keyboard,
    keyboardActions = actions,
    visualTransformation = transformation,
    colors = filledTextFieldColors(),
    shape = Corners.field,
)

@Composable
fun SoftMenu(open: Boolean, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) = DropdownMenu(
    open, onClose,
    shape = Corners.row,
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    content = content,
)

@Composable
fun SoftMenuItem(label: String, icon: ImageVector, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(label, color = color, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, null, Modifier.size(20.dp), color) },
        onClick = onClick,
    )
}
