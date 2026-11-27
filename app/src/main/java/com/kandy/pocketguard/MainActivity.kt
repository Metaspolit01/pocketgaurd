package com.kandy.pocketguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kandy.pocketguard.ui.BudgetViewModel
import com.kandy.pocketguard.ui.PocketGuardApp
import com.kandy.pocketguard.ui.PocketGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PocketGuardTheme {
                val vm: BudgetViewModel = viewModel()
                PocketGuardApp(vm)
            }
        }
    }
}
