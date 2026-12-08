package com.datnuclear.daysleft.ui.paywall

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datnuclear.daysleft.BuildConfig
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.billing.BillingRepository
import com.datnuclear.daysleft.data.SettingsStore
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billing: BillingRepository,
    private val settings: SettingsStore,
) : ViewModel() {
    var packages by mutableStateOf<List<Package>>(emptyList())
        private set
    var message by mutableStateOf<String?>(null)
        private set
    val configured: Boolean get() = billing.isConfigured

    init {
        viewModelScope.launch {
            val offering = billing.offerings()?.current
            val ordered = listOfNotNull(offering?.annual, offering?.monthly, offering?.lifetime)
            packages = if (ordered.isNotEmpty()) ordered else offering?.availablePackages.orEmpty()
        }
    }

    fun buy(activity: Activity, pack: Package) {
        viewModelScope.launch {
            val outcome = billing.purchase(activity, pack)
            message = outcome.message
        }
    }

    fun restore() {
        viewModelScope.launch {
            val outcome = billing.restore()
            message = outcome.message
        }
    }

    fun debugUnlock() {
        viewModelScope.launch { settings.setDebugPro(true) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    onBack: () -> Unit,
    onOpenLegal: (String) -> Unit,
    viewModel: PaywallViewModel = hiltViewModel(),
) {
    val activity = LocalActivity.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.paywall_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.paywall_subtitle), style = MaterialTheme.typography.bodyLarge)
            if (viewModel.packages.isEmpty()) {
                Text(stringResource(R.string.paywall_unavailable))
                if (BuildConfig.DEBUG && !viewModel.configured) {
                    Text(stringResource(R.string.paywall_debug_hint))
                    OutlinedButton(onClick = { viewModel.debugUnlock(); onBack() }) {
                        Text(stringResource(R.string.paywall_debug_unlock))
                    }
                }
            } else {
                viewModel.packages.forEach { pack ->
                    val highlight = pack.packageType == PackageType.ANNUAL
                    Button(
                        onClick = { if (activity != null) viewModel.buy(activity, pack) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text(planName(pack))
                            Text(pack.product.price.formatted)
                            if (highlight) Text(stringResource(R.string.paywall_best_value))
                        }
                    }
                }
            }
            OutlinedButton(onClick = { viewModel.restore() }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.paywall_restore))
            }
            viewModel.message?.let { Text(it) }
            Text(stringResource(R.string.paywall_renewal), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { onOpenLegal("terms") }) { Text(stringResource(R.string.paywall_terms)) }
            TextButton(onClick = { onOpenLegal("privacy") }) { Text(stringResource(R.string.paywall_privacy)) }
        }
    }
}

@Composable
private fun planName(pack: Package): String = stringResource(
    when (pack.packageType) {
        PackageType.ANNUAL -> R.string.paywall_yearly
        PackageType.MONTHLY -> R.string.paywall_monthly
        PackageType.LIFETIME -> R.string.paywall_lifetime
        else -> R.string.paywall_continue
    },
)
