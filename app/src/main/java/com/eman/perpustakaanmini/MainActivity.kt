package com.eman.perpustakaanmini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.eman.perpustakaanmini.navigation.LibraryApp
import com.eman.perpustakaanmini.notifications.LibraryNotifier
import com.eman.perpustakaanmini.ui.theme.PerpustakaanMiniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LibraryNotifier.createChannel(this)
        setContent {
            PerpustakaanMiniTheme {
                LibraryApp()
            }
        }
    }
}