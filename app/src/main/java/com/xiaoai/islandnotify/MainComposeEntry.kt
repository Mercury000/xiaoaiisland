package com.xiaoai.islandnotify

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.Locale
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.ColorSpace
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.NumberPickerDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.SelectAll
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.nav.core.NavController
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.transition.NavTransitions

object MainComposeEntry {

    @JvmStatic
    fun install(activity: MainActivity) {
        activity.setContent {
            MainComposeApp(activity = activity)
        }
    }
}

@Composable
private fun <T> kotlinx.coroutines.flow.StateFlow<T>.collectAsStateCompat(): State<T> = collectAsState()

private data class StageCustomState(
    var tplA: String = "",
    var tplB: String = "",
    var tplTicker: String = "",
    var rearLine1: String = "",
    var rearLine2: String = "",
    var rearLine3: String = "",
    var baseTitle: String = "",
    var hintTitle: String = "",
    var hintSubtitle: String = "",
    var hintContent: String = "",
    var hintSubcontent: String = "",
    var baseContent: String = "",
    var baseSubcontent: String = "",
)

private data class TimeoutUiState(
    val islandVals: MutableList<Int> = mutableListOf(-1, -1, -1),
    val islandUnits: MutableList<String> = mutableListOf("m", "m", "m"),
    val notifVals: MutableList<Int> = mutableListOf(-1, -1, -1),
    val notifUnits: MutableList<String> = mutableListOf("m", "m", "m"),
    var notifTriggerStage: Int = 0,
    var notifGlobalDefault: Boolean = true,
)

private data class WakeRule(
    var sec: String,
    var hour: String,
    var minute: String,
)

private data class HolidayDraft(
    var date: String,
    var endDate: String = "",
    var name: String = "",
)

private data class WorkSwapDraft(
    var date: String,
    var name: String = "",
    var followWeek: Int = 1,
    var followWeekday: Int = 1,
)

private data class EditDialogSpec(
    val title: String,
    val initialValue: String,
    val numberOnly: Boolean = false,
    val successToast: String? = "已保存",
    val onConfirm: (String) -> Unit,
)

private const val MAX_MINUTE_VALUE = 9999
private const val RELEASES_URL = "https://github.com/Xposed-Modules-Repo/com.xiaoai.islandnotify/releases"

private sealed interface AppRoute : NavKey {
    data object Home : AppRoute
    data object TestNotify : AppRoute
    data object StatusCustom : AppRoute
    data object ExpandedCustom : AppRoute
    data object RearParamCustom : AppRoute
    data object Timeout : AppRoute
    data object Reminder : AppRoute
    data object Mute : AppRoute
    data object Wakeup : AppRoute
    data object Holiday : AppRoute
    data object About : AppRoute
}

@Composable
private fun RetainedGlassDialog(
    show: Boolean,
    title: String?,
    summary: String? = null,
    backdrop: Backdrop?,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    var mounted by remember { mutableStateOf(show) }
    LaunchedEffect(show) {
        if (show) mounted = true
    }
    if (mounted) {
        GlassDialog(
            show = show,
            title = title,
            summary = summary,
            backdrop = backdrop,
            onDismissRequest = onDismissRequest,
            onDismissFinished = {
                mounted = false
                onDismissFinished()
            },
            content = content,
        )
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun EditValueDialog(spec: EditDialogSpec, onDismissFinished: () -> Unit) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember(spec) { FocusRequester() }
    var input by remember(spec) {
        mutableStateOf(
            TextFieldValue(
                text = spec.initialValue,
                selection = TextRange(spec.initialValue.length),
            ),
        )
    }
    var visible by remember(spec) { mutableStateOf(true) }
    fun dismiss() {
        keyboard?.hide()
        visible = false
    }

    LaunchedEffect(spec, visible) {
        if (visible) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }
    RetainedGlassDialog(
        show = visible,
        title = spec.title,
        backdrop = LocalPageBackdrop.current,
        onDismissRequest = ::dismiss,
        onDismissFinished = onDismissFinished,
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .focusRequester(focusRequester),
            value = input,
            textStyle = MiuixTheme.textStyles.main.copy(
                color = MiuixTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            label = "",
            onValueChange = { input = it },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = ::dismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = {
                    val raw = input.text
                    val text = if (spec.numberOnly) raw.filter(Char::isDigit) else raw
                    spec.onConfirm(text.trim())
                    spec.successToast?.takeIf { it.isNotBlank() }?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    }
                    dismiss()
                },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun PreferenceGroup(
    title: String? = null,
    first: Boolean = false,
    last: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    title?.let {
        SmallTitle(
            text = it,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
    val topPadding = if (title == null && first) 12.dp else if (title == null) 6.dp else 0.dp
    val bottomPadding = if (last) 12.dp else 6.dp
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = bottomPadding),
        content = content,
    )
}

@Composable
private fun Hint(
    text: String,
    activity: MainActivity? = null,
    dismissKey: String? = null,
    modifier: Modifier = Modifier,
) {
    var dismissed by remember(dismissKey) {
        mutableStateOf(dismissKey != null && activity?.uiIsHintDismissed(dismissKey) == true)
    }
    if (dismissed) return
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = text,
                style = MiuixTheme.textStyles.subtitle,
                color = MiuixTheme.colorScheme.onTertiaryContainer,
            )
            if (dismissKey != null && activity != null) {
                IconButton(
                    modifier = Modifier.padding(start = 8.dp),
                    onClick = {
                        dismissed = true
                        activity.uiSetHintDismissed(dismissKey, true)
                    },
                ) {
                    Symbol(
                        modifier = Modifier.size(20.dp),
                        symbol = MiuixIcons.Symbol.Close1,
                        contentDescription = "关闭",
                        tint = MiuixTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceValue(text: String) {
    Text(
        modifier = Modifier.widthIn(max = 130.dp),
        text = text,
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
        textAlign = TextAlign.End,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun ConfirmDialog(
    visible: Boolean = true,
    title: String?,
    message: String? = null,
    cancelable: Boolean = true,
    negativeText: String = "取消",
    positiveText: String = "确定",
    onDismissRequest: () -> Unit,
    onNegativeButton: () -> Unit,
    onPositiveButton: () -> Unit,
) {
    RetainedGlassDialog(
        show = visible,
        title = title,
        summary = message,
        backdrop = LocalPageBackdrop.current,
        onDismissRequest = {
            if (cancelable) onDismissRequest()
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onNegativeButton,
            ) {
                Text(negativeText, style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = onPositiveButton,
            ) {
                Text(positiveText, style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun MainComposeApp(
    activity: MainActivity,
) {
    val aboutState = remember { AboutComposeState() }
    val themeController = remember(aboutState.monetEnabled) {
        ThemeController(
            colorSchemeMode = if (aboutState.monetEnabled) {
                ColorSchemeMode.MonetSystem
            } else {
                ColorSchemeMode.System
            },
        )
    }
    val refreshTick by ComposeRefreshBus.tick.collectAsStateCompat()
    val settingsState = remember { SettingsComposeState() }
    val holidayState = remember { HolidayComposeState() }

    LaunchedEffect(refreshTick) {
        activity.uiSyncFrameworkServiceState()
        settingsState.loadFrom(activity)
        holidayState.loadFrom(activity)
        aboutState.loadFrom(activity)
    }

    MiuixTheme(controller = themeController) {
        val navController = remember {
            NavController(navBackStackOf(AppRoute.Home))
        }
        Scaffold(contentWindowInsets = WindowInsets(0)) {
            NavDisplay(
                navController = navController,
                transition = NavTransitions.MiuixDefault,
            ) {
                entry<AppRoute.Home> {
                    RouteScaffold(
                        title = "课程表超级岛",
                        canBack = false,
                        onBack = {},
                    ) { pageModifier, pagePadding ->
                        HomeEntryPage(
                            modifier = pageModifier,
                            pagePadding = pagePadding,
                            state = settingsState,
                            onOpen = { route -> navController.push(route) },
                            onResetConfirmed = {
                                val count = activity.uiResetAllConfigToDefaults()
                                Toast.makeText(activity, "已恢复默认配置：$count 项", Toast.LENGTH_SHORT).show()
                                activity.requestComposeRefresh()
                            },
                            onExportConfig = { activity.uiExportAllConfig() },
                            onImportConfig = { activity.uiImportAllConfig() },
                        )
                    }
                }
                entry<AppRoute.TestNotify> {
                    RouteScaffold("测试通知", true, { navController.pop() }) { pageModifier, pagePadding ->
                        SingleCardPage(modifier = pageModifier, pagePadding = pagePadding) {
                            TestNotifyCard(activity = activity, state = settingsState)
                        }
                    }
                }
                entry<AppRoute.StatusCustom> {
                    RouteScaffold("状态栏岛自定义", true, { navController.pop() }) { pageModifier, pagePadding ->
                        StatusCustomPage(activity, settingsState, pageModifier, pagePadding)
                    }
                }
                entry<AppRoute.ExpandedCustom> {
                    RouteScaffold("展开态自定义", true, { navController.pop() }) { pageModifier, pagePadding ->
                        ExpandedCustomPage(activity, settingsState, pageModifier, pagePadding)
                    }
                }
                entry<AppRoute.RearParamCustom> {
                    RouteScaffold("背屏参数设置", true, { navController.pop() }) { pageModifier, pagePadding ->
                        RearParamCustomPage(activity, settingsState, pageModifier, pagePadding)
                    }
                }
                entry<AppRoute.Timeout> {
                    RouteScaffold("消失时间", true, { navController.pop() }) { pageModifier, pagePadding ->
                        SingleCardPage(modifier = pageModifier, pagePadding = pagePadding) {
                            TimeoutCard(activity = activity, state = settingsState)
                        }
                    }
                }
                entry<AppRoute.Reminder> {
                    RouteScaffold("课前提醒", true, { navController.pop() }) { pageModifier, pagePadding ->
                        SingleCardPage(modifier = pageModifier, pagePadding = pagePadding) {
                            ReminderCard(activity = activity, state = settingsState)
                        }
                    }
                }
                entry<AppRoute.Mute> {
                    RouteScaffold("上课免打扰", true, { navController.pop() }) { pageModifier, pagePadding ->
                        SingleCardPage(modifier = pageModifier, pagePadding = pagePadding) {
                            MuteCard(activity = activity, state = settingsState)
                        }
                    }
                }
                entry<AppRoute.Wakeup> {
                    RouteScaffold("自动叫醒", true, { navController.pop() }) { pageModifier, pagePadding ->
                        SingleCardPage(modifier = pageModifier, pagePadding = pagePadding) {
                            WakeupCard(activity = activity, state = settingsState)
                        }
                    }
                }
                entry<AppRoute.Holiday> {
                    RouteScaffold("假期/调休", true, { navController.pop() }) { pageModifier, pagePadding ->
                        HolidayTab(activity, holidayState, pageModifier, pagePadding)
                    }
                }
                entry<AppRoute.About> {
                    RouteScaffold("关于", true, { navController.pop() }) { pageModifier, pagePadding ->
                        AboutTab(activity, aboutState, pageModifier, pagePadding)
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteScaffold(
    title: String,
    canBack: Boolean,
    onBack: () -> Unit,
    content: @Composable (Modifier, PaddingValues) -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    val selection = remember { PageSelectionState() }
    CompositionLocalProvider(
        LocalPageBackdrop provides backdrop,
        LocalPageSelection provides selection,
    ) {
        BackHandler(enabled = selection.active) {
            selection.onCancel?.invoke()
        }
        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                GlassTopAppBar(
                    title = if (selection.active) "已选择 ${selection.count} 项" else title,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    defaultWindowInsetsPadding = false,
                    navigationIcon = {
                        AnimatedContent(
                            targetState = selection.active,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                            },
                            label = "selectionNavigation",
                        ) { selecting ->
                            if (selecting) {
                                GlassIconButton(onClick = { selection.onCancel?.invoke() }) {
                                    Symbol(
                                        modifier = Modifier.size(28.dp),
                                        symbol = MiuixIcons.Symbol.Close1,
                                        contentDescription = "取消选择",
                                        tint = MiuixTheme.colorScheme.onSurfaceSecondary,
                                    )
                                }
                            } else if (canBack) {
                                GlassIconButton(onClick = onBack) {
                                    Symbol(
                                        modifier = Modifier.size(28.dp),
                                        symbol = MiuixIcons.Symbol.ChevronBackward,
                                        contentDescription = "Back",
                                        tint = MiuixTheme.colorScheme.onSurfaceSecondary,
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        AnimatedContent(
                            targetState = selection.active,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                            },
                            label = "selectionActions",
                        ) { selecting ->
                            if (selecting) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GlassIconButton(onClick = { selection.onSelectAll?.invoke() }) {
                                        Symbol(
                                            modifier = Modifier.size(28.dp),
                                            symbol = MiuixIcons.Symbol.SelectAll,
                                            contentDescription = "全选",
                                            tint = MiuixTheme.colorScheme.onSurfaceSecondary,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    GlassIconButton(onClick = { selection.onDelete?.invoke() }) {
                                        Symbol(
                                            modifier = Modifier.size(28.dp),
                                            symbol = MiuixIcons.Symbol.Delete,
                                            contentDescription = "删除",
                                            tint = MiuixTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
            },
            contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Vertical),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .layerBackdrop(backdrop),
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {}
                content(
                    Modifier.fillMaxSize(),
                    innerPadding,
                )
            }
        }
    }
}

@Stable
private class PageSelectionState {
    var active by mutableStateOf(false)
    var count by mutableIntStateOf(0)
    var onSelectAll: (() -> Unit)? = null
    var onDelete: (() -> Unit)? = null
    var onCancel: (() -> Unit)? = null

    fun reset() {
        active = false
        count = 0
        onSelectAll = null
        onDelete = null
        onCancel = null
    }
}

private val LocalPageSelection = compositionLocalOf<PageSelectionState?> { null }

@Composable
private fun BindPageSelection(
    active: Boolean,
    count: Int,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    val selection = LocalPageSelection.current ?: return
    val currentSelectAll by rememberUpdatedState(onSelectAll)
    val currentDelete by rememberUpdatedState(onDelete)
    val currentCancel by rememberUpdatedState(onCancel)
    SideEffect {
        selection.active = active
        selection.count = count
        selection.onSelectAll = { currentSelectAll() }
        selection.onDelete = { currentDelete() }
        selection.onCancel = { currentCancel() }
    }
    DisposableEffect(selection) {
        onDispose { selection.reset() }
    }
}

@Stable
private class IndexSelectionState {
    var active by mutableStateOf(false)
        private set
    val indices = mutableStateListOf<Int>()

    fun enter(index: Int) {
        indices.clear()
        indices.add(index)
        active = true
    }

    fun toggle(index: Int) {
        if (!active) return
        if (!indices.remove(index)) indices.add(index)
        if (indices.isEmpty()) active = false
    }

    fun selectAll(count: Int) {
        indices.clear()
        if (count > 0) {
            indices.addAll(0 until count)
            active = true
        }
    }

    fun clear() {
        active = false
        indices.clear()
    }

    fun contains(index: Int): Boolean = index in indices
}

@Composable
private fun SelectablePreference(
    title: String,
    summary: String? = null,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = if (selecting) Role.Checkbox else Role.Button,
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            ),
    ) {
        AnimatedContent(
            targetState = selecting,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "selectablePreference",
        ) { isSelecting ->
            if (isSelecting) {
                CheckboxPreference(
                    title = title,
                    summary = summary,
                    checked = selected,
                    onCheckedChange = null,
                    checkboxLocation = CheckboxLocation.End,
                )
            } else {
                ArrowPreference(
                    title = title,
                    summary = summary,
                    onClick = null,
                )
            }
        }
    }
}

private val LocalPageBackdrop = compositionLocalOf<Backdrop?> { null }

private fun withExtraPadding(
    base: PaddingValues,
    horizontal: androidx.compose.ui.unit.Dp = 0.dp,
    vertical: androidx.compose.ui.unit.Dp = 0.dp,
): PaddingValues {
    return PaddingValues(
        start = base.calculateLeftPadding(LayoutDirection.Ltr) + horizontal,
        top = base.calculateTopPadding() + vertical,
        end = base.calculateRightPadding(LayoutDirection.Ltr) + horizontal,
        bottom = base.calculateBottomPadding() + vertical,
    )
}

private class SettingsComposeState {
    var frameworkActive by mutableStateOf(false)
    var frameworkDesc by mutableStateOf("")
    var courseName by mutableStateOf("高等数学")
    var classroom by mutableStateOf("教科A-101")
    val stageStates = mutableStateListOf(StageCustomState(), StageCustomState(), StageCustomState())
    var iconAEnabled by mutableStateOf(true)
    var statusTextCustomColorArgb by mutableIntStateOf(0xFFFFFFFF.toInt())
    var outEffectStatusEnabled by mutableStateOf(true)
    var outEffectExpandEnabled by mutableStateOf(true)
    var outEffectStatusCustomColorEnabled by mutableStateOf(false)
    var outEffectStatusCustomColorArgb by mutableIntStateOf(0xFFFFFFFF.toInt())
    var outEffectExpandCustomColorEnabled by mutableStateOf(false)
    var outEffectExpandCustomColorArgb by mutableIntStateOf(0xFFFFFFFF.toInt())
    var timeoutState by mutableStateOf(TimeoutUiState())
    var courseDataSource by mutableStateOf("xiaoai")
    var reminderMinutes by mutableStateOf("15")
    var calibration by mutableStateOf(CourseTimeCalibration.NONE)
    var repostEnabled by mutableStateOf(true)
    var muteEnabled by mutableStateOf(false)
    var muteMinsBefore by mutableStateOf("0")
    var unmuteEnabled by mutableStateOf(false)
    var unmuteMinsAfter by mutableStateOf("0")
    var dndEnabled by mutableStateOf(false)
    var dndMinsBefore by mutableStateOf("0")
    var undndEnabled by mutableStateOf(false)
    var undndMinsAfter by mutableStateOf("0")
    var islandButtonMode by mutableIntStateOf(0)
    var wakeupMorningEnabled by mutableStateOf(false)
    var wakeupAlarmVibrateEnabled by mutableStateOf(ConfigDefaults.WAKEUP_ALARM_VIBRATE)
    var wakeupMorningLastSec by mutableStateOf("4")
    val wakeupMorningRules = mutableStateListOf<WakeRule>()
    var wakeupAfternoonEnabled by mutableStateOf(false)
    var wakeupAfternoonFirstSec by mutableStateOf("5")
    val wakeupAfternoonRules = mutableStateListOf<WakeRule>()

    fun loadFrom(activity: MainActivity) {
        frameworkActive = activity.uiFrameworkActive()
        frameworkDesc = activity.uiFrameworkDesc()
        val prefs = activity.uiConfigPrefs()
        val suffixes = ConfigDefaults.STAGE_SUFFIXES
        for (i in suffixes.indices) {
            val suffix = suffixes[i]
            val prev = stageStates[i]
            stageStates[i] = prev.copy(
                tplA = PrefsAccess.readStagedTemplate(prefs, "tpl_a", suffix, ""),
                tplB = PrefsAccess.readStagedTemplate(prefs, "tpl_b", suffix, ""),
                tplTicker = PrefsAccess.readStagedTemplate(prefs, "tpl_ticker", suffix, ""),
                rearLine1 = PrefsAccess.readStagedTemplate(
                    prefs, ConfigDefaults.KEY_REAR_LINE1, suffix, ""),
                rearLine2 = PrefsAccess.readStagedTemplate(
                    prefs, ConfigDefaults.KEY_REAR_LINE2, suffix, ""),
                rearLine3 = PrefsAccess.readStagedTemplate(
                    prefs, ConfigDefaults.KEY_REAR_LINE3, suffix, ""),
                baseTitle = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[0],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 0, ""),
                ),
                hintTitle = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[1],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 1, ""),
                ),
                hintSubtitle = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[2],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 2, ""),
                ),
                hintContent = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[3],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 3, ""),
                ),
                hintSubcontent = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[4],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 4, ""),
                ),
                baseContent = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[5],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 5, ""),
                ),
                baseSubcontent = PrefsAccess.readStagedString(
                    prefs,
                    ConfigDefaults.EXPANDED_TPL_KEYS[6],
                    suffix,
                    ConfigDefaults.expandedTemplateDefault(i, 6, ""),
                ),
            )
        }
        iconAEnabled = PrefsAccess.readConfigBool(prefs, "icon_a", true)
        statusTextCustomColorArgb = PrefsAccess.readConfigInt(
            prefs,
            "status_text_highlight_custom_color_argb",
            0xFFFFFFFF.toInt(),
        )
        val legacyOutEffectEnabled = PrefsAccess.readConfigBool(prefs, "out_effect_enabled", true)
        val legacyOutEffectExists = prefs.contains("out_effect_enabled")
        val statusEffectDefault = if (legacyOutEffectExists) legacyOutEffectEnabled else false
        val expandEffectDefault = if (legacyOutEffectExists) legacyOutEffectEnabled else true
        outEffectStatusEnabled = PrefsAccess.readConfigBool(
            prefs,
            "out_effect_status_enabled",
            statusEffectDefault,
        )
        outEffectExpandEnabled = PrefsAccess.readConfigBool(
            prefs,
            "out_effect_expand_enabled",
            expandEffectDefault,
        )
        outEffectStatusCustomColorEnabled = PrefsAccess.readConfigBool(
            prefs,
            "out_effect_status_custom_color_enabled",
            false,
        )
        outEffectStatusCustomColorArgb = PrefsAccess.readConfigInt(
            prefs,
            "out_effect_status_custom_color_argb",
            0xFFFFFFFF.toInt(),
        )
        outEffectExpandCustomColorEnabled = PrefsAccess.readConfigBool(
            prefs,
            "out_effect_expand_custom_color_enabled",
            false,
        )
        outEffectExpandCustomColorArgb = PrefsAccess.readConfigInt(
            prefs,
            "out_effect_expand_custom_color_argb",
            0xFFFFFFFF.toInt(),
        )
        timeoutState = readTimeoutState(prefs)
        courseDataSource = PrefsAccess.readConfigString(prefs, "course_data_source", "xiaoai")
        reminderMinutes = PrefsAccess.readConfigInt(prefs, "reminder_minutes_before", 15).toString()
        calibration = CourseTimeCalibration.read(prefs)
        repostEnabled = PrefsAccess.readConfigBool(prefs, "repost_enabled", true)
        muteEnabled = PrefsAccess.readConfigBool(prefs, "mute_enabled", false)
        muteMinsBefore = PrefsAccess.readConfigInt(prefs, "mute_mins_before", 0).toString()
        unmuteEnabled = PrefsAccess.readConfigBool(prefs, "unmute_enabled", false)
        unmuteMinsAfter = PrefsAccess.readConfigInt(prefs, "unmute_mins_after", 0).toString()
        dndEnabled = PrefsAccess.readConfigBool(prefs, "dnd_enabled", false)
        dndMinsBefore = PrefsAccess.readConfigInt(prefs, "dnd_mins_before", 0).toString()
        undndEnabled = PrefsAccess.readConfigBool(prefs, "undnd_enabled", false)
        undndMinsAfter = PrefsAccess.readConfigInt(prefs, "undnd_mins_after", 0).toString()
        islandButtonMode = PrefsAccess.readConfigInt(prefs, "island_button_mode", 0)
        wakeupMorningEnabled = PrefsAccess.readConfigBool(prefs, "wakeup_morning_enabled", false)
        wakeupAlarmVibrateEnabled = PrefsAccess.readConfigBool(
            prefs,
            "wakeup_alarm_vibrate",
            ConfigDefaults.WAKEUP_ALARM_VIBRATE,
        )
        wakeupMorningLastSec =
            PrefsAccess.readConfigInt(prefs, "wakeup_morning_last_sec", 4).toString()
        wakeupAfternoonEnabled = PrefsAccess.readConfigBool(prefs, "wakeup_afternoon_enabled", false)
        wakeupAfternoonFirstSec =
            PrefsAccess.readConfigInt(prefs, "wakeup_afternoon_first_sec", 5).toString()
        wakeupMorningRules.clear()
        wakeupMorningRules.addAll(parseWakeRules(PrefsAccess.readConfigString(
            prefs,
            "wakeup_morning_rules_json",
            ConfigDefaults.WAKEUP_MORNING_RULES_JSON,
        )))
        wakeupAfternoonRules.clear()
        wakeupAfternoonRules.addAll(parseWakeRules(PrefsAccess.readConfigString(
            prefs,
            "wakeup_afternoon_rules_json",
            ConfigDefaults.WAKEUP_AFTERNOON_RULES_JSON,
        )))
    }
}

private class HolidayComposeState {
    var year by mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR))
    val holidayEntries = mutableStateListOf<HolidayManager.HolidayEntry>()
    val workswapEntries = mutableStateListOf<HolidayManager.HolidayEntry>()

    fun loadFrom(activity: MainActivity) {
        val all = HolidayManager.loadEntries(activity, year)
        holidayEntries.clear()
        workswapEntries.clear()
        all.forEach {
            if (it.type == HolidayManager.TYPE_HOLIDAY) holidayEntries += it else workswapEntries += it
        }
    }
}

private class AboutComposeState {
    var version by mutableStateOf("未知版本")
    var hideIcon by mutableStateOf(false)
    var monetEnabled by mutableStateOf(false)
    var predictiveBackEnabled by mutableStateOf(true)

    fun loadFrom(activity: MainActivity) {
        version = activity.uiReadAppVersionName()
        hideIcon = activity.uiIsHideIconEnabled()
        monetEnabled = activity.uiIsMonetEnabled()
        predictiveBackEnabled = activity.uiIsPredictiveBackEnabled()
    }
}

@Composable
private fun SingleCardPage(
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = withExtraPadding(pagePadding, horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item { content() }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun HomeEntryPage(
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
    state: SettingsComposeState,
    onOpen: (AppRoute) -> Unit,
    onResetConfirmed: () -> Unit,
    onExportConfig: () -> Unit,
    onImportConfig: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showConfigTransferDialog by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = modifier,
        contentPadding = withExtraPadding(pagePadding, horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            StatusCardView(
                active = state.frameworkActive,
                frameworkDesc = state.frameworkDesc,
            )
        }
        item {
            PreferenceGroup(first = true) {
                ArrowPreference(
                    title = "测试通知",
                    summary = "发送一条测试通知以测试显示效果",
                    onClick = { onOpen(AppRoute.TestNotify) },
                )
            }
        }
        item {
            PreferenceGroup {
                ArrowPreference(
                    title = "状态栏岛自定义",
                    summary = "按上课前/中/后三个阶段配置状态栏岛与息屏展示",
                    onClick = { onOpen(AppRoute.StatusCustom) },
                )
                ArrowPreference(
                    title = "展开态自定义",
                    summary = "按上课前/中/后三个阶段配置展开态全部文本模板",
                    onClick = { onOpen(AppRoute.ExpandedCustom) },
                )
                ArrowPreference(
                    title = "背屏参数设置",
                    summary = "自定义背屏课程卡片的上方小字、主标题和下方信息",
                    onClick = { onOpen(AppRoute.RearParamCustom) },
                )
                ArrowPreference(
                    title = "消失时间",
                    summary = "分别管理岛消息与通知消息的消失时间和阶段触发",
                    onClick = { onOpen(AppRoute.Timeout) },
                )
                ArrowPreference(
                    title = "课前提醒",
                    summary = "配置课程数据源、提前提醒、补发和时间校准",
                    onClick = { onOpen(AppRoute.Reminder) },
                )
                ArrowPreference(
                    title = "上课免打扰",
                    summary = "自动化静音或勿扰",
                    onClick = { onOpen(AppRoute.Mute) },
                )
                ArrowPreference(
                    title = "自动叫醒",
                    summary = "根据上午下午首节课程自动设定一定时间的闹钟",
                    onClick = { onOpen(AppRoute.Wakeup) },
                )
            }
        }
        item {
            PreferenceGroup(last = true) {
                ArrowPreference(
                    title = "全局恢复默认",
                    summary = "恢复模块默认配置",
                    onClick = { showResetDialog = true },
                )
                ArrowPreference(
                    title = "导入/导出配置",
                    summary = "导入或导出全部自定义配置",
                    onClick = { showConfigTransferDialog = true },
                )
                ArrowPreference(
                    title = "假期/调休",
                    summary = "管理节假日与调休",
                    onClick = { onOpen(AppRoute.Holiday) },
                )
                ArrowPreference(
                    title = "关于",
                    summary = "查看版本、作者信息及模块本体设置",
                    onClick = { onOpen(AppRoute.About) },
                )
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    ConfirmDialog(
        visible = showResetDialog,
        title = "恢复默认",
        message = "将清空所有配置并恢复默认值，是否继续？",
        cancelable = true,
        negativeText = "取消",
        positiveText = "清空",
        onDismissRequest = { showResetDialog = false },
        onNegativeButton = { showResetDialog = false },
        onPositiveButton = {
            showResetDialog = false
            onResetConfirmed()
        },
    )

    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = showConfigTransferDialog,
        title = "导入/导出配置",
        onDismissRequest = { showConfigTransferDialog = false },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    showConfigTransferDialog = false
                    onImportConfig()
                },
            ) {
                Text("导入", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = {
                    showConfigTransferDialog = false
                    onExportConfig()
                },
            ) {
                Text("导出", style = MiuixTheme.textStyles.button)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        GlassDialogButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { showConfigTransferDialog = false },
        ) {
            Text("取消", style = MiuixTheme.textStyles.button)
        }
    }
}

@Composable
private fun StatusCustomPage(
    activity: MainActivity,
    state: SettingsComposeState,
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
) {
    var editDialog by remember { mutableStateOf<EditDialogSpec?>(null) }
    var showGlowColorDialog by remember { mutableStateOf(false) }
    var showTextColorDialog by remember { mutableStateOf(false) }
    val stageLabels = remember { listOf("上课前", "上课中", "下课后") }

    fun persistStatusConfig() {
        alignExpandedTimerWithStatus(state.stageStates)
        val editor = activity.uiEditConfigPrefs()
        ConfigDefaults.STAGE_SUFFIXES.forEachIndexed { idx, suffix ->
            val stageItem = state.stageStates[idx]
            editor.putString("tpl_a$suffix", stageItem.tplA.trim())
            editor.putString("tpl_b$suffix", stageItem.tplB.trim())
            editor.putString("tpl_ticker$suffix", stageItem.tplTicker.trim())
            editor.putString("tpl_hint_title$suffix", stageItem.hintTitle.trim())
            editor.putString("tpl_hint_subtitle$suffix", stageItem.hintSubtitle.trim())
        }
        editor.putBoolean("icon_a", state.iconAEnabled)
        editor.putInt("status_text_highlight_custom_color_argb", state.statusTextCustomColorArgb)
        editor.putBoolean("out_effect_status_enabled", state.outEffectStatusEnabled)
        editor.putBoolean(
            "out_effect_status_custom_color_enabled",
            state.outEffectStatusCustomColorEnabled,
        )
        editor.putInt(
            "out_effect_status_custom_color_argb",
            state.outEffectStatusCustomColorArgb,
        )
        editor.apply()
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = withExtraPadding(pagePadding, horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Hint(
                text = "可用变量：{课名} {开始} {结束} {教室} {节次} {教师} {倒计时} {正计时}",
            )
        }
        item {
            Hint(
                activity = activity,
                dismissKey = "hint_status_custom_timer_rule",
                text = "状态栏岛仅岛B支持计时变量，计时变量需放在开头，可在后面拼接文本；上课前不支持{正计时}，下课后不支持{倒计时}。",
            )
        }
        item {
            Hint(
                activity = activity,
                dismissKey = "hint_status_custom_conflict",
                text = "保存时会做同阶段计时冲突校验：保存状态栏岛时会将展开态主要小文本1/2对齐到状态栏岛B；保存展开态时会将状态栏岛B对齐到展开态。同阶段展开态与状态栏岛B只能保留一种计时类型（正计时或倒计时）。",
            )
        }
        items(stageLabels.indices.toList()) { i ->
            val stage = state.stageStates[i]
            val label = stageLabels[i]
            Column(modifier = Modifier.fillMaxWidth()) {
                PreferenceGroup(
                    title = label,
                    first = i == 0,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ArrowPreference(
                            title = "岛A（左侧文字）",
                            endActions = { PreferenceValue(stage.tplA.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$label - 岛A（左侧文字）",
                                    initialValue = stage.tplA,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(tplA = it)
                                        persistStatusConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "岛B（右侧文字）",
                            endActions = { PreferenceValue(stage.tplB.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$label - 岛B（右侧文字）",
                                    initialValue = stage.tplB,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(tplB = it)
                                        persistStatusConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "息屏显示",
                            endActions = { PreferenceValue(stage.tplTicker.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$label - 息屏显示",
                                    initialValue = stage.tplTicker,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(tplTicker = it)
                                        persistStatusConfig()
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }
        item {
            PreferenceGroup(last = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SwitchPreference(
                        title = "岛A显示图标",
                        checked = state.iconAEnabled,
                        onCheckedChange = {
                            state.iconAEnabled = it
                            persistStatusConfig()
                        },
                    )
                    GlowColorValuePreference(
                        title = "文本颜色",
                        argb = state.statusTextCustomColorArgb,
                        onClick = { showTextColorDialog = true },
                    )
                    SwitchPreference(
                        title = "发光效果",
                        checked = state.outEffectStatusEnabled,
                        onCheckedChange = {
                            state.outEffectStatusEnabled = it
                            persistStatusConfig()
                        },
                    )
                    if (state.outEffectStatusEnabled) {
                        SwitchPreference(
                            title = "发光自定义颜色",
                            checked = state.outEffectStatusCustomColorEnabled,
                            onCheckedChange = {
                                state.outEffectStatusCustomColorEnabled = it
                                persistStatusConfig()
                            },
                        )
                        if (state.outEffectStatusCustomColorEnabled) {
                            GlowColorValuePreference(
                                title = "发光颜色",
                                argb = state.outEffectStatusCustomColorArgb,
                                onClick = { showGlowColorDialog = true },
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    editDialog?.let { spec ->
        EditValueDialog(spec = spec, onDismissFinished = { editDialog = null })
    }
    GlowColorPickerDialog(
        title = "选择发光颜色",
        show = showGlowColorDialog,
        initialArgb = state.outEffectStatusCustomColorArgb,
        onDismiss = { showGlowColorDialog = false },
        onConfirm = { argb ->
            state.outEffectStatusCustomColorArgb = argb
            persistStatusConfig()
            showGlowColorDialog = false
        },
    )
    GlowColorPickerDialog(
        title = "选择文本颜色",
        show = showTextColorDialog,
        initialArgb = state.statusTextCustomColorArgb,
        onDismiss = { showTextColorDialog = false },
        onConfirm = { argb ->
            state.statusTextCustomColorArgb = argb
            persistStatusConfig()
            showTextColorDialog = false
        },
    )
}

@Composable
private fun RearParamCustomPage(
    activity: MainActivity,
    state: SettingsComposeState,
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
) {
    var editDialog by remember { mutableStateOf<EditDialogSpec?>(null) }
    val stageLabels = remember { listOf("上课前", "上课中", "下课后") }
    val rearParamSupported = remember { ConfigDefaults.isRearParamSupported() }

    fun persistRearParamConfig() {
        val editor = activity.uiEditConfigPrefs()
        ConfigDefaults.STAGE_SUFFIXES.forEachIndexed { index, suffix ->
            val stage = state.stageStates[index]
            editor.putString(
                ConfigDefaults.KEY_REAR_LINE1 + suffix,
                stage.rearLine1.trim(),
            )
            editor.putString(
                ConfigDefaults.KEY_REAR_LINE2 + suffix,
                stage.rearLine2.trim(),
            )
            editor.putString(
                ConfigDefaults.KEY_REAR_LINE3 + suffix,
                stage.rearLine3.trim(),
            )
        }
        editor.apply()
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = withExtraPadding(pagePadding, horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Hint(
                text = "当前机型：${Build.MODEL.ifBlank { "未知" }}\n" +
                        "背屏支持：${if (rearParamSupported) "支持" else "不支持"}",
            )
        }
        item {
            Hint(
                text = "可用变量：{课名} {开始} {结束} {教室} {节次} {教师} {倒计时} {正计时}",
            )
        }
        item {
            Hint(
                activity = activity,
                dismissKey = "hint_rear_param_timer_rule",
                text = "背屏计时文字仅在通知更新时刷新。{倒计时}显示距上课或下课的时间，{正计时}显示已上课或已下课的时间。",
            )
        }
        items(stageLabels.indices.toList()) { i ->
            val stage = state.stageStates[i]
            val label = stageLabels[i]
            PreferenceGroup(
                title = label,
                first = i == 0,
                last = i == stageLabels.lastIndex,
            ) {
                ArrowPreference(
                    title = "上方小字（line1_text）",
                    endActions = { PreferenceValue(stage.rearLine1.ifBlank { "未设置" }) },
                    enabled = rearParamSupported,
                    onClick = {
                        editDialog = EditDialogSpec(
                            title = "$label - 上方小字",
                            initialValue = stage.rearLine1,
                            onConfirm = {
                                state.stageStates[i] = stage.copy(rearLine1 = it)
                                persistRearParamConfig()
                            },
                        )
                    },
                )
                ArrowPreference(
                    title = "课程主标题（line2_text）",
                    endActions = { PreferenceValue(stage.rearLine2.ifBlank { "未设置" }) },
                    enabled = rearParamSupported,
                    onClick = {
                        editDialog = EditDialogSpec(
                            title = "$label - 课程主标题",
                            initialValue = stage.rearLine2,
                            onConfirm = {
                                state.stageStates[i] = stage.copy(rearLine2 = it)
                                persistRearParamConfig()
                            },
                        )
                    },
                )
                ArrowPreference(
                    title = "下方信息（line3_text）",
                    endActions = { PreferenceValue(stage.rearLine3.ifBlank { "未设置" }) },
                    enabled = rearParamSupported,
                    onClick = {
                        editDialog = EditDialogSpec(
                            title = "$label - 下方信息",
                            initialValue = stage.rearLine3,
                            onConfirm = {
                                state.stageStates[i] = stage.copy(rearLine3 = it)
                                persistRearParamConfig()
                            },
                        )
                    },
                )
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    editDialog?.let { spec ->
        EditValueDialog(spec = spec, onDismissFinished = { editDialog = null })
    }
}

@Composable
private fun ExpandedCustomPage(
    activity: MainActivity,
    state: SettingsComposeState,
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
) {
    var editDialog by remember { mutableStateOf<EditDialogSpec?>(null) }
    var showColorDialog by remember { mutableStateOf(false) }
    val sectionTitles = remember { listOf("上课前", "上课中", "下课后") }

    fun persistExpandedConfig() {
        alignStatusTimerWithExpanded(state.stageStates)
        val editor = activity.uiEditConfigPrefs()
        ConfigDefaults.STAGE_SUFFIXES.forEachIndexed { idx, suffix ->
            val stageItem = state.stageStates[idx]
            editor.putString("tpl_b$suffix", stageItem.tplB.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[0]}$suffix", stageItem.baseTitle.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[1]}$suffix", stageItem.hintTitle.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[2]}$suffix", stageItem.hintSubtitle.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[3]}$suffix", stageItem.hintContent.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[4]}$suffix", stageItem.hintSubcontent.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[5]}$suffix", stageItem.baseContent.trim())
            editor.putString("${ConfigDefaults.EXPANDED_TPL_KEYS[6]}$suffix", stageItem.baseSubcontent.trim())
        }
        editor.putBoolean("out_effect_expand_enabled", state.outEffectExpandEnabled)
        editor.putBoolean(
            "out_effect_expand_custom_color_enabled",
            state.outEffectExpandCustomColorEnabled,
        )
        editor.putInt(
            "out_effect_expand_custom_color_argb",
            state.outEffectExpandCustomColorArgb,
        )
        editor.apply()
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = withExtraPadding(pagePadding, horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Hint(
                text = "可用变量：{课名} {开始} {结束} {教室} {节次} {教师} {倒计时} {正计时}",
            )
        }
        item {
            Hint(
                activity = activity,
                dismissKey = "hint_expanded_custom_timer_rule",
                text = "上课前不支持{正计时}，下课后不支持{倒计时}。计时变量仅主要小文本1/2支持，且不可与其他字符串拼接。",
            )
        }
        item {
            Hint(
                activity = activity,
                dismissKey = "hint_expanded_custom_conflict",
                text = "保存时会做同阶段计时冲突校验：保存状态栏岛时会将展开态主要小文本1/2对齐到状态栏岛B；保存展开态时会将状态栏岛B对齐到展开态。同阶段展开态与状态栏岛B只能保留一种计时类型（正计时或倒计时）。",
            )
        }
        items(sectionTitles.indices.toList()) { i ->
            val stage = state.stageStates[i]
            val title = sectionTitles[i]
            Column(modifier = Modifier.fillMaxWidth()) {
                PreferenceGroup(
                    title = title,
                    first = i == 0,
                    last = false,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ArrowPreference(
                            title = "主要标题",
                            endActions = { PreferenceValue(stage.baseTitle.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 主要标题",
                                    initialValue = stage.baseTitle,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(baseTitle = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "次要文本1",
                            endActions = { PreferenceValue(stage.baseContent.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 次要文本1",
                                    initialValue = stage.baseContent,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(baseContent = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "次要文本2",
                            endActions = { PreferenceValue(stage.baseSubcontent.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 次要文本2",
                                    initialValue = stage.baseSubcontent,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(baseSubcontent = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "前置文本1",
                            endActions = { PreferenceValue(stage.hintContent.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 前置文本1",
                                    initialValue = stage.hintContent,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(hintContent = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "前置文本2",
                            endActions = { PreferenceValue(stage.hintSubcontent.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 前置文本2",
                                    initialValue = stage.hintSubcontent,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(hintSubcontent = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "主要小文本1",
                            endActions = { PreferenceValue(stage.hintTitle.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 主要小文本1",
                                    initialValue = stage.hintTitle,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(hintTitle = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                        ArrowPreference(
                            title = "主要小文本2",
                            endActions = { PreferenceValue(stage.hintSubtitle.ifBlank { "未设置" }) },
                            onClick = {
                                editDialog = EditDialogSpec(
                                    title = "$title - 主要小文本2",
                                    initialValue = stage.hintSubtitle,
                                    onConfirm = {
                                        state.stageStates[i] = state.stageStates[i].copy(hintSubtitle = it)
                                        persistExpandedConfig()
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }
        item {
            PreferenceGroup(last = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SwitchPreference(
                        title = "发光效果",
                        checked = state.outEffectExpandEnabled,
                        onCheckedChange = {
                            state.outEffectExpandEnabled = it
                            persistExpandedConfig()
                        },
                    )
                    if (state.outEffectExpandEnabled) {
                        SwitchPreference(
                            title = "发光自定义颜色",
                            checked = state.outEffectExpandCustomColorEnabled,
                            onCheckedChange = {
                                state.outEffectExpandCustomColorEnabled = it
                                persistExpandedConfig()
                            },
                        )
                        if (state.outEffectExpandCustomColorEnabled) {
                            GlowColorValuePreference(
                                title = "发光颜色",
                                argb = state.outEffectExpandCustomColorArgb,
                                onClick = { showColorDialog = true },
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    editDialog?.let { spec ->
        EditValueDialog(spec = spec, onDismissFinished = { editDialog = null })
    }
    GlowColorPickerDialog(
        show = showColorDialog,
        initialArgb = state.outEffectExpandCustomColorArgb,
        onDismiss = { showColorDialog = false },
        onConfirm = { argb ->
            state.outEffectExpandCustomColorArgb = argb
            persistExpandedConfig()
            showColorDialog = false
        },
    )
}

private fun formatColorHexArgb(argb: Int): String {
    return String.format(Locale.ROOT, "#%08X", argb)
}

private fun parseColorHexArgbOrNull(input: String): Int? {
    val text = input.trim().uppercase(Locale.ROOT)
    if (!text.startsWith("#")) return null
    return try {
        when (text.length) {
            7 -> (0xFF000000L or text.substring(1).toLong(16)).toInt()
            9 -> text.substring(1).toLong(16).toInt()
            else -> null
        }
    } catch (_: Throwable) {
        null
    }
}

private fun normalizeColorHexInput(raw: String): String {
    val upper = raw.uppercase(Locale.ROOT)
    val hexOnly = upper.filter { it in '0'..'9' || it in 'A'..'F' }
    return "#" + hexOnly.take(8)
}

@Composable
private fun GlowColorValuePreference(
    title: String,
    argb: Int,
    onClick: () -> Unit,
) {
    val previewColor = Color(argb)
    val borderColor = if (previewColor.luminance() > 0.92f) {
        MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.32f)
    } else {
        Color.Transparent
    }
    ArrowPreference(
        title = title,
        endActions = {
            Row(
                modifier = Modifier.widthIn(max = 130.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(previewColor, RoundedCornerShape(4.dp))
                        .then(
                            if (borderColor != Color.Transparent) {
                                Modifier.border(1.dp, borderColor, RoundedCornerShape(4.dp))
                            } else {
                                Modifier
                            },
                        ),
                )
                Text(
                    text = formatColorHexArgb(argb),
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                )
            }
        },
        onClick = onClick,
    )
}

@Composable
private fun GlowColorPickerDialog(
    title: String = "选择发光颜色",
    show: Boolean,
    initialArgb: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var pickedColor by remember(initialArgb, show) { mutableStateOf(Color(initialArgb)) }
    var hexInput by remember(initialArgb, show) { mutableStateOf(formatColorHexArgb(initialArgb)) }
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        ColorPicker(
            color = pickedColor,
            onColorChanged = {
                pickedColor = it
                val hex = formatColorHexArgb(it.toArgb())
                if (hexInput != hex) hexInput = hex
            },
            colorSpace = ColorSpace.HSV,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        top.yukonga.miuix.kmp.basic.TextField(
            value = hexInput,
            onValueChange = { value ->
                val normalized = normalizeColorHexInput(value)
                hexInput = normalized
                val parsed = parseColorHexArgbOrNull(normalized)
                if (parsed != null && parsed != pickedColor.toArgb()) {
                    pickedColor = Color(parsed)
                }
            },
            label = "#AARRGGBB / #RRGGBB",
            modifier = Modifier.fillMaxWidth(),
            textStyle = MiuixTheme.textStyles.main.copy(color = MiuixTheme.colorScheme.onSurface),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(pickedColor.toArgb()) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun StatusCardView(active: Boolean, frameworkDesc: String) {
    val bg = if (active) {
        MiuixTheme.colorScheme.primaryContainer
    } else {
        MiuixTheme.colorScheme.errorContainer
    }
    val onColor = if (active) {
        MiuixTheme.colorScheme.onPrimaryContainer
    } else {
        MiuixTheme.colorScheme.onErrorContainer
    }
    Card(
        colors = CardDefaults.defaultColors(color = bg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(if (active) R.drawable.ic_module_active else R.drawable.ic_module_inactive),
                contentDescription = null,
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (active) "模块已激活" else "模块未激活",
                    color = onColor,
                    style = MiuixTheme.textStyles.title4,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (active) {
                        if (frameworkDesc.isBlank()) "LSPosed Service 已连接" else frameworkDesc
                    } else {
                        "LSPosed Service 未连接，请检查模块启用与框架状态"
                    },
                    color = onColor.copy(alpha = 0.85f),
                    style = MiuixTheme.textStyles.body2,
                )
            }
        }
    }
}

@Composable
private fun TestNotifyCard(activity: MainActivity, state: SettingsComposeState) {
    var editDialog by remember { mutableStateOf<EditDialogSpec?>(null) }
    Hint(
        activity = activity,
        dismissKey = "hint_test_notify",
        text = "发送一条模拟课程提醒，验证超级岛效果是否正常。如果未发送，请强制停止作用域和模块重试。如果测试通知正常但实际提醒失效，请在桌面或负一屏添加小爱课程表小组件。",
    )
    PreferenceGroup(first = true, last = true) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            ArrowPreference(
                title = "课程名称",
                endActions = { PreferenceValue(state.courseName.ifBlank { "未设置" }) },
                onClick = {
                    editDialog = EditDialogSpec(
                        title = "课程名称",
                        initialValue = state.courseName,
                        onConfirm = { state.courseName = it },
                    )
                },
            )
            ArrowPreference(
                title = "教室",
                endActions = { PreferenceValue(state.classroom.ifBlank { "未设置" }) },
                onClick = {
                    editDialog = EditDialogSpec(
                        title = "教室",
                        initialValue = state.classroom,
                        onConfirm = { state.classroom = it },
                    )
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    activity.uiSendTestBroadcastToTarget(60_000L, state.courseName, state.classroom)
                    Toast.makeText(
                        activity,
                        "已发送测试通知，请查看超级岛效果",
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Text("发送测试通知")
            }
        }
    }
    editDialog?.let { spec ->
        EditValueDialog(spec = spec, onDismissFinished = { editDialog = null })
    }
}

@Composable
private fun MutedText(text: String) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.body2,
        color = MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.75f),
    )
}

@Composable
private fun TimeoutCard(activity: MainActivity, state: SettingsComposeState) {
    val context = LocalContext.current
    val stageLabels = remember { listOf("通知后", "上课后", "下课后") }
    val stageEntries = stageLabels

    val islandVals = remember(state.timeoutState) { state.timeoutState.islandVals.toMutableList() }
    val islandUnits = remember(state.timeoutState) {
        state.timeoutState.islandUnits.toMutableList().apply {
            indices.forEach { idx -> this[idx] = normalizeTimeoutUnit(this[idx]) }
        }
    }
    val islandDefaults = remember(state.timeoutState) {
        mutableStateListOf<Boolean>().apply {
            repeat(stageLabels.size) { idx ->
                add(islandVals[idx] < 0)
            }
        }
    }

    val notifVals = remember(state.timeoutState) { state.timeoutState.notifVals.toMutableList() }
    val notifUnits = remember(state.timeoutState) {
        state.timeoutState.notifUnits.toMutableList().apply {
            indices.forEach { idx -> this[idx] = normalizeTimeoutUnit(this[idx]) }
        }
    }
    var notifStage by remember(state.timeoutState) {
        mutableIntStateOf(state.timeoutState.notifTriggerStage.coerceIn(0, 2))
    }
    var notifGlobalDefault by remember(state.timeoutState) {
        mutableStateOf(state.timeoutState.notifGlobalDefault)
    }
    var islandPickerStage by remember(state.timeoutState) { mutableIntStateOf(-1) }
    var showNotifPicker by remember(state.timeoutState) { mutableStateOf(false) }

    fun persistTimeoutStateNow() {
        repeat(stageLabels.size) { idx ->
            islandVals[idx] = if (islandDefaults[idx]) {
                ConfigDefaults.TIMEOUT_VALUE
            } else {
                islandVals[idx].coerceAtLeast(1)
            }
            islandUnits[idx] = normalizeTimeoutUnit(islandUnits[idx])
        }

        val selectedNotifValue = notifVals[notifStage]
        val selectedNotifUnit = normalizeTimeoutUnit(notifUnits[notifStage])
        repeat(stageLabels.size) { idx ->
            notifVals[idx] = ConfigDefaults.TIMEOUT_VALUE
            notifUnits[idx] = normalizeTimeoutUnit(notifUnits[idx])
        }
        if (notifGlobalDefault) {
            // keep default
        } else {
            notifVals[notifStage] = selectedNotifValue.coerceAtLeast(1)
            notifUnits[notifStage] = selectedNotifUnit
        }

        val saved = TimeoutUiState(
            islandVals = islandVals.toMutableList(),
            islandUnits = islandUnits.toMutableList(),
            notifVals = notifVals.toMutableList(),
            notifUnits = notifUnits.toMutableList(),
            notifTriggerStage = notifStage,
            notifGlobalDefault = notifGlobalDefault,
        )
        val editor = activity.uiEditConfigPrefs()
        writeTimeoutState(editor, saved)
        editor.apply()
        state.timeoutState = saved
    }

    Hint(
        activity = activity,
        dismissKey = "hint_timeout",
        text = "通知消失时岛随之消失；岛消失不影响通知。默认 = 使用系统值（岛 3600 秒，通知 720 分钟）",
    )

    stageLabels.forEachIndexed { idx, label ->
        PreferenceGroup(
            title = "岛消失 · $label",
            first = idx == 0,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SwitchPreference(
                    title = "默认",
                    checked = islandDefaults[idx],
                    onCheckedChange = {
                        islandDefaults[idx] = it
                        if (!it && islandVals[idx] <= 0) {
                            islandVals[idx] = 1
                        }
                        persistTimeoutStateNow()
                    },
                )
                if (!islandDefaults[idx]) {
                    ArrowPreference(
                        title = "时长",
                        endActions = { PreferenceValue(formatTimeoutDuration(islandVals[idx], islandUnits[idx])) },
                        onClick = { islandPickerStage = idx },
                    )
                }
            }
        }
    }

    Hint(
        activity = activity,
        dismissKey = "hint_timeout_notify_expire",
        text = "设置时间到达后，将取消通知，后续将不再更新状态（上课/下课）。",
    )
    PreferenceGroup(
        title = "通知消失",
        last = true,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SwitchPreference(
                title = "默认",
                checked = notifGlobalDefault,
                onCheckedChange = {
                    notifGlobalDefault = it
                    if (!it && notifVals[notifStage] <= 0) {
                        notifVals[notifStage] = 1
                    }
                    persistTimeoutStateNow()
                },
            )
            if (!notifGlobalDefault) {
                GlassDropdownPreference(
                    title = "触发阶段",
                    items = stageEntries,
                    selectedIndex = notifStage,
                    backdrop = LocalPageBackdrop.current,
                    onSelectedIndexChange = { newIndex ->
                        notifStage = newIndex.coerceIn(0, stageLabels.lastIndex)
                        if (notifVals[notifStage] <= 0) {
                            notifVals[notifStage] = 1
                        }
                        persistTimeoutStateNow()
                    },
                )
                ArrowPreference(
                    title = "时长",
                    endActions = { PreferenceValue(formatTimeoutDuration(notifVals[notifStage], notifUnits[notifStage])) },
                    onClick = { showNotifPicker = true },
                )
            }
        }
    }

    val islandPickerVisible = islandPickerStage in stageLabels.indices
    val islandPickerIndex = islandPickerStage.coerceIn(stageLabels.indices)
    MiuixDurationPickerDialog(
        title = "岛消失时长（${stageLabels[islandPickerIndex]}）",
        show = islandPickerVisible,
        initialValue = islandVals[islandPickerIndex].takeIf { it > 0 } ?: 1,
        initialUnit = islandUnits[islandPickerIndex],
        onDismiss = { islandPickerStage = -1 },
        onConfirm = { value, unit ->
            islandVals[islandPickerIndex] = value
            islandUnits[islandPickerIndex] = unit
            islandDefaults[islandPickerIndex] = false
            persistTimeoutStateNow()
            islandPickerStage = -1
        },
    )
    MiuixDurationPickerDialog(
        title = "通知消失时长",
        show = showNotifPicker && !notifGlobalDefault,
        initialValue = notifVals[notifStage].takeIf { it > 0 } ?: 1,
        initialUnit = notifUnits[notifStage],
        onDismiss = { showNotifPicker = false },
        onConfirm = { value, unit ->
            notifVals[notifStage] = value
            notifUnits[notifStage] = unit
            notifGlobalDefault = false
            persistTimeoutStateNow()
            showNotifPicker = false
        },
    )
}

@Composable
private fun ReminderCard(activity: MainActivity, state: SettingsComposeState) {
    var showReminderPicker by remember { mutableStateOf(false) }
    val dataSourceEntries = remember {
        listOf(
            "超级小爱",
            "WakeUp",
            "拾光",
        )
    }
    val dataSourceIndex = when {
        state.courseDataSource.equals("wakeup", ignoreCase = true) -> 1
        state.courseDataSource.equals("shiguang", ignoreCase = true) -> 2
        else -> 0
    }
    Hint(
        activity = activity,
        dismissKey = "hint_reminder",
        text = "自定义设置通知发送时机",
    )
    PreferenceGroup(first = true) {
        GlassDropdownPreference(
            title = "课程数据源",
            summary = "通知仍由超级小爱发出",
            items = dataSourceEntries,
            selectedIndex = dataSourceIndex,
            backdrop = LocalPageBackdrop.current,
            onSelectedIndexChange = {
                val source = when (it) {
                    1 -> "wakeup"
                    2 -> "shiguang"
                    else -> "xiaoai"
                }
                activity.uiEnsureScopeForCourseDataSource(source) {
                    state.courseDataSource = source
                    activity.uiEditConfigPrefs().putString("course_data_source", source).apply()
                    activity.uiOnCourseDataSourceChanged(source)
                }
            },
        )
        SwitchPreference(
            title = "补发机制（全局）",
            summary = "是否在错过提醒时间时补发，由于通知已稳定，不建议启用。",
            checked = state.repostEnabled,
            onCheckedChange = {
                state.repostEnabled = it
                activity.uiEditConfigPrefs().putBoolean("repost_enabled", it).apply()
            },
        )
        ArrowPreference(
            title = "提前提醒",
            endActions = { PreferenceValue("${state.reminderMinutes.ifBlank { "15" }} 分钟") },
            onClick = {
                showReminderPicker = true
            },
        )
    }
    TimeCalibrationGroup(activity, state)
    MiuixNumberPickerDialog(
        title = "提前提醒",
        show = showReminderPicker,
        initialValue = state.reminderMinutes.toIntOrNull() ?: 15,
        minValue = 0,
        maxValue = MAX_MINUTE_VALUE,
        onDismiss = { showReminderPicker = false },
        onConfirm = {
            state.reminderMinutes = it.toString()
            activity.uiEditConfigPrefs().putInt("reminder_minutes_before", it).apply()
            showReminderPicker = false
        },
    )
}

@Composable
private fun TimeCalibrationGroup(activity: MainActivity, state: SettingsComposeState) {
    val calibration = state.calibration
    var today by remember { mutableStateOf(LocalDate.now()) }
    var editDaily by remember { mutableStateOf<Boolean?>(null) }
    var showReset by remember { mutableStateOf(false) }
    LaunchedEffect(calibration) {
        while (true) {
            today = LocalDate.now()
            val midnight = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
            delay((midnight.toEpochMilli() - System.currentTimeMillis()).coerceAtLeast(1L))
        }
    }
    val offset = calibration.offsetOn(today)
    fun save(value: CourseTimeCalibration) {
        activity.uiEditConfigPrefs().putString(CourseTimeCalibration.KEY, value.encode()).apply()
        state.calibration = value
    }

    PreferenceGroup(title = "时间校准", last = true) {
        ArrowPreference(
            title = "今日偏移",
            summary = "铃声比课表晚选正数，早选负数",
            endActions = { PreferenceValue(signedSeconds(offset)) },
            onClick = { editDaily = false },
        )
        ArrowPreference(
            title = "每日偏移",
            summary = "从明天起每天累加，设为 0 停止累加",
            endActions = { PreferenceValue(signedSeconds(calibration.dailySeconds)) },
            onClick = { editDaily = true },
        )
        ArrowPreference(
            title = "重置偏移",
            summary = "将今日偏移归零，保留每日偏移",
            onClick = { showReset = true },
        )
    }
    val editingDaily = editDaily
    val editLimit = if (editingDaily == true) {
        CourseTimeCalibration.MAX_DAILY_SECONDS
    } else {
        maxOf(3600, kotlin.math.abs(offset))
    }
    MiuixNumberPickerDialog(
        title = if (editingDaily == true) "每日偏移" else "今日偏移",
        show = editingDaily != null,
        initialValue = if (editingDaily == true) calibration.dailySeconds else offset,
        minValue = -editLimit,
        maxValue = editLimit,
        label = ::signedSeconds,
        onDismiss = { editDaily = null },
        onConfirm = { seconds ->
            val daily = editingDaily == true
            val date = LocalDate.now()
            save(if (daily) calibration.withDailyOffset(date, seconds) else calibration.withOffset(date, seconds))
            editDaily = null
        },
    )
    ConfirmDialog(
        visible = showReset,
        title = "重置偏移",
        message = "确定将今日偏移重置为 0 秒吗？每日偏移将保留。",
        negativeText = "取消",
        positiveText = "重置",
        onDismissRequest = { showReset = false },
        onNegativeButton = { showReset = false },
        onPositiveButton = {
            save(calibration.withOffset(LocalDate.now(), 0))
            showReset = false
        },
    )
}

private fun signedSeconds(seconds: Int) = if (seconds > 0) "+$seconds 秒" else "$seconds 秒"

@Composable
private fun MuteCard(activity: MainActivity, state: SettingsComposeState) {
    val buttonModeEntries = remember {
        listOf(
            "静音",
            "勿扰",
            "两者",
            "逃课",
        )
    }
    fun persistMuteConfigNow() {
        val muteBefore = clampMinuteValue(state.muteMinsBefore)
        val unmuteAfter = clampMinuteValue(state.unmuteMinsAfter)
        val dndBefore = clampMinuteValue(state.dndMinsBefore)
        val undndAfter = clampMinuteValue(state.undndMinsAfter)
        state.muteMinsBefore = muteBefore.toString()
        state.unmuteMinsAfter = unmuteAfter.toString()
        state.dndMinsBefore = dndBefore.toString()
        state.undndMinsAfter = undndAfter.toString()
        activity.uiEditConfigPrefs()
            .putBoolean("mute_enabled", state.muteEnabled)
            .putBoolean("unmute_enabled", state.unmuteEnabled)
            .putBoolean("dnd_enabled", state.dndEnabled)
            .putBoolean("undnd_enabled", state.undndEnabled)
            .putInt("mute_mins_before", muteBefore)
            .putInt("unmute_mins_after", unmuteAfter)
            .putInt("dnd_mins_before", dndBefore)
            .putInt("undnd_mins_after", undndAfter)
            .putInt("island_button_mode", state.islandButtonMode.coerceIn(0, 3))
            .apply()
    }
    PreferenceGroup(first = true, last = false) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SwitchPreference(
                title = "上课自动静音",
                summary = "课程开始前指定时间将手机调为静音",
                checked = state.muteEnabled,
                onCheckedChange = {
                    state.muteEnabled = it
                    persistMuteConfigNow()
                },
            )
            if (state.muteEnabled) {
                MinuteEditor("上课前多少分钟静音", state.muteMinsBefore) {
                    state.muteMinsBefore = it
                    persistMuteConfigNow()
                }
            }

            SwitchPreference(
                title = "下课自动恢复铃声",
                summary = "课程结束后指定时间恢复正常响铃",
                checked = state.unmuteEnabled,
                onCheckedChange = {
                    state.unmuteEnabled = it
                    persistMuteConfigNow()
                },
            )
            if (state.unmuteEnabled) {
                MinuteEditor("下课后多少分钟恢复铃声", state.unmuteMinsAfter) {
                    state.unmuteMinsAfter = it
                    persistMuteConfigNow()
                }
            }

            SwitchPreference(
                title = "上课自动开启勿扰",
                summary = "课程开始前指定时间开启勿扰模式",
                checked = state.dndEnabled,
                onCheckedChange = {
                    state.dndEnabled = it
                    persistMuteConfigNow()
                },
            )
            if (state.dndEnabled) {
                MinuteEditor("上课前多少分钟开启勿扰", state.dndMinsBefore) {
                    state.dndMinsBefore = it
                    persistMuteConfigNow()
                }
            }

            SwitchPreference(
                title = "下课自动关闭勿扰",
                summary = "课程结束后指定时间关闭勿扰，恢复正常通知",
                checked = state.undndEnabled,
                onCheckedChange = {
                    state.undndEnabled = it
                    persistMuteConfigNow()
                },
            )
            if (state.undndEnabled) {
                MinuteEditor("下课后多少分钟关闭勿扰", state.undndMinsAfter) {
                    state.undndMinsAfter = it
                    persistMuteConfigNow()
                }
            }
        }
    }
    Hint(
        activity = activity,
        dismissKey = "hint_island_button_mode",
        text = "设置上课岛上显示的按钮执行的操作。两者即同时勿扰和静音，在岛上显示为静默。",
    )
    PreferenceGroup(
        title = "超级岛按钮功能",
        first = false,
        last = true,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            GlassDropdownPreference(
                title = "按钮模式",
                items = buttonModeEntries,
                selectedIndex = state.islandButtonMode.coerceIn(0, 3),
                backdrop = LocalPageBackdrop.current,
                onSelectedIndexChange = {
                    state.islandButtonMode = it
                    persistMuteConfigNow()
                },
            )
        }
    }
}

@Composable
private fun MinuteEditor(
    label: String,
    value: String,
    minValue: Int = 0,
    maxValue: Int = MAX_MINUTE_VALUE,
    onValue: (String) -> Unit,
) {
    var showMinutePicker by remember(label) { mutableStateOf(false) }
    val safeMin = minValue.coerceAtLeast(0)
    val safeMax = maxOf(safeMin, maxValue)
    val current = (value.toIntOrNull() ?: safeMin).coerceIn(safeMin, safeMax)
    ArrowPreference(
        title = label,
        endActions = { PreferenceValue("$current 分钟") },
        onClick = { showMinutePicker = true },
    )
    MiuixNumberPickerDialog(
        title = label,
        show = showMinutePicker,
        initialValue = current,
        minValue = safeMin,
        maxValue = safeMax,
        onDismiss = { showMinutePicker = false },
        onConfirm = {
            onValue(it.toString())
            showMinutePicker = false
        },
    )
}

@Composable
private fun SectionEditor(
    label: String,
    value: String,
    minSec: Int = 1,
    maxSec: Int = 30,
    onValue: (String) -> Unit,
) {
    var showPicker by remember(label) { mutableStateOf(false) }
    val safeMin = minSec.coerceAtLeast(1)
    val safeMax = maxOf(safeMin, maxSec)
    val currentSec = (value.toIntOrNull() ?: safeMin).coerceIn(safeMin, safeMax)
    ArrowPreference(
        title = label,
        summary = "第${currentSec}节",
        onClick = { showPicker = true },
    )
    MiuixSectionPickerDialog(
        title = label,
        show = showPicker,
        initialSec = currentSec,
        minSec = safeMin,
        maxSec = safeMax,
        onDismiss = { showPicker = false },
        onConfirm = {
            onValue(it.toString())
            showPicker = false
        },
    )
}

@Composable
private fun WakeupCard(activity: MainActivity, state: SettingsComposeState) {
    val morningSelection = remember { IndexSelectionState() }
    val afternoonSelection = remember { IndexSelectionState() }
    var pendingDeleteRules by remember { mutableStateOf(false) }
    val morningBoundary = (state.wakeupMorningLastSec.toIntOrNull() ?: 4).coerceAtLeast(1)
    val afternoonBoundary = (state.wakeupAfternoonFirstSec.toIntOrNull() ?: 5).coerceAtLeast(1)
    val morningRuleMax = morningBoundary
    val knownMaxSec = maxOf(
        morningBoundary,
        afternoonBoundary,
        state.wakeupMorningRules.maxOfOrNull { (it.sec.toIntOrNull() ?: 1).coerceAtLeast(1) } ?: 1,
        state.wakeupAfternoonRules.maxOfOrNull { (it.sec.toIntOrNull() ?: afternoonBoundary).coerceAtLeast(afternoonBoundary) } ?: afternoonBoundary,
    )
    val sectionBoundaryMax = maxOf(30, knownMaxSec)

    fun persistWakeupConfigNow() {
        val morningLast = (state.wakeupMorningLastSec.toIntOrNull() ?: 4).coerceAtLeast(1)
        val afternoonFirst = (state.wakeupAfternoonFirstSec.toIntOrNull() ?: 5).coerceAtLeast(1)
        state.wakeupMorningRules.replaceAll { rule ->
            rule.copy(
                sec = (rule.sec.toIntOrNull() ?: 1).coerceIn(1, morningLast).toString(),
            )
        }
        state.wakeupAfternoonRules.replaceAll { rule ->
            rule.copy(
                sec = (rule.sec.toIntOrNull() ?: afternoonFirst).coerceAtLeast(afternoonFirst).toString(),
            )
        }
        state.wakeupMorningLastSec = morningLast.toString()
        state.wakeupAfternoonFirstSec = afternoonFirst.toString()
        activity.uiEditConfigPrefs()
            .putBoolean("wakeup_morning_enabled", state.wakeupMorningEnabled)
            .putBoolean("wakeup_alarm_vibrate", state.wakeupAlarmVibrateEnabled)
            .putInt("wakeup_morning_last_sec", morningLast)
            .putString("wakeup_morning_rules_json", toWakeRulesJson(state.wakeupMorningRules))
            .putBoolean("wakeup_afternoon_enabled", state.wakeupAfternoonEnabled)
            .putInt("wakeup_afternoon_first_sec", afternoonFirst)
            .putString("wakeup_afternoon_rules_json", toWakeRulesJson(state.wakeupAfternoonRules))
            .apply()
    }

    val activeRuleSelection = when {
        morningSelection.active -> morningSelection
        afternoonSelection.active -> afternoonSelection
        else -> null
    }
    BindPageSelection(
        active = activeRuleSelection != null,
        count = activeRuleSelection?.indices?.size ?: 0,
        onSelectAll = {
            when {
                morningSelection.active -> {
                    afternoonSelection.clear()
                    morningSelection.selectAll(state.wakeupMorningRules.size)
                }
                afternoonSelection.active -> {
                    morningSelection.clear()
                    afternoonSelection.selectAll(state.wakeupAfternoonRules.size)
                }
            }
        },
        onDelete = {
            if (activeRuleSelection != null) pendingDeleteRules = true
        },
        onCancel = {
            morningSelection.clear()
            afternoonSelection.clear()
        },
    )

    Hint(
        activity = activity,
        dismissKey = "hint_wakeup",
        text = "根据课表在系统时钟创建叫醒闹钟",
    )
    PreferenceGroup(first = true, last = false) {
        SwitchPreference(
            title = "上午自动叫醒",
            summary = "根据上午第一次课的节次指定闹钟设置",
            checked = state.wakeupMorningEnabled,
            onCheckedChange = {
                if (it) {
                    activity.uiEnsureScopeForWakeupEnable {
                        state.wakeupMorningEnabled = true
                        persistWakeupConfigNow()
                    }
                    return@SwitchPreference
                }
                state.wakeupMorningEnabled = it
                persistWakeupConfigNow()
            },
        )
        SwitchPreference(
            title = "下午自动叫醒",
            summary = "根据下午第一次课的节次指定闹钟设置",
            checked = state.wakeupAfternoonEnabled,
            onCheckedChange = {
                if (it) {
                    activity.uiEnsureScopeForWakeupEnable {
                        state.wakeupAfternoonEnabled = true
                        persistWakeupConfigNow()
                    }
                    return@SwitchPreference
                }
                state.wakeupAfternoonEnabled = it
                persistWakeupConfigNow()
            },
        )
        SwitchPreference(
            title = "闹钟震动",
            summary = "控制自动创建的系统闹钟是否震动",
            checked = state.wakeupAlarmVibrateEnabled,
            onCheckedChange = {
                state.wakeupAlarmVibrateEnabled = it
                persistWakeupConfigNow()
            },
        )
    }
    if (state.wakeupMorningEnabled) {
        PreferenceGroup(
            title = "上午规则",
            first = false,
            last = false,
        ) {
            WakeRuleList(
                rules = state.wakeupMorningRules,
                defaultRule = WakeRule("1", "7", "00"),
                minSec = 1,
                maxSec = morningRuleMax,
                selecting = morningSelection.active,
                selectedIndices = if (morningSelection.active) morningSelection.indices else emptySet(),
                onEnterSelection = { index ->
                    afternoonSelection.clear()
                    morningSelection.enter(index)
                },
                onToggleSelection = { index -> morningSelection.toggle(index) },
                onEditRequested = {
                    afternoonSelection.clear()
                    morningSelection.clear()
                },
                onChanged = { persistWakeupConfigNow() },
            )
        }
    }
    if (state.wakeupAfternoonEnabled) {
        PreferenceGroup(
            title = "下午规则",
            first = false,
            last = false,
        ) {
            WakeRuleList(
                rules = state.wakeupAfternoonRules,
                defaultRule = WakeRule("5", "12", "00"),
                minSec = afternoonBoundary,
                maxSec = maxOf(30, afternoonBoundary, knownMaxSec),
                selecting = afternoonSelection.active,
                selectedIndices = if (afternoonSelection.active) afternoonSelection.indices else emptySet(),
                onEnterSelection = { index ->
                    morningSelection.clear()
                    afternoonSelection.enter(index)
                },
                onToggleSelection = { index -> afternoonSelection.toggle(index) },
                onEditRequested = {
                    morningSelection.clear()
                    afternoonSelection.clear()
                },
                onChanged = { persistWakeupConfigNow() },
            )
        }
    }

    Hint(
        activity = activity,
        dismissKey = "hint_wakeup_section_boundary",
        text = "用于区分上午/下午课程边界",
    )
    PreferenceGroup(
        title = "节次划分",
        first = false,
        last = true,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionEditor(
                label = "上午最大节次（≤此节为上午）",
                value = state.wakeupMorningLastSec,
                minSec = 1,
                maxSec = sectionBoundaryMax,
            ) {
                state.wakeupMorningLastSec = it
                persistWakeupConfigNow()
            }
            SectionEditor(
                label = "下午起始节次（≥此节为下午）",
                value = state.wakeupAfternoonFirstSec,
                minSec = 1,
                maxSec = sectionBoundaryMax,
            ) {
                state.wakeupAfternoonFirstSec = it
                persistWakeupConfigNow()
            }
        }
    }

    ConfirmDialog(
        visible = pendingDeleteRules,
        title = "删除规则",
        message = "确定删除已选择的 ${activeRuleSelection?.indices?.size ?: 0} 条规则吗？",
        negativeText = "取消",
        positiveText = "删除",
        onDismissRequest = { pendingDeleteRules = false },
        onNegativeButton = { pendingDeleteRules = false },
        onPositiveButton = {
            pendingDeleteRules = false
            val deletingMorning = morningSelection.active
            val deletingAfternoon = afternoonSelection.active
            val selected = when {
                deletingMorning -> morningSelection.indices.toList()
                deletingAfternoon -> afternoonSelection.indices.toList()
                else -> emptyList()
            }
            if (selected.isNotEmpty()) {
                when {
                    deletingMorning -> {
                        selected.sortedDescending().forEach { index ->
                            if (index in state.wakeupMorningRules.indices) {
                                state.wakeupMorningRules.removeAt(index)
                            }
                        }
                        morningSelection.clear()
                    }
                    deletingAfternoon -> {
                        selected.sortedDescending().forEach { index ->
                            if (index in state.wakeupAfternoonRules.indices) {
                                state.wakeupAfternoonRules.removeAt(index)
                            }
                        }
                        afternoonSelection.clear()
                    }
                }
                persistWakeupConfigNow()
                Toast.makeText(activity, "已删除 ${selected.size} 条规则", Toast.LENGTH_SHORT).show()
            }
        },
    )
}

@Composable
private fun WakeRuleList(
    rules: MutableList<WakeRule>,
    defaultRule: WakeRule,
    minSec: Int = 1,
    maxSec: Int = 30,
    selecting: Boolean = false,
    selectedIndices: Collection<Int> = emptySet(),
    onEnterSelection: (Int) -> Unit = {},
    onToggleSelection: (Int) -> Unit = {},
    onEditRequested: () -> Unit = {},
    onChanged: () -> Unit,
) {
    val context = LocalContext.current
    val safeMin = minSec.coerceAtLeast(1)
    val safeMax = maxOf(safeMin, maxSec)
    var editingIndex by remember { mutableIntStateOf(-1) }
    var editingNew by remember { mutableStateOf(false) }
    var showRuleDialog by remember { mutableStateOf(false) }

    rules.forEachIndexed { index, rule ->
        val sec = rule.sec.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val hour = rule.hour.toIntOrNull()?.coerceIn(0, 23) ?: 0
        val minute = rule.minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
        SelectablePreference(
            title = String.format(Locale.getDefault(), "%02d:%02d", hour, minute),
            summary = "第${sec}节",
            selecting = selecting,
            selected = index in selectedIndices,
            onClick = {
                if (selecting) {
                    onToggleSelection(index)
                } else {
                    onEditRequested()
                    editingNew = false
                    editingIndex = index
                    showRuleDialog = true
                }
            },
            onLongClick = {
                if (selecting) onToggleSelection(index) else onEnterSelection(index)
            },
        )
    }
    if (!selecting) {
        ArrowPreference(
            title = "新增规则",
            summary = "添加节次与叫醒时间",
            onClick = {
                onEditRequested()
                editingNew = true
                editingIndex = -1
                showRuleDialog = true
            },
        )
    }

    val draftRule = if (editingNew) defaultRule else rules.getOrNull(editingIndex)
    var sec by remember(editingIndex, editingNew) {
        mutableIntStateOf((draftRule?.sec?.toIntOrNull() ?: safeMin).coerceIn(safeMin, safeMax))
    }
    var hour by remember(editingIndex, editingNew) {
        mutableIntStateOf((draftRule?.hour?.toIntOrNull() ?: 0).coerceIn(0, 23))
    }
    var minute by remember(editingIndex, editingNew) {
        mutableIntStateOf((draftRule?.minute?.toIntOrNull() ?: 0).coerceIn(0, 59))
    }
    var showSecPicker by remember(editingIndex, editingNew) { mutableStateOf(false) }
    var showTimePicker by remember(editingIndex, editingNew) { mutableStateOf(false) }

    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = showRuleDialog,
        title = if (editingNew) "新增规则" else "编辑规则",
        onDismissRequest = { showRuleDialog = false },
        onDismissFinished = {
            editingIndex = -1
            editingNew = false
            showSecPicker = false
            showTimePicker = false
        },
    ) {
        Column {
            SelectorEntryButton(
                text = "节次: 第${sec}节",
                onClick = { showSecPicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            SelectorEntryButton(
                text = "时间: ${String.format(Locale.getDefault(), "%02d", hour)}:${String.format(Locale.getDefault(), "%02d", minute)}",
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = { showRuleDialog = false },
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = {
                    val normalizedMinute = String.format(Locale.getDefault(), "%02d", minute)
                    if (editingNew) {
                        rules += WakeRule(
                            sec = sec.toString(),
                            hour = hour.toString(),
                            minute = normalizedMinute,
                        )
                        onChanged()
                        Toast.makeText(context, "已新增规则", Toast.LENGTH_SHORT).show()
                    } else if (editingIndex in rules.indices) {
                        rules[editingIndex] = rules[editingIndex].copy(
                            sec = sec.toString(),
                            hour = hour.toString(),
                            minute = normalizedMinute,
                        )
                        onChanged()
                        Toast.makeText(context, "已保存规则", Toast.LENGTH_SHORT).show()
                    }
                    showRuleDialog = false
                },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
    MiuixSectionPickerDialog(
        title = "选择节次",
        show = showSecPicker,
        initialSec = sec,
        minSec = safeMin,
        maxSec = safeMax,
        onDismiss = { showSecPicker = false },
        onConfirm = {
            sec = it
            showSecPicker = false
        },
    )
    MiuixTimePickerDialog(
        title = "选择时间",
        show = showTimePicker,
        initialHour = hour,
        initialMinute = minute,
        onDismiss = { showTimePicker = false },
        onConfirm = { h, m ->
            hour = h
            minute = m
            showTimePicker = false
        },
    )
}

private fun clampMinuteValue(value: String): Int = value.toIntOrNull()?.coerceIn(0, MAX_MINUTE_VALUE) ?: 0

private fun normalizeTimeoutUnit(unit: String): String = when (unit) {
    "s" -> "s"
    "h" -> "h"
    else -> "m"
}

private fun timeoutUnitLabel(unit: String): String = when (normalizeTimeoutUnit(unit)) {
    "s" -> "秒"
    "h" -> "时"
    else -> "分"
}

private fun formatTimeoutDuration(value: Int, unit: String): String {
    if (value <= 0) return "默认"
    return "$value ${timeoutUnitLabel(unit)}"
}

private fun readTimeoutState(prefs: android.content.SharedPreferences): TimeoutUiState {
    val cfg = TimeoutConfig.read(PrefsAccess.resolve(prefs))
    return TimeoutUiState(
        islandVals = cfg.islandVals.toMutableList(),
        islandUnits = cfg.islandUnits.toMutableList(),
        notifVals = cfg.notifVals.toMutableList(),
        notifUnits = cfg.notifUnits.toMutableList(),
        notifTriggerStage = cfg.notifTriggerStage,
        notifGlobalDefault = cfg.notifGlobalDefault,
    )
}

private fun writeTimeoutState(
    editor: android.content.SharedPreferences.Editor,
    state: TimeoutUiState,
) {
    val save = TimeoutConfig.read(PrefsAccess.resolve(null))
    for (i in state.islandVals.indices) {
        save.islandVals[i] = state.islandVals[i]
        save.islandUnits[i] = normalizeTimeoutUnit(state.islandUnits[i])
        save.notifVals[i] = state.notifVals[i]
        save.notifUnits[i] = normalizeTimeoutUnit(state.notifUnits[i])
    }
    save.notifTriggerStage = state.notifTriggerStage
    save.notifGlobalDefault = state.notifGlobalDefault
    save.write(editor)
}

private fun parseWakeRules(json: String): List<WakeRule> {
    return try {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(
                    WakeRule(
                        sec = obj.optInt("sec", 1).toString(),
                        hour = obj.optInt("hour", 7).toString(),
                        minute = String.format(Locale.getDefault(), "%02d", obj.optInt("minute", 0)),
                    ),
                )
            }
        }
    } catch (_: Exception) {
        listOf(WakeRule("1", "7", "00"))
    }
}

private fun toWakeRulesJson(rules: List<WakeRule>): String {
    val arr = JSONArray()
    rules.forEach { rule ->
        val sec = (rule.sec.toIntOrNull() ?: 1).coerceAtLeast(1)
        val hour = (rule.hour.toIntOrNull() ?: 0).coerceIn(0, 23)
        val minute = (rule.minute.toIntOrNull() ?: 0).coerceIn(0, 59)
        arr.put(JSONObject().apply {
            put("sec", sec)
            put("hour", hour)
            put("minute", minute)
        })
    }
    return arr.toString()
}

private const val TOKEN_COUNTDOWN = "{倒计时}"
private const val TOKEN_ELAPSED = "{正计时}"

private fun alignExpandedTimerWithStatus(stages: MutableList<StageCustomState>): Int {
    var changed = 0
    stages.indices.forEach { index ->
        val stage = stages[index]
        val statusKind = detectTimerKind(stage.tplB.trim())
        val title = stage.hintTitle.trim()
        val subtitle = stage.hintSubtitle.trim()
        val titleKind = detectTimerKind(title)
        val subtitleKind = detectTimerKind(subtitle)
        var updated = stage
        if ((statusKind == -1 || statusKind == 1) && (titleKind == -1 || titleKind == 1) && statusKind != titleKind) {
            updated = updated.copy(hintTitle = forceTimerKind(title, statusKind))
            changed++
        }
        if ((statusKind == -1 || statusKind == 1) && (subtitleKind == -1 || subtitleKind == 1) && statusKind != subtitleKind) {
            updated = updated.copy(hintSubtitle = forceTimerKind(subtitle, statusKind))
            changed++
        }
        if (updated != stage) stages[index] = updated
    }
    return changed
}

private fun alignStatusTimerWithExpanded(stages: MutableList<StageCustomState>): Int {
    var changed = 0
    stages.indices.forEach { index ->
        val stage = stages[index]
        val expandedKind = detectExpandedTimerKind(stage.hintTitle.trim(), stage.hintSubtitle.trim())
        val statusKind = detectTimerKind(stage.tplB.trim())
        if ((expandedKind == -1 || expandedKind == 1) && (statusKind == -1 || statusKind == 1) && expandedKind != statusKind) {
            stages[index] = stage.copy(tplB = forceTimerKind(stage.tplB.trim(), expandedKind))
            changed++
        }
    }
    return changed
}

private fun detectExpandedTimerKind(hintTitle: String, hintSubtitle: String): Int {
    val titleKind = detectTimerKind(hintTitle)
    if (titleKind == -1 || titleKind == 1) return titleKind
    val subtitleKind = detectTimerKind(hintSubtitle)
    if (subtitleKind == -1 || subtitleKind == 1) return subtitleKind
    return 0
}

private fun detectTimerKind(text: String): Int {
    if (text.isBlank()) return 0
    val hasCountdown = text.contains(TOKEN_COUNTDOWN)
    val hasElapsed = text.contains(TOKEN_ELAPSED)
    if (hasCountdown && hasElapsed) return 2
    if (hasCountdown) return -1
    if (hasElapsed) return 1
    return 0
}

private fun forceTimerKind(text: String, targetKind: Int): String {
    if (targetKind >= 0) return text.replace(TOKEN_COUNTDOWN, TOKEN_ELAPSED)
    return text.replace(TOKEN_ELAPSED, TOKEN_COUNTDOWN)
}

private enum class HolidaySelectionGroup { Holiday, Workswap }

@Composable
private fun HolidayTab(
    activity: MainActivity,
    state: HolidayComposeState,
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
) {
    val scope = rememberCoroutineScope()
    var showYearDialog by remember { mutableStateOf(false) }
    var showClearYearDialog by remember { mutableStateOf(false) }
    var holidayEditEntry by remember { mutableStateOf<HolidayManager.HolidayEntry?>(null) }
    var holidayDraft by remember { mutableStateOf<HolidayDraft?>(null) }
    var showHolidayEditDialog by remember { mutableStateOf(false) }
    var workswapEditEntry by remember { mutableStateOf<HolidayManager.HolidayEntry?>(null) }
    var workswapDraft by remember { mutableStateOf<WorkSwapDraft?>(null) }
    var showWorkswapEditDialog by remember { mutableStateOf(false) }
    val holidaySelection = remember { IndexSelectionState() }
    val workswapSelection = remember { IndexSelectionState() }
    var pendingDeleteGroup by remember { mutableStateOf<HolidaySelectionGroup?>(null) }
    val maxWeek = remember(state.year) { activity.uiReadTotalWeekFromCourseData().coerceAtLeast(1) }
    val activeSelection = when {
        holidaySelection.active -> holidaySelection
        workswapSelection.active -> workswapSelection
        else -> null
    }
    BindPageSelection(
        active = activeSelection != null,
        count = activeSelection?.indices?.size ?: 0,
        onSelectAll = {
            when {
                holidaySelection.active -> {
                    workswapSelection.clear()
                    holidaySelection.selectAll(state.holidayEntries.size)
                }
                workswapSelection.active -> {
                    holidaySelection.clear()
                    workswapSelection.selectAll(state.workswapEntries.size)
                }
            }
        },
        onDelete = {
            pendingDeleteGroup = when {
                holidaySelection.active -> HolidaySelectionGroup.Holiday
                workswapSelection.active -> HolidaySelectionGroup.Workswap
                else -> null
            }
        },
        onCancel = {
            holidaySelection.clear()
            workswapSelection.clear()
        },
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                withExtraPadding(
                    pagePadding,
                    horizontal = 16.dp,
                    vertical = 8.dp,
                )
            ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Hint(
            activity = activity,
            dismissKey = "hint_holiday_overview",
            text = "节假日当天不发课前提醒；调休工作日按指定周次及星期发提醒。",
        )
        PreferenceGroup(first = true) {
            ArrowPreference(
                title = "年份",
                endActions = { PreferenceValue(state.year.toString()) },
                onClick = { showYearDialog = true },
            )
            ArrowPreference(
                title = "网络获取",
                summary = "获取 ${state.year} 年节假日与调休数据",
                onClick = {
                    scope.launch {
                        Toast.makeText(activity, "正在获取...", Toast.LENGTH_SHORT).show()
                        val result = withContext(Dispatchers.IO) { fetchHolidayEntries(state.year) }
                        result.error?.let {
                            Toast.makeText(activity, "获取失败：$it", Toast.LENGTH_SHORT).show()
                            return@launch
                        }
                        val entries = result.entries
                        if (entries.isEmpty()) {
                            Toast.makeText(activity, "${state.year}年暂无数据", Toast.LENGTH_SHORT).show()
                            return@launch
                        }
                        HolidayManager.mergeAndSave(activity, state.year, entries)
                        activity.uiSyncHolidayToHook(state.year)
                        entries.forEach { e ->
                            val endDate = if (e.endDate.isNullOrEmpty()) e.date else e.endDate
                            activity.uiRescheduleIfCoversToday(e.date, endDate)
                        }
                        state.loadFrom(activity)
                        Toast.makeText(
                            activity,
                            "获取完成：节假日 ${result.holidayDays} 天，调休 ${result.workswapDays} 天",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
            )
            ArrowPreference(
                title = "清除本年",
                summary = "清除 ${state.year} 年已保存的全部假期和调休数据",
                onClick = { showClearYearDialog = true },
            )
        }

        PreferenceGroup(title = "节假日") {
            if (state.holidayEntries.isEmpty()) {
                BasicComponent(
                    title = "暂无节假日数据",
                )
            } else {
                state.holidayEntries.forEachIndexed { index, entry ->
                    val selecting = holidaySelection.active
                    SelectablePreference(
                        title = "${formatDateRange(entry.date, entry.endDate)}  ${entry.name}",
                        summary = if (entry.isCustom) "自定义节假日" else "API 节假日",
                        selecting = selecting,
                        selected = holidaySelection.contains(index),
                        onClick = {
                            if (selecting) {
                                holidaySelection.toggle(index)
                            } else {
                                workswapSelection.clear()
                                holidayEditEntry = entry
                                holidayDraft = HolidayDraft(
                                    date = entry.date,
                                    endDate = entry.endDate ?: "",
                                    name = entry.name,
                                )
                                showHolidayEditDialog = true
                            }
                        },
                        onLongClick = {
                            if (selecting) {
                                holidaySelection.toggle(index)
                            } else {
                                workswapSelection.clear()
                                holidaySelection.enter(index)
                            }
                        },
                    )
                }
            }
            if (!holidaySelection.active && !workswapSelection.active) {
                ArrowPreference(
                    title = "新增节假日",
                    summary = "添加节假日日期或区间",
                    onClick = {
                        holidayEditEntry = null
                        holidayDraft = HolidayDraft(date = "${state.year}-01-01")
                        showHolidayEditDialog = true
                    },
                )
            }
        }

        PreferenceGroup(
            title = "调休工作日",
            last = true,
        ) {
            if (state.workswapEntries.isEmpty()) {
                BasicComponent(
                    title = "暂无调休工作日数据",
                )
            } else {
                state.workswapEntries.forEachIndexed { index, entry ->
                    val selecting = workswapSelection.active
                    SelectablePreference(
                        title = "${formatDateRange(entry.date, entry.endDate)}  ${entry.name}",
                        summary = "替换为: ${entry.followDesc()}\n" +
                            if (entry.isCustom) "自定义调休" else "API 调休",
                        selecting = selecting,
                        selected = workswapSelection.contains(index),
                        onClick = {
                            if (selecting) {
                                workswapSelection.toggle(index)
                            } else {
                                holidaySelection.clear()
                                workswapEditEntry = entry
                                workswapDraft = WorkSwapDraft(
                                    date = entry.date,
                                    name = entry.name,
                                    followWeek = if (entry.followWeek > 0) entry.followWeek else 1,
                                    followWeekday = if (entry.followWeekday > 0) entry.followWeekday else 1,
                                )
                                showWorkswapEditDialog = true
                            }
                        },
                        onLongClick = {
                            if (selecting) {
                                workswapSelection.toggle(index)
                            } else {
                                holidaySelection.clear()
                                workswapSelection.enter(index)
                            }
                        },
                    )
                }
            }
            if (!holidaySelection.active && !workswapSelection.active) {
                ArrowPreference(
                    title = "新增调休工作日",
                    summary = "添加调休上班日与跟随周次",
                    onClick = {
                        workswapEditEntry = null
                        workswapDraft = WorkSwapDraft(date = "${state.year}-01-01")
                        showWorkswapEditDialog = true
                    },
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    YearPickerDialog(
        show = showYearDialog,
        currentYear = state.year,
        onDismiss = { showYearDialog = false },
        onConfirm = {
            state.year = it
            state.loadFrom(activity)
            showYearDialog = false
        },
    )

    ConfirmDialog(
        visible = showClearYearDialog,
        title = "清除本年",
        message = "将清除 ${state.year} 年已保存的全部假期和调休数据（包括自定义条目）。确定吗？",
        negativeText = "取消",
        positiveText = "清除",
        onDismissRequest = { showClearYearDialog = false },
        onNegativeButton = { showClearYearDialog = false },
        onPositiveButton = {
            showClearYearDialog = false
            val old = HolidayManager.loadEntries(activity, state.year)
            HolidayManager.saveEntries(activity, state.year, ArrayList())
            activity.uiSyncHolidayToHook(state.year)
            old.forEach { e ->
                val end = if (e.endDate.isNullOrEmpty()) e.date else e.endDate
                activity.uiRescheduleIfCoversToday(e.date, end)
            }
            state.loadFrom(activity)
            Toast.makeText(activity, "已清除 ${state.year} 年假期数据", Toast.LENGTH_SHORT).show()
        },
    )

    val deleteSelectionCount = when (pendingDeleteGroup) {
        HolidaySelectionGroup.Holiday -> holidaySelection.indices.size
        HolidaySelectionGroup.Workswap -> workswapSelection.indices.size
        null -> 0
    }
    ConfirmDialog(
        visible = pendingDeleteGroup != null,
        title = if (pendingDeleteGroup == HolidaySelectionGroup.Workswap) "删除调休工作日" else "删除节假日",
        message = if (pendingDeleteGroup != null) "确定删除已选择的 $deleteSelectionCount 项吗？" else null,
        negativeText = "取消",
        positiveText = "删除",
        onDismissRequest = { pendingDeleteGroup = null },
        onNegativeButton = { pendingDeleteGroup = null },
        onPositiveButton = {
            val group = pendingDeleteGroup
            pendingDeleteGroup = null
            if (group != null) {
                val selection = when (group) {
                    HolidaySelectionGroup.Holiday -> holidaySelection
                    HolidaySelectionGroup.Workswap -> workswapSelection
                }
                val source = when (group) {
                    HolidaySelectionGroup.Holiday -> state.holidayEntries
                    HolidaySelectionGroup.Workswap -> state.workswapEntries
                }
                val targets = selection.indices.mapNotNull { index -> source.getOrNull(index) }
                if (targets.isNotEmpty()) {
                    val all = HolidayManager.loadEntries(activity, state.year).toMutableList()
                    when (group) {
                        HolidaySelectionGroup.Holiday -> all.removeIf { e ->
                            targets.any { t ->
                                e.date == t.date &&
                                    (e.endDate ?: "") == (t.endDate ?: "") &&
                                    e.name == t.name &&
                                    e.type == t.type
                            }
                        }
                        HolidaySelectionGroup.Workswap -> all.removeIf { e ->
                            targets.any { t ->
                                e.date == t.date && e.name == t.name && e.type == t.type
                            }
                        }
                    }
                    HolidayManager.saveEntries(activity, state.year, all)
                    activity.uiSyncHolidayToHook(state.year)
                    targets.forEach { target ->
                        when (group) {
                            HolidaySelectionGroup.Holiday -> {
                                val end = if (target.endDate.isNullOrBlank()) target.date else target.endDate
                                activity.uiRescheduleIfCoversToday(target.date, end)
                            }
                            HolidaySelectionGroup.Workswap -> {
                                activity.uiRescheduleIfCoversToday(target.date, null)
                            }
                        }
                    }
                    state.loadFrom(activity)
                    selection.clear()
                    Toast.makeText(
                        activity,
                        if (targets.size == 1) {
                            "已删除「${targets.first().name}」"
                        } else {
                            "已删除 ${targets.size} 项"
                        },
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    selection.clear()
                }
            }
        },
    )

    HolidayEditDialog(
        activity = activity,
        show = showHolidayEditDialog,
        title = if (holidayEditEntry == null) "新增节假日" else "编辑节假日",
        draft = holidayDraft ?: remember(state.year) { HolidayDraft(date = "${state.year}-01-01") },
        onDismiss = { showHolidayEditDialog = false },
        onDismissFinished = {
            holidayDraft = null
            holidayEditEntry = null
        },
        onSave = { save ->
                val isEdit = holidayEditEntry != null
                val name = save.name.trim().ifBlank { "节假日" }
                val all = HolidayManager.loadEntries(activity, state.year).toMutableList()
                holidayEditEntry?.let { old ->
                    all.removeIf { e ->
                        e.date == old.date &&
                            (e.endDate ?: "") == (old.endDate ?: "") &&
                            e.name == old.name &&
                            e.type == old.type
                    }
                }
                all += HolidayManager.HolidayEntry(
                    save.date,
                    save.endDate,
                    name,
                    HolidayManager.TYPE_HOLIDAY,
                    true,
                )
                all.sortBy { it.date }
                HolidayManager.saveEntries(activity, state.year, all)
                activity.uiSyncHolidayToHook(state.year)
                val endDate = if (save.endDate.isBlank()) save.date else save.endDate
                activity.uiRescheduleIfCoversToday(save.date, endDate)
                holidayEditEntry?.let { old ->
                    activity.uiRescheduleIfCoversToday(old.date, if (old.endDate.isNullOrEmpty()) old.date else old.endDate)
                }
                state.loadFrom(activity)
                showHolidayEditDialog = false
                Toast.makeText(
                    activity,
                    if (isEdit) "已更新节假日" else "已新增节假日",
                    Toast.LENGTH_SHORT
                ).show()
        },
    )

    WorkswapEditDialog(
        activity = activity,
        show = showWorkswapEditDialog,
        title = if (workswapEditEntry == null) "新增调休工作日" else "编辑调休工作日",
        draft = workswapDraft ?: remember(state.year) { WorkSwapDraft(date = "${state.year}-01-01") },
        maxWeek = maxWeek,
        onDismiss = { showWorkswapEditDialog = false },
        onDismissFinished = {
            workswapDraft = null
            workswapEditEntry = null
        },
        onSave = { save ->
                val isEdit = workswapEditEntry != null
                val name = save.name.trim().ifBlank { "调休工作日" }
                val all = HolidayManager.loadEntries(activity, state.year).toMutableList()
                workswapEditEntry?.let { old ->
                    all.removeIf { e -> e.date == old.date && e.name == old.name && e.type == old.type }
                }
                val entry = HolidayManager.HolidayEntry(
                    save.date,
                    "",
                    name,
                    HolidayManager.TYPE_WORKSWAP,
                    true,
                )
                entry.followWeek = save.followWeek.coerceIn(1, maxWeek)
                entry.followWeekday = save.followWeekday.coerceIn(1, 7)
                all += entry
                all.sortBy { it.date }
                HolidayManager.saveEntries(activity, state.year, all)
                activity.uiSyncHolidayToHook(state.year)
                activity.uiRescheduleIfCoversToday(save.date, null)
                workswapEditEntry?.let { old -> activity.uiRescheduleIfCoversToday(old.date, null) }
                state.loadFrom(activity)
                showWorkswapEditDialog = false
                Toast.makeText(
                    activity,
                    if (isEdit) "已更新调休工作日" else "已新增调休工作日",
                    Toast.LENGTH_SHORT
                ).show()
        },
    )
}

private data class FetchHolidayResult(
    val entries: List<HolidayManager.HolidayEntry>,
    val holidayDays: Int,
    val workswapDays: Int,
    val error: String? = null,
)

private fun fetchHolidayEntries(year: Int): FetchHolidayResult {
    return try {
        val url = URL("https://unpkg.com/holiday-calendar@1.3.0/data/CN/$year.json")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "XiaoaiIsland/1.0")
        }
        val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        conn.disconnect()
        val entries = HolidayManager.parseApiResponse(text)
        var holidayDays = 0
        var workswapDays = 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        entries.forEach { e ->
            val days = if (e.endDate.isNullOrBlank()) {
                1
            } else {
                try {
                    val d1 = sdf.parse(e.date) ?: return@forEach
                    val d2 = sdf.parse(e.endDate) ?: return@forEach
                    ((d2.time - d1.time) / 86_400_000L).toInt() + 1
                } catch (_: Exception) {
                    1
                }
            }
            if (e.type == HolidayManager.TYPE_HOLIDAY) holidayDays += days else workswapDays += days
        }
        FetchHolidayResult(entries = entries, holidayDays = holidayDays, workswapDays = workswapDays)
    } catch (e: Exception) {
        FetchHolidayResult(entries = emptyList(), holidayDays = 0, workswapDays = 0, error = e.message ?: "未知错误")
    }
}

@Composable
private fun YearPickerDialog(
    show: Boolean,
    currentYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var year by remember(currentYear, show) { mutableIntStateOf(currentYear.coerceIn(2020, 2099)) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = "选择年份",
        onDismissRequest = onDismiss,
    ) {
        NumberPicker(
            value = year,
            onValueChange = { year = it },
            range = 2020..2099,
            label = { it.toString() },
            modifier = Modifier.fillMaxWidth(),
            colors = pickerColors,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(year) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

private fun parseIsoDate(isoDate: String): Triple<Int, Int, Int> {
    val now = Calendar.getInstance()
    val defaultY = now.get(Calendar.YEAR)
    val defaultM = now.get(Calendar.MONTH) + 1
    val defaultD = now.get(Calendar.DAY_OF_MONTH)
    val parts = isoDate.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: defaultY
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: defaultM).coerceIn(1, 12)
    val d = (parts.getOrNull(2)?.toIntOrNull() ?: defaultD).coerceAtLeast(1)
    return Triple(y, m, d)
}

private fun formatIsoDate(year: Int, month: Int, day: Int): String {
    return "%04d-%02d-%02d".format(year, month, day)
}

private fun daysInMonth(year: Int, month: Int): Int {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

@Composable
private fun MiuixDatePickerDialog(
    title: String,
    show: Boolean,
    initialDate: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val parsed = remember(initialDate) { parseIsoDate(initialDate) }
    var year by remember(initialDate, show) { mutableIntStateOf(parsed.first.coerceIn(2020, 2099)) }
    var month by remember(initialDate, show) { mutableIntStateOf(parsed.second.coerceIn(1, 12)) }
    var day by remember(initialDate, show) { mutableIntStateOf(parsed.third) }
    val maxDay = remember(year, month) { daysInMonth(year, month) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    if (day > maxDay) day = maxDay

    RetainedGlassDialog(

        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberPicker(
                value = year,
                onValueChange = { year = it },
                range = 2020..2099,
                label = { it.toString() },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
            NumberPicker(
                value = month,
                onValueChange = { month = it },
                range = 1..12,
                label = { "%02d".format(it) },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
            NumberPicker(
                value = day.coerceIn(1, maxDay),
                onValueChange = { day = it.coerceIn(1, maxDay) },
                range = 1..maxDay,
                label = { "%02d".format(it) },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(formatIsoDate(year, month, day.coerceIn(1, maxDay))) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun MiuixTimePickerDialog(
    title: String,
    show: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    var hour by remember(initialHour, show) { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var minute by remember(initialMinute, show) { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberPicker(
                value = hour,
                onValueChange = { hour = it },
                range = 0..23,
                label = { "%02d".format(it) },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
            NumberPicker(
                value = minute,
                onValueChange = { minute = it },
                range = 0..59,
                label = { "%02d".format(it) },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(hour, minute) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun MiuixSectionPickerDialog(
    title: String,
    show: Boolean,
    initialSec: Int,
    minSec: Int = 1,
    maxSec: Int = 30,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val lower = minSec.coerceAtLeast(1)
    val upper = maxOf(maxSec, initialSec, lower)
    var section by remember(initialSec, lower, upper, show) { mutableIntStateOf(initialSec.coerceIn(lower, upper)) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        NumberPicker(
            value = section,
            onValueChange = { section = it },
            range = lower..upper,
            label = { "第${it}节" },
            modifier = Modifier.fillMaxWidth(),
            colors = pickerColors,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(section) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun MiuixDurationPickerDialog(
    title: String,
    show: Boolean,
    initialValue: Int,
    initialUnit: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit,
) {
    val unitEntries = listOf("秒" to "s", "分" to "m", "时" to "h")
    val initialUnitIndex = unitEntries.indexOfFirst { it.second == normalizeTimeoutUnit(initialUnit) }
        .takeIf { it >= 0 } ?: 1
    var value by remember(initialValue, show) { mutableIntStateOf(initialValue.coerceIn(1, 999)) }
    var unitIndex by remember(initialUnitIndex, show) { mutableIntStateOf(initialUnitIndex) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NumberPicker(
                value = value,
                onValueChange = { value = it.coerceIn(1, 999) },
                range = 1..999,
                label = { it.toString() },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
            NumberPicker(
                value = unitIndex,
                onValueChange = { unitIndex = it.coerceIn(0, unitEntries.lastIndex) },
                range = 0..unitEntries.lastIndex,
                label = { idx -> unitEntries[idx].first },
                modifier = Modifier.weight(1f),
                colors = pickerColors,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(value, unitEntries[unitIndex].second) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun MiuixNumberPickerDialog(
    title: String,
    show: Boolean,
    initialValue: Int,
    minValue: Int = 0,
    maxValue: Int = 60,
    label: (Int) -> String = { "$it 分钟" },
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val range = minValue..maxOf(minValue, maxValue)
    var selected by remember(initialValue, range, show) { mutableIntStateOf(initialValue.coerceIn(range)) }
    val pickerColors = NumberPickerDefaults.colors(
        selectedTextColor = MiuixTheme.colorScheme.primary,
        unselectedTextColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f),
    )
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        NumberPicker(
            value = selected,
            onValueChange = { selected = it.coerceIn(range) },
            range = range,
            label = label,
            modifier = Modifier.fillMaxWidth(),
            colors = pickerColors,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onConfirm(selected) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

@Composable
private fun HolidayEditDialog(
    activity: MainActivity,
    show: Boolean,
    title: String,
    draft: HolidayDraft,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    onSave: (HolidayDraft) -> Unit,
) {
    var form by remember(draft) { mutableStateOf(draft.copy()) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (!show) {
            showStartPicker = false
            showEndPicker = false
        }
    }
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) {
        Column {
            SelectorEntryButton(
                text = "开始日期: ${form.date}",
                onClick = { showStartPicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            SelectorEntryButton(
                text = "结束日期: ${if (form.endDate.isBlank()) "仅当天" else form.endDate}",
                onClick = { showEndPicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            top.yukonga.miuix.kmp.basic.TextField(
                value = form.name,
                onValueChange = { form = form.copy(name = it) },
                label = "名称（如：春节、放假）",
                modifier = Modifier.fillMaxWidth(),
                textStyle = MiuixTheme.textStyles.main.copy(color = MiuixTheme.colorScheme.onSurface),
                singleLine = true,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onSave(form) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
    MiuixDatePickerDialog(
        title = "选择开始日期",
        show = showStartPicker,
        initialDate = form.date,
        onDismiss = { showStartPicker = false },
        onConfirm = {
            form = form.copy(date = it)
            showStartPicker = false
        },
    )
    MiuixDatePickerDialog(
        title = "选择结束日期",
        show = showEndPicker,
        initialDate = if (form.endDate.isBlank()) form.date else form.endDate,
        onDismiss = { showEndPicker = false },
        onConfirm = {
            form = form.copy(endDate = it)
            showEndPicker = false
        },
    )
}

@Composable
private fun WorkswapEditDialog(
    activity: MainActivity,
    show: Boolean,
    title: String,
    draft: WorkSwapDraft,
    maxWeek: Int,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    onSave: (WorkSwapDraft) -> Unit,
) {
    var form by remember(draft) { mutableStateOf(draft.copy()) }
    var showDatePicker by remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (!show) showDatePicker = false
    }
    val weekEntries = remember(maxWeek) {
        (1..maxWeek.coerceAtLeast(1)).map { week ->
            "第 $week 周"
        }
    }
    val weekdayEntries = remember {
        listOf(
            "周一",
            "周二",
            "周三",
            "周四",
            "周五",
            "周六",
            "周日",
        )
    }
    RetainedGlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = title,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) {
        Column {
            SelectorEntryButton(
                text = "选择日期: ${form.date}",
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            top.yukonga.miuix.kmp.basic.TextField(
                value = form.name,
                onValueChange = { form = form.copy(name = it) },
                label = "名称（如：补周一课）",
                modifier = Modifier.fillMaxWidth(),
                textStyle = MiuixTheme.textStyles.main.copy(color = MiuixTheme.colorScheme.onSurface),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("当天按以下周次/星期的课表上课：", style = MiuixTheme.textStyles.body2)
            Spacer(modifier = Modifier.height(6.dp))
            GlassDropdownPreference(
                title = "周次",
                items = weekEntries,
                selectedIndex = form.followWeek.coerceIn(1, maxWeek.coerceAtLeast(1)) - 1,
                backdrop = LocalPageBackdrop.current,
                onSelectedIndexChange = {
                    form = form.copy(followWeek = it + 1)
                },
            )
            GlassDropdownPreference(
                title = "星期",
                items = weekdayEntries,
                selectedIndex = form.followWeekday.coerceIn(1, 7) - 1,
                backdrop = LocalPageBackdrop.current,
                onSelectedIndexChange = {
                    form = form.copy(followWeekday = it + 1)
                },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                onClick = onDismiss,
            ) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                onClick = { onSave(form) },
            ) {
                Text("确定", style = MiuixTheme.textStyles.button)
            }
        }
    }
    MiuixDatePickerDialog(
        title = "选择日期",
        show = showDatePicker,
        initialDate = form.date,
        onDismiss = { showDatePicker = false },
        onConfirm = {
            form = form.copy(date = it)
            showDatePicker = false
        },
    )
}

@Composable
private fun SelectorEntryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArrowPreference(
        title = text,
        modifier = modifier,
        onClick = onClick,
    )
}

private fun formatShortDate(isoDate: String?): String {
    if (isoDate.isNullOrBlank() || isoDate.length < 10) return isoDate ?: ""
    return try {
        val m = isoDate.substring(5, 7).toInt()
        val d = isoDate.substring(8, 10).toInt()
        "$m/$d"
    } catch (_: Exception) {
        isoDate
    }
}

private fun formatDateRange(startDate: String?, endDate: String?): String {
    val start = startDate?.trim().orEmpty()
    val end = endDate?.trim().orEmpty()
    if (start.isBlank()) return ""
    if (end.isBlank() || end == start) return formatShortDate(start)
    return "${formatShortDate(start)}–${formatShortDate(end)}"
}

@Composable
private fun AboutTab(
    activity: MainActivity,
    state: AboutComposeState,
    modifier: Modifier = Modifier,
    pagePadding: PaddingValues = PaddingValues(0.dp),
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                withExtraPadding(
                    pagePadding,
                    horizontal = 16.dp,
                    vertical = 8.dp,
                )
            ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        PreferenceGroup(first = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.mipmap.ic_launcher),
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "课程表超级岛",
                        style = MiuixTheme.textStyles.title4,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.version,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier.clickable { activity.uiOpenUrl(RELEASES_URL) },
                    )
                }
            }
        }
        PreferenceGroup(last = false) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ArrowPreference(
                    title = "版本",
                    endActions = { PreferenceValue(state.version) },
                    onClick = { activity.uiOpenUrl(RELEASES_URL) },
                )
                ArrowPreference(
                    title = "作者",
                    summary = "Mercury",
                    onClick = { activity.uiOpenAuthorPage() },
                )
                SwitchPreference(
                    title = "隐藏桌面图标",
                    checked = state.hideIcon,
                    onCheckedChange = {
                        state.hideIcon = it
                        activity.uiSetHideIconEnabled(it)
                    },
                )
                SwitchPreference(
                    title = "莫奈取色",
                    checked = state.monetEnabled,
                    onCheckedChange = {
                        state.monetEnabled = it
                        activity.uiSetMonetEnabled(it)
                    },
                )
                SwitchPreference(
                    title = "预测性返回",
                    checked = state.predictiveBackEnabled,
                    onCheckedChange = {
                        state.predictiveBackEnabled = it
                        activity.uiSetPredictiveBackEnabled(it)
                    },
                )
            }
        }
        PreferenceGroup(
            title = "引用",
            last = false,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OpenSourceRefs.list.forEach { ref ->
                    ArrowPreference(
                        title = ref.name,
                        summary = ref.license,
                        onClick = { activity.uiOpenUrl(ref.link) },
                    )
                }
            }
        }
        PreferenceGroup(
            title = "致谢",
            last = true,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OpenSourceRefs.acknowledgements.forEach { ref ->
                    ArrowPreference(
                        title = ref.name,
                        summary = "${ref.license} | UI参考",
                        onClick = { activity.uiOpenUrl(ref.link) },
                    )
                }
            }
        }
    }
}

