package com.tsukinest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.tsukinest.app.data.local.RecentReadsStore
import com.tsukinest.app.ui.navigation.TsukiNestNavGraph
import com.tsukinest.app.ui.theme.TsukiNestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RecentReadsStore.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            TsukiNestTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TsukiNestNavGraph()
                }
            }
        }
    }
}
