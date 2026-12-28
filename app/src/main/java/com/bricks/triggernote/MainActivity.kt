package com.bricks.triggernote
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import com.bricks.triggernote.data.SettingsStore
import com.bricks.triggernote.ui.AppScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { val store = remember { SettingsStore(this) }; MaterialTheme { AppScreen(store) } }
    }
}
