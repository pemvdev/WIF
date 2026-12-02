package com.example.wif

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wif.ui.AppViewModel
import com.example.wif.ui.WifApp
import com.example.wif.ui.theme.WIFTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WifApplication).container
        if (savedInstanceState == null) container.notifications.acceptIntent(intent)
        setContent { WIFTheme { WifApp(viewModel(factory = AppViewModel.factory(container))) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        (application as WifApplication).container.notifications.acceptIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as WifApplication).container.notifications.refresh()
    }
}
