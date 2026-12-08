package com.datnuclear.daysleft.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settings: SettingsStore,
) : ViewModel() {
    fun finish(onFinished: () -> Unit) {
        viewModelScope.launch {
            settings.setOnboardingDone()
            onFinished()
        }
    }
}

@Composable
fun OnboardingScreen(onFinished: () -> Unit, viewModel: OnboardingViewModel = hiltViewModel()) {
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.finish(onFinished)
    }
    val pages = listOf(
        R.string.onboarding_title_value to R.string.onboarding_body_value,
        R.string.onboarding_title_widget to R.string.onboarding_body_widget,
        R.string.onboarding_title_reminders to R.string.onboarding_body_reminders,
    )
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                    Text(stringResource(pages[page].first), style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(pages[page].second), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (pager.currentPage < 2) {
                Button(onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }) {
                    Text(stringResource(R.string.onboarding_next))
                }
            } else {
                Button(onClick = {
                    if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else viewModel.finish(onFinished)
                }) { Text(stringResource(R.string.onboarding_allow)) }
                TextButton(onClick = { viewModel.finish(onFinished) }) {
                    Text(stringResource(R.string.onboarding_skip))
                }
            }
        }
    }
}
