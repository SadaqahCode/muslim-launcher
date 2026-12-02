package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sadaqahcode.muslimlauncher.domain.model.Tool
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FidyaInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FitrZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.FoodUnit
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IncomeZakatInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.KaffarahInput
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.NisabBasis
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.WealthZakatInput
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components.IslamicCalculatorBody
import java.util.Currency

class IslamicCalculatorActions(
    val onSelect: (IslamicCalculatorType) -> Unit,
    val onSelectFirst: () -> Unit,
    val onCurrencyChange: (Currency?) -> Unit,
    val onNisabBasisChange: (NisabBasis?) -> Unit,
    val onFoodUnitChange: (FoodUnit?) -> Unit,
    val onIncomeZakatInputChange: (IncomeZakatInput?) -> Unit,
    val onWealthZakatInputChange: (WealthZakatInput?) -> Unit,
    val onFitrZakatInputChange: (FitrZakatInput?) -> Unit,
    val onFidyaInputChange: (FidyaInput?) -> Unit,
    val onKaffarahInputChange: (KaffarahInput?) -> Unit,
    val onResetCalculator: (IslamicCalculatorType) -> Unit,
    val onRetryPreferences: () -> Unit,
    val onClearPreferencesWriteError: () -> Unit,
    val onIncomeZakatFormChange: (IncomeZakatForm) -> Unit,
    val onWealthZakatFormChange: (WealthZakatForm) -> Unit,
    val onFitrZakatFormChange: (FitrZakatForm) -> Unit,
    val onFidyaFormChange: (FidyaForm) -> Unit,
    val onKaffarahFormChange: (KaffarahForm) -> Unit,
)

@Composable
internal fun IslamicCalculatorPage(
    tool: Tool,
    onClose: () -> Unit,
    screen: ScreenLayout,
    viewModel: IslamicCalculatorViewModel = hiltViewModel(),
) {
    val lcColors = LocalLegibleColors.current.scheme
    val defaultColors = MaterialTheme.colorScheme

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val language = settings.language.code

    val actions = remember(viewModel) {
        IslamicCalculatorActions(
            onSelect = viewModel::select,
            onSelectFirst = viewModel::selectFirst,
            onCurrencyChange = viewModel::setCurrency,
            onNisabBasisChange = viewModel::setPreferredNisabBasis,
            onFoodUnitChange = viewModel::setPreferredFoodUnit,
            onIncomeZakatInputChange =
                viewModel::onIncomeZakatInputChanged,
            onWealthZakatInputChange =
                viewModel::onWealthZakatInputChanged,
            onFitrZakatInputChange =
                viewModel::onFitrZakatInputChanged,
            onFidyaInputChange =
                viewModel::onFidyaInputChanged,
            onKaffarahInputChange =
                viewModel::onKaffarahInputChanged,
            onResetCalculator = viewModel::resetCalculator,
            onRetryPreferences = viewModel::retryPreferences,
            onClearPreferencesWriteError =
                viewModel::clearPreferencesWriteError,
            onIncomeZakatFormChange =
                viewModel::onIncomeZakatFormChanged,
            onWealthZakatFormChange =
                viewModel::onWealthZakatFormChanged,
            onFitrZakatFormChange =
                viewModel::onFitrZakatFormChanged,
            onFidyaFormChange =
                viewModel::onFidyaFormChanged,
            onKaffarahFormChange =
                viewModel::onKaffarahFormChanged,
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Wallpaper(
            settings = settings,
            modifier = Modifier.fillMaxSize(),
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (state.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.Center,
                        ),
                        color = lcColors.primary,
                    )

                } else {

                    IslamicCalculatorBody(
                        toolTitle = stringResource(tool.titleRes),
                        state = state,
                        language = language,
                        actions = actions,
                        onClose = onClose,
                        screen = screen,
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                    )
                }
            }
        }
    }
}