package com.datnuclear.daysleft.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.datnuclear.daysleft.data.SettingsStore
import com.datnuclear.daysleft.ui.detail.EventDetailScreen
import com.datnuclear.daysleft.ui.editor.EventEditorScreen
import com.datnuclear.daysleft.ui.eventlist.EventListScreen
import com.datnuclear.daysleft.ui.legal.LegalScreen
import com.datnuclear.daysleft.ui.onboarding.OnboardingScreen
import com.datnuclear.daysleft.ui.paywall.PaywallScreen
import com.datnuclear.daysleft.ui.settings.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class Gate(val loaded: Boolean = false, val done: Boolean = false)

@HiltViewModel
class RootViewModel @Inject constructor(settings: SettingsStore) : ViewModel() {
    val gate = settings.onboardingDone
        .map { Gate(loaded = true, done = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Gate())
}

@Composable
fun DaysLeftRoot(deepLink: String?, viewModel: RootViewModel = hiltViewModel()) {
    val gate by viewModel.gate.collectAsStateWithLifecycle()
    if (!gate.loaded) return
    val navController = rememberNavController()
    LaunchedEffect(deepLink) {
        val route = deepLink ?: return@LaunchedEffect
        navController.navigate(route) { launchSingleTop = true }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = if (gate.done) "list" else "onboarding",
            ) {
                composable("onboarding") {
                    OnboardingScreen(onFinished = {
                        navController.navigate("list") { popUpTo("onboarding") { inclusive = true } }
                    })
                }
                composable("list") {
                    EventListScreen(
                        onAdd = { navController.navigate("editor/new") },
                        onOpen = { navController.navigate("detail/$it") },
                        onSettings = { navController.navigate("settings") },
                        onPaywall = { navController.navigate("paywall") },
                    )
                }
                composable(
                    route = "editor/{eventId}",
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
                ) {
                    EventEditorScreen(
                        onBack = { navController.popBackStack() },
                        onPaywall = { navController.navigate("paywall") },
                    )
                }
                composable(
                    route = "detail/{eventId}",
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
                ) {
                    EventDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate("editor/$it") },
                    )
                }
                composable("paywall") { PaywallScreen(onBack = { navController.popBackStack() }, onOpenLegal = { navController.navigate("legal/$it") }) }
                composable("settings") {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenLegal = { navController.navigate("legal/$it") },
                    )
                }
                composable(
                    route = "legal/{doc}",
                    arguments = listOf(navArgument("doc") { type = NavType.StringType }),
                ) {
                    LegalScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
