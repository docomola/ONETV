package dev.margbug.mydouyin.tv.ui

import android.os.Build
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import dev.margbug.mydouyin.tv.R
import dev.margbug.mydouyin.tv.core.Aspect
import dev.margbug.mydouyin.tv.core.ChannelKind
import dev.margbug.mydouyin.tv.core.ChannelTab
import dev.margbug.mydouyin.tv.core.FeedPage
import dev.margbug.mydouyin.tv.core.FilterGroup
import dev.margbug.mydouyin.tv.core.MediaCard
import dev.margbug.mydouyin.tv.core.Mode
import dev.margbug.mydouyin.tv.core.ModeInfo
import dev.margbug.mydouyin.tv.remote.RemoteState
import dev.margbug.mydouyin.tv.remote.UiIntent
import dev.margbug.mydouyin.tv.ui.theme.DarkTvPalette
import dev.margbug.mydouyin.tv.ui.theme.Glyph
import dev.margbug.mydouyin.tv.ui.theme.GlyphIcon
import dev.margbug.mydouyin.tv.ui.theme.LocalAccent
import dev.margbug.mydouyin.tv.ui.theme.LocalTvPalette
import dev.margbug.mydouyin.tv.ui.theme.TvColors
import dev.margbug.mydouyin.tv.ui.theme.TvDims
import dev.margbug.mydouyin.tv.ui.theme.TvIcons

// ONETV's own TV skin: flat charcoal background, brand-blue focus accent, banner-style channel switcher.
/** Brand blue of the "TV" half of the ONETV wordmark; used for every accent (selection, focus ring, tabs). */
internal val OneTvBlue = Color(0xFF0073E9)
/** Legacy name kept as an alias: the accent used to be teal, it is now the ONETV brand blue everywhere. */
internal val OneTvTeal = OneTvBlue
internal val OneTvGround = Color(0xFF0B0E14)
private val OneTvSurface = Color(0xFF151922)
private val OneTvSurfaceHigh = Color(0xFF1D2330)
private val OneTvText = Color(0xFFF3F5F9)
private val OneTvTextDim = Color(0xFF9AA3B2)
private val OneTvTopBarInk = Color(0xFFAEB6C2)

// Top bar metrics shared with the home category bar.
private val TopBarLogoHeight = 30.dp
private val TopBarLogoWidth = TopBarLogoHeight * (1023f / 296f)
private val TopBarMenuWidth = 42.dp
private val TopBarLogoGap = 12.dp
private val TopBarTabsGap = 22.dp
private val TopNavTabInset = 13.dp
/** Left edge of the ONETV wordmark (44 inset + ≡ + gap); the home category chips start here too. */
private val OneTvCategoryIndent = 44.dp + TopBarMenuWidth + TopBarLogoGap

internal val OneTvPalette = DarkTvPalette.copy(
    ground = OneTvGround,
    surface = OneTvSurface,
    surfaceHigh = OneTvSurfaceHigh,
    text = OneTvText,
    textDim = OneTvTextDim,
    textFaint = Color(0xFF6C7585),
    focusRing = OneTvBlue,
    focusFill = Color(0xFF10294A),
    focusText = Color.White,
    focusPillFill = OneTvBlue,
    focusPillText = Color.White,
    scrim = Color(0xE605070B),
)

/** Chips wear a white ring when focused so a focused selected chip still reads as focused. */
private val OneTvChipPalette = OneTvPalette.copy(focusRing = Color(0xFFE9FFFB))

/** Top-right action buttons (搜索 / 继续观看 / 设置) use the brand blue for focus + selection instead of teal. */
private val OneTvActionPalette = OneTvPalette.copy(focusRing = OneTvBlue)

/** One entry of the channel switcher sidebar. */
internal data class OneTvChannelSpec(val mode: Mode, val label: String, val color: Color)

private val OneTvFeaturedModes = listOf(Mode.BILI, Mode.DOUYIN, Mode.TVBOX, Mode.LIVE, Mode.YOUTUBE)

private fun oneTvChannelColor(mode: Mode): Color = when (mode) {
    Mode.BILI -> Color(0xFFFB7299)
    Mode.DOUYIN -> Color(0xFF0B0B0E)
    Mode.TVBOX -> Color(0xFF7C5CFF)
    Mode.LIVE -> Color(0xFF10B981)
    Mode.YOUTUBE -> Color(0xFFFF0033)
    Mode.HONGGUO -> Color(0xFFFF4D3D)
    Mode.RENREN -> Color(0xFF0A84FF)
    Mode.TIKTOK -> Color(0xFF101216)
    Mode.FANQIE -> Color(0xFFFA541C)
    Mode.XIMALAYA -> Color(0xFFF86442)
    Mode.WEREAD -> Color(0xFF1E88E5)
    Mode.DONGPIAN -> Color(0xFF6366F1)
    else -> Color(mode.fallbackAccent)
}

private fun oneTvChannelLabel(mode: Mode, info: ModeInfo): String = when (mode) {
    Mode.LIVE -> "直播"
    else -> info.label
}

/** Visible channels in the order of the design: the five banner cards first, then every other mode. */
internal fun oneTvChannelSpecs(vm: AppViewModel): List<OneTvChannelSpec> {
    val visible = ModeGroup.visibleModes(vm.hiddenModes, vm.modes)
    val ordered = OneTvFeaturedModes.filter { it in visible } + visible.filter { it !in OneTvFeaturedModes }
    return ordered.map { m -> OneTvChannelSpec(m, oneTvChannelLabel(m, vm.modeInfo(m)), oneTvChannelColor(m)) }
}

private fun blendWithBlack(color: Color, factor: Float): Color =
    Color(red = color.red * factor, green = color.green * factor, blue = color.blue * factor, alpha = 1f)

/**
 * The ONETV TV shell shared by every mode: replaces the old collapsible rail layout with a top
 * navigation bar (ONETV logo, the mode's channels, 搜索 / 继续观看 / 设置), the mode's own panes
 * underneath and a channel switcher in a frameless sidebar that floats over the blurred, dimmed
 * page when the hamburger is pressed.
 */
@Composable
internal fun OneTvShell(
    vm: AppViewModel,
    railFocus: FocusRequester,
    contentFocus: FocusRequester,
    blocked: Boolean,
) {
    CompositionLocalProvider(
        LocalAccent provides OneTvTeal,
        LocalTvPalette provides OneTvPalette,
    ) {
        var sidebarOpen by rememberSaveable { mutableStateOf(false) }
        var prevRemote by remember { mutableStateOf(vm.remote) }
        LaunchedEffect(sidebarOpen) { Log.i("ONETV", "sidebarOpen=$sidebarOpen mode=${vm.mode.id} page=${vm.page} remote=${vm.remote}") }
        LaunchedEffect(vm.page) { Log.i("ONETV", "page=${vm.page} channel=${vm.channelId} mode=${vm.mode.id}") }

        // The activity hands BACK to the remote machine first: inside the content it moves BrowseContent
        // to BrowseRail, which is also how we notice a BACK pressed while the sidebar is up.
        LaunchedEffect(vm.remote, vm.page) {
            val changed = vm.remote != prevRemote
            prevRemote = vm.remote
            if (!changed) return@LaunchedEffect
            when {
                sidebarOpen && vm.remote == RemoteState.BrowseRail -> {
                    sidebarOpen = false
                    withFrameNanos { }
                    runCatching { railFocus.requestFocus() }
                }
                !sidebarOpen && vm.remote == RemoteState.BrowseRail && vm.page != Page.FEED -> {
                    // BACK on 设置 / 搜索 / 继续观看 / 桌面伴侣 returns to the feed instead of leaving the page up.
                    vm.showPage(Page.FEED)
                    vm.intent(UiIntent.EnterContent)
                }
            }
        }

        // FOCUS_FIRST is consumed by the first card of the grid (or by the content area on other pages).
        LaunchedEffect(vm.restoreFocusKey, vm.page, vm.channelId, blocked, sidebarOpen) {
            if (blocked || sidebarOpen || vm.restoreFocusKey != FOCUS_FIRST) return@LaunchedEffect
            if (vm.mode == Mode.BILI && vm.page == Page.FEED && vm.channelId == "home") {
                repeat(8) { withFrameNanos { } }
                if (vm.restoreFocusKey == FOCUS_FIRST && vm.mode == Mode.BILI && vm.page == Page.FEED && vm.channelId == "home") {
                    if (runCatching { contentFocus.requestFocus() }.getOrDefault(false) && vm.restoreFocusKey == FOCUS_FIRST) {
                        vm.restoreFocusKey = null
                    }
                }
            } else {
                withFrameNanos { }
                if (runCatching { contentFocus.requestFocus() }.getOrDefault(false) && vm.restoreFocusKey == FOCUS_FIRST) {
                    vm.restoreFocusKey = null
                }
            }
        }

        fun pickChannel(m: Mode) {
            Log.i("ONETV", "pickChannel ${m.id}")
            sidebarOpen = false
            vm.chooseMode(m)
            vm.intent(UiIntent.ModeChosen)
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(OneTvGround)
                .focusProperties { if (blocked || sidebarOpen) onEnter = { cancelFocusChange() } }
                .focusGroup(),
        ) {
            val blurMain = sidebarOpen && Build.VERSION.SDK_INT >= 31
            Column(
                Modifier
                    .fillMaxSize()
                    .then(if (blurMain) Modifier.blur(22.dp) else Modifier),
            ) {
                OneTvTopBar(vm, railFocus, enabled = !sidebarOpen, onMenu = { sidebarOpen = true })
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .focusRequester(contentFocus)
                        .focusRestorer()
                        .onFocusChanged { if (it.hasFocus) vm.intent(UiIntent.FocusedContent) }
                        .focusGroup(),
                ) {
                    OneTvPageContent(vm)
                }
            }
            if (sidebarOpen) {
                ChannelSidebar(vm, onClose = { Log.i("ONETV", "sidebar close"); sidebarOpen = false }, onPicked = ::pickChannel)
            }
        }
    }
}

// ------------------------------------------------------------------ top bar

@Composable
private fun OneTvTopBar(vm: AppViewModel, railFocus: FocusRequester, enabled: Boolean, onMenu: () -> Unit) {
    val channels = vm.channels.valueOrNull.orEmpty()
    Row(
        Modifier.fillMaxWidth().padding(start = 44.dp, end = 44.dp, top = 12.dp, bottom = 2.dp).height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarMenuButton(railFocus, enabled, onClick = { Log.i("ONETV", "menu click"); onMenu() })
        Spacer(Modifier.width(TopBarLogoGap))
        // Official ONETV wordmark (white ONE + blue TV on dark UI, black ONE + blue TV on light UI).
        // 30dp tall so its cap height matches the 19sp channel tabs.
        Image(
            painter = painterResource(if (TvColors.isDark) R.drawable.onetv_logo_dark else R.drawable.onetv_logo_light),
            contentDescription = "ONETV",
            modifier = Modifier.height(TopBarLogoHeight).width(TopBarLogoWidth),
        )
        Spacer(Modifier.width(TopBarTabsGap))
        if (vm.page == Page.SETTINGS) {
            // 设置页: the channel tabs give way to the settings categories (通用与播放 / 弹幕与字幕 / 平台管理 / 平台与账号).
            val category = vm.settingsCategory
            val catRequesters = remember { SettingsCategory.entries.associateWith { FocusRequester() } }
            LaunchedEffect(vm.pendingSettingsCategoryFocus) {
                val target = vm.pendingSettingsCategoryFocus ?: return@LaunchedEffect
                repeat(3) {
                    withFrameNanos { }
                    if (runCatching { catRequesters.getValue(target).requestFocus() }.getOrDefault(false)) {
                        vm.pendingSettingsCategoryFocus = null
                        return@LaunchedEffect
                    }
                }
                vm.pendingSettingsCategoryFocus = null
            }
            LazyRow(
                modifier = Modifier.weight(1f).focusRestorer(catRequesters.getValue(category)),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(end = 12.dp),
            ) {
                itemsIndexed(SettingsCategory.entries, key = { _, tab -> tab.name }) { _, tab ->
                    TopNavTab(
                        title = tab.title,
                        selected = category == tab,
                        onClick = { vm.settingsCategory = tab },
                        modifier = Modifier.focusRequester(catRequesters.getValue(tab)),
                        onFocus = { focused ->
                            if (focused) {
                                vm.onNonCardContentFocused()
                                vm.settingsCategory = tab
                            }
                        },
                    )
                }
            }
        } else {
            // Scrolls sideways when a mode has more channels than fit; D-pad focus keeps the chosen tab in view.
            LazyRow(
                modifier = Modifier.weight(1f).focusRestorer(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(end = 12.dp),
            ) {
                itemsIndexed(channels, key = { i, tab -> "${tab.id}:$i" }) { _, tab ->
                    TopNavTab(
                        title = tab.title,
                        selected = vm.page == Page.FEED && vm.channelId == tab.id,
                        onClick = {
                            Log.i("ONETV", "tab click ${tab.id}")
                            if (vm.page != Page.FEED || vm.channelId != tab.id) vm.selectChannel(tab)
                            vm.intent(UiIntent.EnterContent)
                        },
                    )
                }
            }
        }
        CompositionLocalProvider(LocalTvPalette provides OneTvActionPalette) {
            TopSearchButton(onClick = { Log.i("ONETV", "search click"); vm.openModeSearch() })
            Spacer(Modifier.width(8.dp))
            TopHistoryButton(selected = vm.page == Page.HISTORY, onClick = {
                Log.i("ONETV", "history click")
                // Keep the remote machine in the content layer so BACK on 继续观看 returns to the feed.
                vm.intent(UiIntent.FocusedContent)
                if (vm.page != Page.HISTORY) vm.showPage(Page.HISTORY)
            })
            Spacer(Modifier.width(8.dp))
            TopSettingsButton(selected = vm.page == Page.SETTINGS, onClick = {
                Log.i("ONETV", "settings click")
                // Keep the remote machine in the content layer so BACK on 设置 returns to the feed.
                vm.intent(UiIntent.FocusedContent)
                if (vm.page != Page.SETTINGS) vm.showPage(Page.SETTINGS)
            })
        }
    }
}

@Composable
private fun TopBarMenuButton(requester: FocusRequester, enabled: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    TvSurface(
        onClick = onClick,
        modifier = Modifier
            .size(TopBarMenuWidth)
            .focusRequester(requester)
            .focusProperties { if (!enabled) onEnter = { cancelFocusChange() } },
        shape = RoundedCornerShape(10.dp),
        container = Color.Transparent,
        focusedContainer = OneTvSurfaceHigh,
        onFocus = { focused = it },
        focusScale = 1.05f,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                imageVector = TvIcons.Menu,
                contentDescription = "切换频道",
                colorFilter = ColorFilter.tint(if (focused) OneTvTeal else OneTvText),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun TopNavTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocus: ((Boolean) -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val ink = when {
        focused || selected -> Color.White
        else -> OneTvTopBarInk
    }
    TvSurface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        container = Color.Transparent,
        focusedContainer = Color(0xFF1B212C),
        onFocus = {
            focused = it
            onFocus?.invoke(it)
        },
        focusScale = 1.03f,
    ) {
        Column(Modifier.padding(horizontal = TopNavTabInset, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = ink,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.width(22.dp).height(3.dp)
                    .background(if (selected) OneTvTeal else Color.Transparent, RoundedCornerShape(2.dp)),
            )
        }
    }
}

@Composable
private fun TopSearchButton(onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    TvSurface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        container = Color(0xFF1A202B),
        focusedContainer = OneTvBlue,
        onFocus = { focused = it },
        focusScale = 1.04f,
    ) {
        val ink = if (focused) Color.White else OneTvText
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            GlyphIcon(Glyph.Search, ink, Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TopHistoryButton(selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val ink = when {
        focused -> Color.White
        selected -> OneTvBlue
        else -> OneTvText
    }
    TvSurface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        container = if (selected) OneTvBlue.copy(alpha = 0.18f) else Color(0xFF1A202B),
        focusedContainer = OneTvBlue,
        onFocus = { focused = it },
        focusScale = 1.04f,
    ) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Image(
                imageVector = TvIcons.History,
                contentDescription = "继续观看",
                colorFilter = ColorFilter.tint(ink),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun TopSettingsButton(selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val ink = when {
        focused -> Color.White
        selected -> OneTvBlue
        else -> OneTvText
    }
    TvSurface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        container = if (selected) OneTvBlue.copy(alpha = 0.18f) else Color(0xFF1A202B),
        focusedContainer = OneTvBlue,
        onFocus = { focused = it },
        focusScale = 1.04f,
    ) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Image(
                imageVector = TvIcons.Settings,
                contentDescription = "设置",
                colorFilter = ColorFilter.tint(ink),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ------------------------------------------------------------------ pages & feed

/** Old panes (设置 / 搜索 / 历史 / 桌面伴侣 / 非首页频道) keep their own layout, inset to line up with the top bar. */
@Composable
private fun OneTvInset(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(start = 44.dp, end = 44.dp, top = 8.dp, bottom = 16.dp)) {
        content()
    }
}

@Composable
private fun OneTvPageContent(vm: AppViewModel) {
    val holder = rememberSaveableStateHolder()
    when (vm.page) {
        Page.SEARCH -> OneTvInset { SearchPane(vm) }
        Page.HISTORY -> OneTvInset { HistoryPane(vm) }
        Page.SETTINGS -> OneTvInset { SettingsPane(vm) }
        Page.COMPANION -> OneTvInset { CompanionPane(vm) }
        Page.FEED -> when (val ch = vm.channels) {
            Load.Loading -> StatusMessage("加载中…")
            is Load.Failed -> ErrorPane(vm, ch.error) { vm.selectMode(vm.mode) }
            is Load.Ready -> {
                val tab = vm.currentChannel()
                when {
                    tab == null -> StatusMessage(if (ch.value.isEmpty()) "这个模式还没有频道" else "选择一个频道")
                    // BILI 首页 keeps the ONETV feed: category pills + 4-column vertical video grid.
                    vm.mode == Mode.BILI && tab.id == "home" && tab.kind != ChannelKind.SOURCES && tab.kind != ChannelKind.DISK -> OneTvHomeFeed(vm, tab)
                    // 我的 / 追剧 / 订阅 / 媒体库 (kind = mine): the account entry that used to live in the old rail sits on top.
                    tab.kind == ChannelKind.MINE || tab.id == "mine" -> OneTvMinePane(vm, tab, holder)
                    // Every other mode keeps its existing pane (filters, shelves, lists), inset to line up with the top bar.
                    else -> OneTvInset {
                        holder.SaveableStateProvider(vm.feedKey(vm.mode, tab.id)) { ChannelPane(vm, tab) }
                    }
                }
            }
        }
    }
}

/** The "mine" channel of any mode: the personal account card on top (was the old rail's 个人 entry), then the channel's own pane. */
@Composable
private fun OneTvMinePane(vm: AppViewModel, tab: ChannelTab, holder: SaveableStateHolder) {
    Column(Modifier.fillMaxSize()) {
        if (modeSupportsAccount(vm.mode, vm.modeInfo())) {
            OneTvAccountCard(vm, Modifier.fillMaxWidth().padding(start = 44.dp, end = 44.dp, top = 6.dp, bottom = 4.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            OneTvInset {
                holder.SaveableStateProvider(vm.feedKey(vm.mode, tab.id)) { ChannelPane(vm, tab) }
            }
        }
    }
}

/** 个人 entry moved from the old rail into the top bar's 我的 tab: shows the signed-in account or starts QR login. */
@Composable
private fun OneTvAccountCard(vm: AppViewModel, modifier: Modifier = Modifier) {
    val info = vm.modeInfo()
    val signedIn = vm.isSignedIn(vm.mode)
    val account = vm.accountName(vm.mode)
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    TvSurface(
        onClick = {
            when {
                signedIn -> vm.openAccount(vm.mode)
                vm.mode == Mode.LIVE -> vm.openPhoneRemote()
                else -> vm.startLogin(vm.mode, preferWeb = false)
            }
        },
        modifier = modifier.height(58.dp),
        shape = shape,
        container = OneTvSurface,
        focusedContainer = OneTvSurfaceHigh,
        onFocus = { focused = it },
        focusScale = 1.0f,
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).background(OneTvTeal.copy(alpha = if (focused) 0.28f else 0.16f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = TvIcons.Person,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(OneTvTeal),
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (signedIn) account.ifBlank { "${info.label} · 已登录" } else "登录 ${info.label}",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                    color = if (focused) Color.White else OneTvText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (signedIn) "个人中心 · 管理账号与切换" else "扫码登录，同步收藏、历史与关注",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = OneTvTextDim,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .background(if (focused) OneTvTeal else OneTvTeal.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 7.dp),
            ) {
                Text(
                    text = if (signedIn) "管理账号" else "去登录",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                    color = if (focused) Color.White else OneTvTeal,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun OneTvHomeFeed(vm: AppViewModel, tab: ChannelTab) {
    val key = vm.feedKey(vm.mode, tab.id)
    val state = vm.feeds[key]
    if (state == null) {
        StatusMessage("加载中…")
        return
    }
    val load = state.load
    // While a new partition loads, the previous grid stays visible so the chosen pill keeps focus.
    val page = load.valueOrNull ?: state.previous.takeIf { load is Load.Loading }
    val items = page?.items.orEmpty().ifEmpty { page?.shelves.orEmpty().flatMap { it.items } }
    val tidGroup = page?.filters.orEmpty().firstOrNull { it.key == "tid" } ?: page?.filters.orEmpty().firstOrNull()
    Column(Modifier.fillMaxSize()) {
        if (tidGroup != null) {
            OneTvCategoryBar(tidGroup, state.filter, vm::setFilter)
        }
        when {
            page == null && load is Load.Failed -> ErrorPane(vm, load.error) { vm.reloadFeed() }
            page == null -> StatusMessage("加载中…")
            items.isEmpty() -> StatusMessage("这里还没有内容")
            else -> OneTvVideoGrid(vm, key, tab, page, items)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OneTvCategoryBar(group: FilterGroup, filter: Map<String, String>, onSelect: (String, String) -> Unit) {
    val current = filter[group.key] ?: group.options.firstOrNull()?.value.orEmpty()
    LazyRow(
        modifier = Modifier.fillMaxWidth().focusRestorer(),
        // Indented so the chips start under the ONETV wordmark.
        contentPadding = PaddingValues(start = OneTvCategoryIndent, end = 44.dp, top = 2.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(group.options, key = { i, opt -> "${opt.value}:$i" }) { _, opt ->
            OneTvChip(
                label = opt.label,
                selected = current == opt.value,
                onClick = {
                    Log.i("ONETV", "chip ${opt.label} ${group.key}=${opt.value} cur=$current")
                    if (current != opt.value) onSelect(group.key, opt.value)
                },
            )
        }
    }
}

@Composable
private fun OneTvChip(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    CompositionLocalProvider(LocalTvPalette provides OneTvChipPalette) {
        TvSurface(
            onClick = onClick,
            modifier = Modifier.semantics { this.selected = selected },
            shape = RoundedCornerShape(50),
            container = if (selected) OneTvBlue else Color(0xFF1A1F29),
            focusedContainer = if (selected) OneTvBlue else Color(0xFF2A313E),
            onFocus = { focused = it },
            focusScale = 1.04f,
        ) {
            val ink = when {
                selected -> Color.White
                focused -> Color.White
                else -> Color(0xFFC7CEDA)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = ink,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OneTvVideoGrid(vm: AppViewModel, key: String, tab: ChannelTab, page: FeedPage, items: List<MediaCard>) {
    val mode = vm.mode
    // A short first page (fewer than a row and a half) asks for the next one right away.
    if (page.hasMore && items.size < 6) LaunchedEffect(key, page.nextCursor) { vm.loadMore(mode, tab.id) }
    val grid = rememberLazyGridState()
    // Infinite scroll: fetch the next page as the grid approaches its end, whether or not D-pad focus is moving.
    if (page.hasMore) {
        LaunchedEffect(grid, key, page.nextCursor, items.size) {
            snapshotFlow {
                val layout = grid.layoutInfo
                layout.totalItemsCount == items.size && nearGridEnd(layout.visibleItemsInfo.lastOrNull()?.index, items.size, 4)
            }.collect { nearEnd ->
                if (nearEnd) vm.loadMore(mode, tab.id)
            }
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides PivotSpec(0.42f)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            state = grid,
            modifier = Modifier.fillMaxSize().focusRestorer(),
            contentPadding = PaddingValues(start = 44.dp, end = 44.dp, top = 2.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            gridItemsIndexed(items, key = { i, c -> "${c.source.id}:${c.id}:$i" }) { i, card ->
                val focusKey = "$key/grid/${card.id}/$i"
                // The familiar MyDouyin card: cover, then its title and byline underneath.
                MediaCardView(
                    card = card,
                    aspect = Aspect.LANDSCAPE,
                    width = null,
                    onClick = { vm.openCard(card, items, key) },
                    onLongClick = if (card.cover.isNotBlank()) ({ vm.openCardMenu(card, focusKey, items, key) }) else null,
                    onFocused = {
                        vm.onCardFocused(card, focusKey, items, key)
                        if (nearGridEnd(i, items.size, 4)) vm.loadMore(mode, tab.id)
                    },
                    restoreFocus = vm.restoreFocusKey == focusKey || (i == 0 && vm.restoreFocusKey == FOCUS_FIRST),
                    onRestored = { vm.restoreFocusKey = null },
                )
            }
        }
    }
}

// ------------------------------------------------------------------ channel sidebar

@Composable
private fun ChannelSidebar(vm: AppViewModel, onClose: () -> Unit, onPicked: (Mode) -> Unit) {
    val specs = remember(vm.modes, vm.hiddenModes) { oneTvChannelSpecs(vm) }
    val requesters = remember(specs.size) { List(specs.size) { FocusRequester() } }
    val currentIdx = specs.indexOfFirst { it.mode == vm.mode }.coerceAtLeast(0)
    val scroll = rememberScrollState()
    // A translucent scrim lets the dimmed (and on Android 12+, blurred) home show through; no panel frame.
    OverlayFrame(
        color = if (Build.VERSION.SDK_INT >= 31) Color(0xA6070A10) else Color(0xC2070A10),
        onClose = onClose,
        alignment = Alignment.CenterStart,
        dismissOnBackdropClick = true,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val topPad = 30.dp
            val titleBlock = 48.dp
            val bottomPad = 18.dp
            val gap = 10.dp
            val visibleCards = 5
            val fitCardH = (maxHeight - topPad - bottomPad - titleBlock - gap * visibleCards) / visibleCards
            val cardW = (maxWidth * 0.27f).coerceIn(236.dp, 340.dp)
            val cardH = (cardW / 3.7f).coerceAtMost(fitCardH.coerceAtLeast(52.dp))
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(cardW + 100.dp)
                    .verticalScroll(scroll)
                    .pointerInput(Unit) { detectTapGestures {} }
                    .padding(start = 64.dp, top = topPad, bottom = bottomPad),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                Text(
                    "切换频道",
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp, fontWeight = FontWeight.Bold),
                    color = OneTvText,
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
                specs.forEachIndexed { i, spec ->
                    key(spec.mode.id) {
                        ChannelSideCard(
                            spec = spec,
                            current = spec.mode == vm.mode,
                            modifier = Modifier.width(cardW).height(cardH).focusRequester(requesters[i]),
                            onClick = { onPicked(spec.mode) },
                        )
                    }
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        repeat(3) {
            withFrameNanos { }
            val ok = runCatching { requesters.getOrNull(currentIdx)?.requestFocus() }.getOrDefault(false)
            Log.i("ONETV", "sidebar focus idx=$currentIdx ok=$ok specs=${specs.map { it.mode.id }}")
            if (ok == true) return@LaunchedEffect
        }
    }
}

@Composable
private fun ChannelSideCard(spec: OneTvChannelSpec, current: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val full = spec.color
    val dim = remember(full) { blendWithBlack(full, 0.42f) }
    val bg = if (focused) full else dim
    val ink = if (focused) Color.White else Color.White.copy(alpha = 0.68f)
    TvSurface(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        container = dim,
        focusedContainer = full,
        onFocus = {
            focused = it
            if (it) Log.i("ONETV", "side card focus ${spec.mode.id}")
        },
        focusScale = 1.045f,
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().border(
                    1.dp,
                    Color.White.copy(alpha = if (focused) 0f else 0.10f),
                    shape,
                ),
            )
            Row(
                Modifier.fillMaxSize().padding(start = 24.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = spec.label,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (current) {
                        Text(
                            text = "当前频道",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                            color = ink.copy(alpha = 0.85f),
                            maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                PlatformLogo(
                    mode = spec.mode,
                    tint = ink,
                    cutout = bg,
                    modifier = Modifier.fillMaxHeight().padding(vertical = 11.dp).aspectRatio(1.18f),
                )
            }
        }
    }
}

// ------------------------------------------------------------------ platform logos (drawn, no bitmaps)

@Composable
private fun PlatformLogo(mode: Mode, tint: Color, cutout: Color, modifier: Modifier = Modifier) {
    when (mode) {
        Mode.BILI -> Canvas(modifier) { drawBiliLogo(tint) }
        Mode.DOUYIN, Mode.TIKTOK -> Canvas(modifier) { drawDouyinLogo(tint) }
        Mode.TVBOX -> Canvas(modifier) { drawClapperLogo(tint, cutout) }
        Mode.LIVE -> Canvas(modifier) { drawLiveLogo(tint) }
        Mode.YOUTUBE -> Canvas(modifier) { drawYouTubeLogo(tint, cutout) }
        Mode.HONGGUO -> Canvas(modifier) { drawHongguoLogo(tint, cutout) }
        Mode.RENREN -> Canvas(modifier) { drawRenrenLogo(tint) }
        Mode.FANQIE -> Canvas(modifier) { drawFanqieLogo(tint, cutout) }
        Mode.XIMALAYA -> Canvas(modifier) { drawXimalayaLogo(tint) }
        Mode.WEREAD -> Canvas(modifier) { drawWeReadLogo(tint) }
        Mode.DONGPIAN -> Canvas(modifier) { drawDongpianLogo(tint) }
        // Any other (plugin) mode gets a generic play tile instead of a bare letter.
        else -> Canvas(modifier) { drawPluginLogo(tint) }
    }
}

private fun DrawScope.drawBiliLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = h * 0.085f
    val tvLeft = w * 0.08f
    val tvTop = h * 0.30f
    val tvW = w * 0.84f
    val tvH = h * 0.60f
    drawLine(tint, Offset(w * 0.28f, h * 0.06f), Offset(w * 0.40f, h * 0.24f), stroke, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.72f, h * 0.06f), Offset(w * 0.60f, h * 0.24f), stroke, StrokeCap.Round)
    drawRoundRect(
        color = tint,
        topLeft = Offset(tvLeft, tvTop),
        size = Size(tvW, tvH),
        cornerRadius = CornerRadius(h * 0.17f),
        style = Stroke(stroke),
    )
    drawLine(tint, Offset(w * 0.37f, tvTop + tvH * 0.34f), Offset(w * 0.37f, tvTop + tvH * 0.60f), h * 0.10f, StrokeCap.Round)
    drawLine(tint, Offset(w * 0.63f, tvTop + tvH * 0.34f), Offset(w * 0.63f, tvTop + tvH * 0.60f), h * 0.10f, StrokeCap.Round)
}

private fun DrawScope.drawMusicNote(color: Color, dx: Float, dy: Float) {
    val w = size.width
    val h = size.height
    val stemX = w * 0.40f + dx
    val sw = h * 0.125f
    drawLine(color, Offset(stemX, h * 0.17f + dy), Offset(stemX, h * 0.64f + dy), sw, StrokeCap.Round)
    drawCircle(color, radius = h * 0.17f, center = Offset(w * 0.31f + dx, h * 0.72f + dy))
    val flag = Path().apply {
        moveTo(stemX, h * 0.18f + dy)
        cubicTo(w * 0.44f + dx, h * 0.42f + dy, w * 0.63f + dx, h * 0.52f + dy, w * 0.86f + dx, h * 0.32f + dy)
    }
    drawPath(flag, color, style = Stroke(sw, cap = StrokeCap.Round))
}

private fun DrawScope.drawDouyinLogo(tint: Color) {
    val w = size.width
    val h = size.height
    drawMusicNote(Color(0xFF25F4EE), -w * 0.05f, -h * 0.035f)
    drawMusicNote(Color(0xFFFE2C55), w * 0.05f, h * 0.035f)
    drawMusicNote(tint, 0f, 0f)
}

private fun DrawScope.drawClapperLogo(tint: Color, cutout: Color) {
    val w = size.width
    val h = size.height
    val bodyLeft = w * 0.10f
    val bodyTop = h * 0.40f
    val bodyW = w * 0.80f
    val bodyH = h * 0.50f
    drawRoundRect(tint, Offset(bodyLeft, bodyTop), Size(bodyW, bodyH), CornerRadius(h * 0.08f))
    val barLeft = w * 0.10f
    val barTop = h * 0.12f
    val barW = w * 0.80f
    val barH = h * 0.20f
    drawRoundRect(tint, Offset(barLeft, barTop), Size(barW, barH), CornerRadius(h * 0.05f))
    for (fx in listOf(0.22f, 0.44f, 0.66f)) {
        drawLine(
            cutout,
            Offset(w * fx, barTop + h * 0.03f),
            Offset(w * (fx + 0.10f), barTop + barH - h * 0.03f),
            h * 0.06f,
            StrokeCap.Butt,
        )
    }
    val tri = Path().apply {
        moveTo(w * 0.42f, bodyTop + bodyH * 0.28f)
        lineTo(w * 0.42f, bodyTop + bodyH * 0.72f)
        lineTo(w * 0.67f, bodyTop + bodyH * 0.50f)
        close()
    }
    drawPath(tri, cutout)
}

private fun DrawScope.drawLiveLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val tri = Path().apply {
        moveTo(w * 0.50f, h * 0.58f)
        lineTo(w * 0.61f, h * 0.95f)
        lineTo(w * 0.39f, h * 0.95f)
        close()
    }
    drawPath(tri, tint)
    val stroke = h * 0.075f
    for (frac in listOf(0.22f, 0.38f)) {
        val rw = w * frac
        val rh = h * frac * 1.15f
        val topLeft = Offset(cx - rw, cy - rh)
        val arcSize = Size(rw * 2, rh * 2)
        drawArc(tint, -52f, 104f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(tint, 128f, 104f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    }
    drawCircle(tint, radius = h * 0.105f, center = Offset(cx, cy))
}

private fun DrawScope.drawYouTubeLogo(tint: Color, cutout: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(tint, Offset(w * 0.04f, h * 0.16f), Size(w * 0.92f, h * 0.68f), CornerRadius(h * 0.22f))
    val tri = Path().apply {
        moveTo(w * 0.42f, h * 0.34f)
        lineTo(w * 0.42f, h * 0.66f)
        lineTo(w * 0.68f, h * 0.50f)
        close()
    }
    drawPath(tri, cutout)
}

/** 红果短剧: the red fruit with two leaves and a play cutout. */
private fun DrawScope.drawHongguoLogo(tint: Color, cutout: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.62f
    val r = h * 0.31f
    drawCircle(tint, radius = r, center = Offset(cx, cy))
    val leaf = h * 0.075f
    drawLine(tint, Offset(cx, cy - r - h * 0.01f), Offset(cx - w * 0.16f, cy - r - h * 0.15f), leaf, StrokeCap.Round)
    drawLine(tint, Offset(cx, cy - r - h * 0.01f), Offset(cx + w * 0.18f, cy - r - h * 0.14f), leaf, StrokeCap.Round)
    val tri = Path().apply {
        moveTo(cx - w * 0.08f, cy - h * 0.10f)
        lineTo(cx - w * 0.08f, cy + h * 0.10f)
        lineTo(cx + w * 0.12f, cy)
        close()
    }
    drawPath(tri, cutout)
}

/** 人人视频: the double play chevron. */
private fun DrawScope.drawRenrenLogo(tint: Color) {
    val w = size.width
    val h = size.height
    fun tri(x0: Float, x1: Float) = Path().apply {
        moveTo(w * x0, h * 0.27f)
        lineTo(w * x0, h * 0.73f)
        lineTo(w * x1, h * 0.50f)
        close()
    }
    drawPath(tri(0.08f, 0.46f), tint)
    drawPath(tri(0.54f, 0.92f), tint)
}

/** 番茄小说: a tomato with a cutout calyx. */
private fun DrawScope.drawFanqieLogo(tint: Color, cutout: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.62f
    val r = h * 0.29f
    drawCircle(tint, radius = r, center = Offset(cx, cy))
    val calyx = Path().apply {
        moveTo(cx, cy - r * 0.86f)
        lineTo(cx - r * 0.44f, cy - r * 0.62f)
        lineTo(cx - r * 0.12f, cy - r * 0.64f)
        lineTo(cx - r * 0.18f, cy - r * 0.34f)
        lineTo(cx, cy - r * 0.50f)
        lineTo(cx + r * 0.18f, cy - r * 0.34f)
        lineTo(cx + r * 0.12f, cy - r * 0.64f)
        lineTo(cx + r * 0.44f, cy - r * 0.62f)
        close()
    }
    drawPath(calyx, cutout)
    drawLine(tint, Offset(cx, cy - r * 0.86f), Offset(cx + w * 0.02f, cy - r - h * 0.10f), h * 0.065f, StrokeCap.Round)
}

/** 喜马拉雅: headphones. */
private fun DrawScope.drawXimalayaLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = h * 0.085f
    val cx = w * 0.5f
    drawArc(
        color = tint,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.30f, h * 0.20f),
        size = Size(w * 0.60f, h * 0.80f),
        style = Stroke(stroke, cap = StrokeCap.Round),
    )
    drawRoundRect(tint, Offset(w * 0.12f, h * 0.52f), Size(w * 0.16f, h * 0.32f), CornerRadius(h * 0.07f))
    drawRoundRect(tint, Offset(w * 0.72f, h * 0.52f), Size(w * 0.16f, h * 0.32f), CornerRadius(h * 0.07f))
}

/** 微信读书: an open book. */
private fun DrawScope.drawWeReadLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = h * 0.075f
    val left = Path().apply {
        moveTo(w * 0.10f, h * 0.30f)
        cubicTo(w * 0.24f, h * 0.24f, w * 0.38f, h * 0.26f, w * 0.50f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.38f, h * 0.74f, w * 0.24f, h * 0.72f, w * 0.10f, h * 0.76f)
        close()
    }
    val right = Path().apply {
        moveTo(w * 0.90f, h * 0.30f)
        cubicTo(w * 0.76f, h * 0.24f, w * 0.62f, h * 0.26f, w * 0.50f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.62f, h * 0.74f, w * 0.76f, h * 0.72f, w * 0.90f, h * 0.76f)
        close()
    }
    val style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(left, tint, style = style)
    drawPath(right, tint, style = style)
}

/** 懂片帝: play inside a ring. */
private fun DrawScope.drawDongpianLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = h * 0.085f
    drawCircle(tint, radius = h * 0.32f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(stroke))
    val tri = Path().apply {
        moveTo(w * 0.43f, h * 0.33f)
        lineTo(w * 0.43f, h * 0.67f)
        lineTo(w * 0.69f, h * 0.50f)
        close()
    }
    drawPath(tri, tint)
}

/** Plugin modes without a bespoke mark: a play tile. */
private fun DrawScope.drawPluginLogo(tint: Color) {
    val w = size.width
    val h = size.height
    val stroke = h * 0.075f
    drawRoundRect(
        tint,
        Offset(w * 0.10f, h * 0.16f),
        Size(w * 0.80f, h * 0.68f),
        CornerRadius(h * 0.16f),
        style = Stroke(stroke),
    )
    val tri = Path().apply {
        moveTo(w * 0.42f, h * 0.34f)
        lineTo(w * 0.42f, h * 0.66f)
        lineTo(w * 0.66f, h * 0.50f)
        close()
    }
    drawPath(tri, tint)
}

// ------------------------------------------------------------------ splash (Lottie, res/raw/onetv_splash.json)

/**
 * Replaces the old "正在启动内核…" text: a looping Lottie splash (res/raw/onetv_splash.json) of the
 * ONETV wordmark breathing over a soft teal halo, with an indeterminate teal bar sliding underneath.
 */
@Composable
internal fun OneTvSplash(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.onetv_splash))
    Box(modifier.fillMaxSize().background(OneTvGround), contentAlignment = Alignment.Center) {
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
