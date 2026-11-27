package com.kandy.pocketguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kandy.pocketguard.ui.BudgetViewModel
import com.kandy.pocketguard.ui.OnboardingScreen
import com.kandy.pocketguard.ui.PocketGuardApp
import com.kandy.pocketguard.ui.PocketGuardTheme
import com.kandy.pocketguard.ui.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            PocketGuardTheme {
                val vm: BudgetViewModel = viewModel()
                val isOnboardingComplete by vm.isOnboardingComplete.collectAsState()
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = {
                            showSplash = false
                        }
                    )
                } else if (!isOnboardingComplete) {
                    OnboardingScreen(
                        onCompleteOnboarding = {
                            vm.completeOnboarding()
                        }
                    )
                } else {
                    PocketGuardApp(vm)
                }
            }
        }
    }
}
