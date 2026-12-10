package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorCategory
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import my.nanihadesuka.compose.LazyVerticalGridScrollbar

@Composable
fun IslamicCalculatorGrid(
    toolTitle: String,
    state: IslamicCalculatorUiState,
    language: String,
    expanded: Boolean,
    onPick: (IslamicCalculatorType) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    currencyAction: @Composable () -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale

    val gridState = rememberLazyGridState()

    val scrollbar = rememberSoftScrollbarSettings()

    BoxWithConstraints(
        modifier = modifier,
    ) {
        val horizontalPadding =
            if (expanded) 8.dp else 16.dp

        val verticalSpacing =
            if (expanded) 4.dp else 10.dp

        val columns = if (
            expanded ||
            maxWidth < 360.dp ||
            fontScale > 1.3f
        ) {
            1
        } else {
            2
        }

        val gridColumns = if (expanded) {
            GridCells.Fixed(1)
        } else {
            GridCells.Adaptive(minSize = 156.dp)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {

            IslamicCalculatorCatalogueHeader(
                title = toolTitle,
                language = language,
                expanded = expanded,
                onClose = onClose,
                colors = if(expanded) defaultColors else lcColors,
                currencyAction = currencyAction,
            )

            LazyVerticalGridScrollbar(
                state = gridState,
                settings = scrollbar,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {

                LazyVerticalGrid(
                    state = gridState,
                    columns = gridColumns,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = 8.dp,
                        bottom = 24.dp,
                    ),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(verticalSpacing),
                ) {

                    IslamicCalculatorCategory.values()
                        .forEach { category ->

                            val calculators = state.items.filter {
                                it.category == category
                            }

                            if (calculators.isNotEmpty()) {

                                item(
                                    key = "category-${category.name}",
                                    span = {
                                        GridItemSpan(maxLineSpan)
                                    },
                                    contentType = "category",
                                ) {

                                    IslamicCalculatorCategoryHeader(
                                        category = category,
                                        language = language,
                                        colors = if(expanded) defaultColors else lcColors,
                                    )
                                }

                                calculators.forEach { calculator ->

                                    item(
                                        key = calculator.name,
                                        contentType = "calculator",
                                    ) {

                                        IslamicCalculatorCard(
                                            item = calculator,
                                            language = language,
                                            selected =
                                                expanded &&
                                                        state.selectedType ==
                                                        calculator,
                                            horizontal = columns == 1,
                                            onClick = {
                                                onPick(calculator)
                                            },
                                            colors = defaultColors,
                                        )
                                    }
                                }
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun IslamicCalculatorCatalogueHeader(
    title: String,
    language: String,
    expanded: Boolean,
    onClose: () -> Unit,
    colors: ColorScheme,
    currencyAction: @Composable () -> Unit,
) {
    if (expanded) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 16.dp,
            ),
        )

    } else {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            PageHeader(
                language = language,
                onClose = onClose,
                showSidebar = false,
                scheme = colors,
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(
                        horizontal = 8.dp,
                        vertical = 10.dp,
                    ),
                )
                currencyAction()
            }
        }
    }
}

@Composable
private fun IslamicCalculatorCategoryHeader(
    category: IslamicCalculatorCategory,
    language: String,
    colors: ColorScheme,
) {
    Text(
        text = category.calculatorLabel(language),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurfaceVariant,
        modifier = Modifier.padding(
            start = 4.dp,
            top = 12.dp,
            bottom = 2.dp,
        ),
    )
}