package com.arpit.wallpaperstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.arpit.wallpaperstudio.ui.AppRoot
import com.arpit.wallpaperstudio.ui.theme.WallpaperStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WallpaperStudioTheme {
                AppRoot()
            }
        }
    }
}
