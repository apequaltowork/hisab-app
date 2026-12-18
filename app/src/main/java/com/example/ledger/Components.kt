@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToLong

/** Money text that respects the "Hide amounts" setting. */
@Composable
fun rs(paise: Long): String = if (LocalHide.current) "₹•••" else money(paise)

/** Display name in the chosen language ("You" for me). */
@Composable
fun AppData.name(id: Long): String =
    if (id == ME) LocalStr.current.you else (person(id)?.name ?: LocalStr.current.unknown)

/**
 * A money value that rolls from the last value shown to [target] instead of jumping.
 * [key] remembers the last value across screens, so a total changed on another
 * screen still counts up when you come back. Exact value once it settles.
 */
@Composable
fun animatedPaise(target: Long, key: String): Long {
    val reduce = LocalReduceMotion.current
    var last by rememberSaveable(key) { mutableStateOf(target) }
    val anim = remember(key) { Animatable(last.toFloat()) }
    LaunchedEffect(target) {
        if (reduce || last == target) {
            anim.snapTo(target.toFloat())
        } else {
            anim.animateTo(target.toFloat(), tween(650, easing = FastOutSlowInEasing))
        }
        last = target
    }
    return if (anim.isRunning || anim.value != target.toFloat()) anim.value.roundToLong() else target
}

/** Rows fade in and out and slide into place when the list changes. */
@Composable
fun LazyItemScope.itemMotion(): Modifier =
    if (LocalReduceMotion.current) Modifier else Modifier.animateItem()

/** Short date ("5 Mar") with month names in the chosen language. */
@Composable
fun dateText(time: Long): String = shortDate(time, LocalStr.current.tag)

@Composable
fun statusText(balance: Long): String = when {
    balance > 0 -> LocalStr.current.needToPay(rs(balance))
    balance < 0 -> LocalStr.current.willGet(rs(balance))
    else -> LocalStr.current.settled
}

@Composable
fun statusColor(balance: Long): Color = when {
    balance > 0 -> LocalPal.current.pay
    balance < 0 -> LocalPal.current.get
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun Avatar(label: String, size: Dp = 44.dp, square: Boolean = false) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(if (square) RoundedCornerShape(14.dp) else CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp
        )
    }
}

@Composable
fun RowCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val shape = RoundedCornerShape(18.dp)
    val border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
fun SummaryHeader(pay: Long, get: Long) {
    val net = pay - get
    val s = LocalStr.current
    val on = MaterialTheme.colorScheme.onPrimary
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = when {
                    net > 0 -> s.overallOwe
                    net < 0 -> s.overallOwed
                    else -> s.allSettled
                },
                color = on.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(rs(animatedPaise(net, "home-net")), color = on, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(s.iNeedToPay, rs(animatedPaise(pay, "home-pay")), Modifier.weight(1f))
                StatTile(s.iWillGet, rs(animatedPaise(get, "home-get")), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val on = MaterialTheme.colorScheme.onPrimary
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(on.copy(alpha = 0.14f))
            .padding(12.dp)
    ) {
        Text(label, color = on.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
        Text(value, color = on, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SegTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val reduce = LocalReduceMotion.current
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        // The white highlight glides to the selected option.
        val w = maxWidth / options.size
        val x by animateDpAsState(
            targetValue = w * selected,
            animationSpec = if (reduce) snap<androidx.compose.ui.unit.Dp>() else tween<androidx.compose.ui.unit.Dp>(260, easing = FastOutSlowInEasing),
            label = "segTabs"
        )
        Box(
            Modifier
                .offset(x = x)
                .width(w)
                .height(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.surface)
        )
        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, label ->
                val on = i == selected
                Box(
                    Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                        color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SectionToggle(text: String, open: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Icon(
            if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 4.dp, top = 14.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun EmptyText(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun HisabTopBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalStr.current.back) }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
fun TypeCard(title: String, caption: String, selected: Boolean, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) tint.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) tint else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) tint else MaterialTheme.colorScheme.onSurface
            )
            Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AmountField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    big: Boolean = false,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (AMOUNT_RE.matches(it)) onChange(it) },
        label = { Text(label) },
        prefix = { Text("₹ ") },
        singleLine = true,
        readOnly = readOnly,
        textStyle = if (big) MaterialTheme.typography.headlineMedium else LocalTextStyle.current,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), content = content)
    }
}
