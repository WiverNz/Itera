package com.itera.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.itera.app.ui.theme.SkillColors
import com.itera.app.model.Skill
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itera.app.R
import com.itera.app.model.Mastery
import com.itera.app.model.Technique
import com.itera.app.ui.theme.LocalReduceMotion
import com.itera.app.ui.theme.IteraMotion
import androidx.compose.ui.platform.LocalDensity
import com.itera.app.ui.theme.Itera
import com.itera.app.ui.theme.colors

// ---------------------------------------------------------------- layout

/** Standard scrolling screen body: 20dp gutters, vertical rhythm, optional sticky bottom action. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    gap: Dp = 20.dp,
    scroll: Boolean = true,
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize().background(Itera.colors.bg).screenInsets()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
            content = content,
        )
        if (bottom != null) {
            Column(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = bottom,
            )
        }
    }
}

/** Status bar, cutout, navigation bar and keyboard insets for a full-screen page. */
@Composable
fun Modifier.screenInsets(): Modifier = this.windowInsetsPadding(WindowInsets.safeDrawing)

@Composable
fun IteraCard(
    modifier: Modifier = Modifier,
    color: Color = Itera.colors.surface,
    radius: Dp = 24.dp,
    padding: PaddingValues = PaddingValues(20.dp),
    gap: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(radius)).background(color).padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}

@Composable
fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Itera.colors.line))
}

// ---------------------------------------------------------------- text bits

@Composable
fun Eyebrow(text: String, color: Color = Itera.colors.ink2, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier = modifier, style = Itera.type.eyebrow, color = color)
}

@Composable
fun Pill(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(CircleShape).background(container).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Itera.type.caption.copy(fontWeight = FontWeight.SemiBold), color = content, maxLines = 1)
    }
}

// ---------------------------------------------------------------- buttons

/**
 * Action hierarchy (docs/ux/04-design-system.md): [Primary] is the one filled action of a screen or step,
 * [Secondary] a tonal companion (Add, Edit), [Outlined] a lighter alternative, [Ghost] a text action (Skip,
 * Cancel), [Danger] a destructive tonal action. Navigation is a row, never a filled button.
 */
enum class ButtonKind { Primary, Secondary, Outlined, Ghost, Danger }

/** The skill whose accent a technique's own screens use for their actions; null elsewhere (sage primary). */
val LocalActionSkill = androidx.compose.runtime.compositionLocalOf<Skill?> { null }

/** Gives the actions inside [content] the accent of [skill]. */
@Composable
fun SkillActions(skill: Skill, content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(LocalActionSkill provides skill, content = content)
}

private data class ButtonColors(val bg: Color, val fg: Color, val pressed: Color, val border: Color?)

@Composable
private fun buttonColors(kind: ButtonKind, skill: SkillColors?): ButtonColors {
    val c = Itera.colors
    val shade = Color.Black.copy(alpha = if (c.isDark) 0.18f else 0.14f)
    val tint = c.ink.copy(alpha = 0.08f)
    return when (kind) {
        ButtonKind.Primary -> if (skill != null) ButtonColors(skill.accent, skill.onAccent, shade.compositeOver(skill.accent), null)
            else ButtonColors(c.accent, c.onAccent, c.accentPressed, null)
        ButtonKind.Secondary -> (skill?.container ?: c.accentSoft).let { ButtonColors(it, skill?.content ?: c.onAccentSoft, tint.compositeOver(it), null) }
        ButtonKind.Outlined -> (skill?.content ?: c.accent).let { ButtonColors(Color.Transparent, it, tint, it) }
        ButtonKind.Ghost -> ButtonColors(Color.Transparent, c.ink2, tint, null)
        ButtonKind.Danger -> ButtonColors(c.dangerSoft, c.danger, tint.compositeOver(c.dangerSoft), null)
    }
}

@Composable
fun IteraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    skill: SkillColors? = LocalActionSkill.current?.colors(Itera.colors.isDark),
) {
    val c = Itera.colors
    val colors = buttonColors(kind, skill)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val filled = colors.bg != Color.Transparent
    val bg = when {
        !enabled -> if (filled) c.disabledBg else Color.Transparent
        pressed -> colors.pressed
        else -> colors.bg
    }
    val fg = if (enabled) colors.fg else c.disabledFg
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .clip(shape)
            .background(bg)
            .then(if (colors.border != null) Modifier.border(1.5.dp, if (enabled) colors.border else c.disabledBg, shape) else Modifier)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Text(text, style = Itera.type.label, color = fg, textAlign = TextAlign.Center)
    }
}

@Composable
fun CircleIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Itera.colors.surface2)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Itera.colors.ink, modifier = Modifier.size(20.dp))
    }
}

/** Top row of a flow screen: close/back on the left, small title, optional trailing content. */
@Composable
fun TopBar(
    title: String,
    onNavigate: () -> Unit,
    icon: ImageVector = IteraIcons.Close,
    trailing: @Composable () -> Unit = {},
) {
    val label = stringResource(if (icon == IteraIcons.Back) R.string.action_back else R.string.action_close)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        CircleIconButton(icon, label, onNavigate)
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            val style = Itera.type.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            // at the largest sizes a word too long for the slot shrinks rather than split
            Text(title, style = rememberWordFittingStyle(title, style, maxWidth), color = Itera.colors.ink2, textAlign = TextAlign.Center)
        }
        Box(Modifier.widthIn(min = 44.dp), contentAlignment = Alignment.CenterEnd) { trailing() }
    }
}

// ---------------------------------------------------------------- technique token

@Composable
fun TechniqueToken(technique: Technique, size: Dp = 48.dp, radius: Dp = size * 0.26f) {
    val sc = technique.skill.colors(Itera.colors.isDark)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(radius)).background(sc.container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(technique.icon, contentDescription = null, tint = sc.content, modifier = Modifier.size(size / 2))
    }
}

/**
 * Compact navigation row for a technique: skill-tinted icon tile, a name that wraps, an optional supporting line
 * and a quiet chevron. Lists of these replace stacks of filled buttons (milestone 018).
 */
@Composable
fun TechniqueNavRow(
    technique: Technique,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    color: Color = Itera.colors.surface,
) {
    val c = Itera.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TechniqueToken(technique, 40.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Itera.type.body.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
            if (subtitle != null) Text(subtitle, style = Itera.type.bodySmall, color = c.ink2)
        }
        Icon(IteraIcons.Chevron, null, tint = c.ink2, modifier = Modifier.size(18.dp))
    }
}

/** A number with its label underneath, read as one separate statistic. */
@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(Itera.colors.surface2).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, style = Itera.type.headline, color = Itera.colors.ink)
        Text(label, style = Itera.type.caption, color = Itera.colors.ink2)
    }
}

// ---------------------------------------------------------------- chips & segmented

@Composable
fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, singleSelect: Boolean = false) {
    val c = Itera.colors
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .border(BorderStroke(1.5.dp, if (selected) c.accent else c.line), CircleShape)
            .background(if (selected) c.accentSoft else Color.Transparent)
            .then(if (singleSelect) Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick)
                else Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() }))
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selected) Icon(IteraIcons.Check, null, tint = c.onAccentSoft, modifier = Modifier.size(15.dp))
            Text(text, style = Itera.type.bodySmall.copy(fontWeight = FontWeight.Medium), color = if (selected) c.onAccentSoft else c.ink)
        }
    }
}

@Composable
fun <T> Segmented(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val c = Itera.colors
    val container = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface2).padding(4.dp)
    if (LocalDensity.current.fontScale > 1.6f) {
        Column(container, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { (value, label) -> Segment(label, value == selected, { onSelect(value) }, Modifier.fillMaxWidth()) }
        }
    } else {
        Row(container, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { (value, label) -> Segment(label, value == selected, { onSelect(value) }, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Segment(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Itera.colors
    Box(modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp))
        .background(if (selected) c.surface else Color.Transparent)
        .selectable(selected = selected, role = Role.Tab, onClick = onClick).padding(4.dp),
        contentAlignment = Alignment.Center) {
        Text(label, style = Itera.type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) c.ink else c.ink2, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- steps of the day

enum class StepState { Done, Now, Next }

@Composable
fun StepRow(state: StepState, title: String, subtitle: String, accent: Color, onClick: (() -> Unit)? = null, skipped: Boolean = false) {
    val c = Itera.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StepDot(state, accent, skipped = skipped)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = Itera.type.body.copy(fontWeight = FontWeight.SemiBold,
                    textDecoration = if (state == StepState.Done && !skipped) TextDecoration.LineThrough else null),
                color = if (state == StepState.Done) c.ink2 else c.ink,
            )
            Text(subtitle, style = Itera.type.bodySmall, color = c.ink2)
        }
        if (onClick != null) Icon(IteraIcons.Chevron, null, tint = c.ink2, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun StepDot(state: StepState, accent: Color, size: Dp = 28.dp, modifier: Modifier = Modifier, skipped: Boolean = false) {
    val c = Itera.colors
    val reduced = LocalReduceMotion.current
    // Skipped is neutral, never an error: a quiet dash on a neutral disc.
    if (skipped) {
        Box(modifier.size(size).clip(CircleShape).background(c.surface2), contentAlignment = Alignment.Center) {
            Box(Modifier.size(width = size * 0.36f, height = 2.dp).clip(CircleShape).background(c.ink2))
        }
        return
    }
    when (state) {
        StepState.Done -> Box(modifier.size(size).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
            if (reduced) {
                Icon(IteraIcons.Check, null, tint = c.surface, modifier = Modifier.size(size * 0.57f))
            } else {
                var shown by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { shown = true }
                AnimatedVisibility(shown, enter = scaleIn(IteraMotion.pop(false)) + fadeIn()) {
                    Icon(IteraIcons.Check, null, tint = c.surface, modifier = Modifier.size(size * 0.57f))
                }
            }
        }
        StepState.Now -> {
            val pulse = if (reduced) 1f else {
                val transition = rememberInfiniteTransition(label = "pulse")
                val alpha by transition.animateFloat(0.35f, 1f,
                    infiniteRepeatable(tween(IteraMotion.PulseMillis), RepeatMode.Reverse), label = "pulseAlpha")
                alpha
            }
            Box(modifier.size(size).border(2.dp, accent, CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(10.dp).graphicsLayer { alpha = pulse }.clip(CircleShape).background(accent))
            }
        }
        StepState.Next -> Box(modifier.size(size).border(2.dp, c.line, CircleShape))
    }
}

// ---------------------------------------------------------------- mastery ladder

/**
 * The four mastery stages as a compact vertical list, so each localized stage name sits next to its own state:
 * reached stages carry a check in the skill accent, the current one is marked, later ones stay neutral.
 */
@Composable
fun MasteryLadder(level: Mastery?, color: Color, modifier: Modifier = Modifier) {
    val c = Itera.colors
    val reached = level?.ordinal?.plus(1) ?: 0
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Mastery.entries.forEachIndexed { i, m ->
            val done = i < reached
            val current = i == reached - 1
            val fill by animateFloatAsState(if (done) 1f else 0f, animationSpec = IteraMotion.mastery(i, LocalReduceMotion.current), label = "ladder$i")
            Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(22.dp).clip(CircleShape)
                        .background(if (done) color.copy(alpha = fill) else Color.Transparent)
                        .then(if (done) Modifier else Modifier.border(1.5.dp, c.line, CircleShape)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) Icon(IteraIcons.Check, null, tint = c.surface.copy(alpha = fill), modifier = Modifier.size(13.dp))
                }
                Text(
                    stringResource(m.title),
                    style = Itera.type.bodySmall.copy(fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal),
                    color = if (done) c.ink else c.ink2,
                    modifier = Modifier.weight(1f),
                )
                if (current) Text(stringResource(R.string.mastery_current), style = Itera.type.caption.copy(fontWeight = FontWeight.SemiBold), color = color)
            }
        }
    }
}

/** Thin animated progress bar. */
@Composable
fun ProgressBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), animationSpec = IteraMotion.progress(LocalReduceMotion.current), label = "bar")
    Box(
        modifier.fillMaxWidth().height(height).clip(CircleShape).background(Itera.colors.surface2)
            .drawBehind { drawRect(color, size = size.copy(width = size.width * f)) },
    )
}

// ---------------------------------------------------------------- text field

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 2,
    textStyle: TextStyle = Itera.type.userText,
    bordered: Boolean = false,
    // milestone 012: a push-to-talk mic in the field's end padding, with the shared voice panel below
    dictation: Boolean = false,
    // a visible alternative to the keyboard's Done key for fields that add an entry to a list
    onAdd: (() -> Unit)? = null,
) {
    val c = Itera.colors
    var voice by remember { mutableStateOf(VoiceDemoState.Idle) }
    // the added row lands above the field and pushes it under the bottom action while the keyboard is up:
    // once it has moved, scroll it back into view
    val reveal = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    var top by remember { mutableFloatStateOf(0f) }
    val add: (() -> Unit)? = onAdd?.let { added ->
        {
            val from = top
            added()
            scope.launch {
                repeat(30) {
                    withFrameNanos { }
                    if (top != from) {
                        reveal.bringIntoView()
                        return@launch
                    }
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = {
                voice = VoiceDemoState.Idle
                onValueChange(it)
            },
            modifier = modifier
                .fillMaxWidth()
                .bringIntoViewRequester(reveal)
                .onGloballyPositioned { top = it.positionInRoot().y },
            textStyle = textStyle.copy(color = c.ink, fontFamily = Itera.type.userText.fontFamily),
            minLines = minLines,
            keyboardOptions = if (add != null) KeyboardOptions(imeAction = ImeAction.Done) else KeyboardOptions.Default,
            keyboardActions = if (add != null) KeyboardActions(onDone = { if (value.isNotBlank()) add() }) else KeyboardActions.Default,
            cursorBrush = androidx.compose.ui.graphics.SolidColor(c.ink),
            decorationBox = { inner ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surface)
                        .then(if (bordered) Modifier.border(2.dp, c.ink, RoundedCornerShape(16.dp)) else Modifier)
                        .padding(start = 16.dp, end = if (dictation || onAdd != null) 4.dp else 16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(Modifier.weight(1f).padding(vertical = 14.dp)) {
                        if (value.isEmpty()) Text(placeholder, style = textStyle, color = c.ink2)
                        inner()
                    }
                    if (dictation) Box(Modifier.padding(vertical = 2.dp)) { DictationMic(placeholder, voice) { voice = it } }
                    if (add != null) Box(Modifier.padding(vertical = 2.dp)) { FieldAddButton(placeholder, value.isNotBlank(), add) }
                }
            },
        )
        VoicePanel(
            voice,
            command = false,
            onPrimary = { voice = if (voice == VoiceDemoState.Listening) VoiceDemoState.NoSpeech else VoiceDemoState.Listening },
            onCancel = { voice = VoiceDemoState.Idle },
        )
    }
}

/** Round "+" in a field's end padding; filled ink once there is something to add. */
@Composable
fun FieldAddButton(placeholder: String, enabled: Boolean, onClick: () -> Unit) {
    val c = Itera.colors
    val label = stringResource(R.string.field_add_a11y, placeholder)
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) c.accentSoft else c.surface2)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(IteraIcons.Plus, null, tint = if (enabled) c.onAccentSoft else c.ink2, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun SectionTitle(text: String, trailing: String? = null) {
    val trailingStyle = Itera.type.bodySmall.copy(fontWeight = FontWeight.SemiBold)
    val textFit = rememberTextFit(text, Itera.type.label)
    val trailingFit = rememberTextFit(trailing.orEmpty(), trailingStyle)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        // At large text the trailing value moves under the title rather than split the title's words.
        if (trailing != null && maxWidth - trailingFit.full < textFit.longestWord) {
            Column {
                Text(text, style = Itera.type.label, color = Itera.colors.ink)
                Text(trailing, style = trailingStyle, color = Itera.colors.ink2)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(text, style = Itera.type.label, color = Itera.colors.ink, modifier = Modifier.weight(1f))
                if (trailing != null) Text(trailing, style = trailingStyle, color = Itera.colors.ink2)
            }
        }
    }
}

@Composable
fun RowScope.Grow() = androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
