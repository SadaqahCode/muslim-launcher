package com.sadaqahcode.muslimlauncher.ui.tools

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.local.icon.toolIcon
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.ToolId
import com.sadaqahcode.muslimlauncher.domain.model.ToolRegistry
import com.sadaqahcode.muslimlauncher.domain.model.resolveTools
import com.sadaqahcode.muslimlauncher.ui.common.layout.AppBarPage
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ThreeColumnMinWidth
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.home.helper.doubleTapGesture
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.tools.components.ReorderToolsList
import com.sadaqahcode.muslimlauncher.ui.tools.components.ToolCard
import com.sadaqahcode.muslimlauncher.ui.tools.components.ToolsFooter
import com.sadaqahcode.muslimlauncher.ui.tools.components.toolAccent
import com.sadaqahcode.muslimlauncher.util.AppLinks
import com.sadaqahcode.muslimlauncher.util.AppUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyVerticalGridScrollbar


@Composable
fun ToolsPage(
    textScale: AppTextSize,
    paddingTop: Dp,
    useCollapsingBar: Boolean,
    paddingTopEnabled: Boolean,
    languageCode: String,
    onOpenTool: (ToolId) -> Unit,
    onDoubleTapHome: (() -> Unit)?,
    onBack: (() -> Unit)?,
    pageActive: Boolean = true,
    viewModel: ToolsViewModel = hiltViewModel(),
) {
    // ── STATE ──────────────────────────────────────────────────────

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val colors = MaterialTheme.colorScheme
    val lc = LocalLegibleColors.current
    val isDark = colors.surface.luminance() < 0.5f

    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    val gridState = rememberLazyGridState()
    val softScrollbar = rememberSoftScrollbarSettings()

    val linkErrorMessage = stringResource(R.string.error_open_link)

    // ── REORDER STATE ──────────────────────────────────────────────

    var isReorderMode by remember {
        mutableStateOf(false)
    }

    var latestDraftOrder by remember {
        mutableStateOf<List<ToolId>?>(null)
    }

    var latestDraftEnabled by remember {
        mutableStateOf<Map<ToolId, Boolean>?>(null)
    }

    // ── RESOLVED TOOLS ─────────────────────────────────────────────

    val resolved = remember(prefs, today) {
        resolveTools(prefs, today)
    }

    val banner = resolved.banner
    val tools = resolved.tools

    val allTools = remember(prefs) {
        (prefs.order + ToolRegistry.defaultOrder)
            .distinct()
            .mapNotNull { ToolRegistry.byId[it] }
    }

    // ── ACTIONS ────────────────────────────────────────────────────

    fun openExternalLink(url: String) {
        val opened = AppUtils.openLink(
            context = context,
            url = url,
        )

        if (opened) return

        snackbarJob?.cancel()
        snackbarHostState.currentSnackbarData?.dismiss()

        snackbarJob = scope.launch {
            snackbarHostState.showLauncherSnackbar(
                linkErrorMessage,
                LauncherSnackbarType.Info,
            )
        }
    }

    fun saveAndClose() {
        val order = latestDraftOrder
            ?: allTools.map { it.id }

        val enabled = latestDraftEnabled
            ?: allTools.associate {
                it.id to prefs.isEnabled(it.id)
            }

        viewModel.setOrder(order)

        enabled.forEach { (id, isEnabled) ->
            viewModel.setEnabled(id, isEnabled)
        }

        latestDraftOrder = null
        latestDraftEnabled = null

        isReorderMode = false
    }

    fun enterReorder() {
        snackbarJob?.cancel()
        snackbarHostState.currentSnackbarData?.dismiss()

        latestDraftOrder = allTools.map { it.id }

        latestDraftEnabled = allTools.associate {
            it.id to prefs.isEnabled(it.id)
        }

        isReorderMode = true
    }

    // ── LIFECYCLE ──────────────────────────────────────────────────

    LaunchedEffect(pageActive) {
        if (!pageActive) {
            snackbarJob?.cancel()
            snackbarHostState.currentSnackbarData?.dismiss()

            if (isReorderMode) {
                saveAndClose()
            }

            gridState.scrollToItem(0)
        }
    }

    BackHandler(enabled = isReorderMode && pageActive) {
        saveAndClose()
    }

    // ── REORDER MODE ───────────────────────────────────────────────

    if (isReorderMode) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = PageMaxWidthScreen)
                    .fillMaxSize(),
            ) {
                ReorderToolsList(
                    textScale = textScale,
                    tools = allTools,
                    prefs = prefs,
                    onDraftChanged = { order, enabled ->
                        latestDraftOrder = order
                        latestDraftEnabled = enabled
                    },
                    onDone = { orderedIds, enabled ->
                        latestDraftOrder = orderedIds
                        latestDraftEnabled = enabled

                        saveAndClose()
                    },
                )
            }
        }

        return
    }

    // ── TOOLS PAGE ─────────────────────────────────────────────────

    AppBarPage(
        title = {
            Text(
                text = stringResource(R.string.tools_tools),
                style = textScale.scaled(
                    MaterialTheme.typography.titleLarge,
                ),
                fontWeight = FontWeight.Medium,
                color = lc.scheme.onBackground,
            )
        },
        subtitle = {
            Text(
                text = stringResource(R.string.tools_daily_islamic_essentials),
                style = textScale.scaled(
                    MaterialTheme.typography.bodySmall,
                ),
                color = lc.scheme.onBackground.copy(
                    alpha = 0.72f,
                ),
            )
        },
        navigationIcon = onBack?.let { back ->
            {
                IconButton(onClick = back) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
                        contentDescription = stringResource(R.string.tools_back_to_home),
                        tint = lc.scheme.onBackground,
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = { enterReorder() },
            ) {
                Icon(
                    imageVector = Icons.Outlined.UnfoldMore,
                    contentDescription = stringResource(R.string.tools_manage_tools),
                    tint = lc.scheme.onBackground,
                )
            }
        },
        useCollapsingBar = useCollapsingBar,
        paddingTop = paddingTop,
        paddingTopEnabled = paddingTopEnabled,
        wrapperModifier = Modifier.doubleTapGesture(
            onDoubleTap = onDoubleTapHome,
            isGatingOk = { true },
        ),
    ) { innerPadding ->

        BoxWithConstraints(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            val columns =
                if (maxWidth >= ThreeColumnMinWidth) 3 else 2

            val emptyStateMinHeight = maxHeight * 0.72f

            // ── SCROLLABLE CONTENT ─────────────────────────────────

            LazyVerticalGridScrollbar(
                state = gridState,
                settings = softScrollbar,
            ) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 28.dp,
                        end = 28.dp,
                        top = 8.dp,
                        bottom = 38.dp,
                    ),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),
                ) {

                    // Contextual banner.

                    banner?.let { b ->
                        item(
                            key = "banner-${b.id.key}",
                            span = {
                                GridItemSpan(maxLineSpan)
                            },
                        ) {
                            ToolCard(
                                icon = toolIcon(b.id),
                                title = stringResource(b.titleRes),
                                liveValue = stringResource(
                                    b.subtitleRes,
                                ),
                                context = "",
                                accentColor = toolAccent(b.id)
                                    .resolve(isDark),
                                onClick = {
                                    onOpenTool(b.id)
                                },
                            )
                        }
                    }

                    if (banner == null && tools.isEmpty()) {
                        item(key = "tools_empty", span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().heightIn(min = emptyStateMinHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    modifier = Modifier.widthIn(max = 360.dp).padding(vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.tools_empty_title),
                                        style = textScale.scaled(MaterialTheme.typography.titleMedium),
                                        color = lc.scheme.onBackground,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = stringResource(R.string.tools_empty_hint),
                                        style = textScale.scaled(MaterialTheme.typography.bodySmall),
                                        color = lc.scheme.onBackground.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    // Available tools.

                    items(
                        items = tools,
                        key = { it.id.key },
                    ) { tool ->
                        ToolCard(
                            icon = toolIcon(tool.id),
                            title = stringResource(tool.titleRes),
                            liveValue = stringResource(
                                tool.subtitleRes,
                            ),
                            context = "",
                            accentColor = toolAccent(tool.id)
                                .resolve(isDark),
                            onClick = {
                                onOpenTool(tool.id)
                            },
                        )
                    }

                    // Development and contribution footer.

                    item(
                        key = "tools_footer",
                        span = {
                            GridItemSpan(maxLineSpan)
                        },
                    ) {
                        ToolsFooter(
                            textScale = textScale,
                            onContribute = {
                                openExternalLink(
                                    AppLinks.CONTRIBUTE_TOOLS + "?lang=${languageCode}",
                                )
                            },
                        )
                    }
                }
            }

            LauncherSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 52.dp)
                    .zIndex(100f),
            )
        }
    }
}