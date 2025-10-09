package io.github.redbeanw44602.pddid

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import io.github.redbeanw44602.pddid.ui.HomeView
import io.github.redbeanw44602.pddid.ui.theme.Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Theme {
                HomeView()
            }
        }
    }
}
