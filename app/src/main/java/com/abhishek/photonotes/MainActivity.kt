package com.abhishek.photonotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhishek.photonotes.presentation.ui.PhotoNotesNavGraph
import com.abhishek.photonotes.ui.theme.PhotoNotesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoNotesTheme {
                PhotoNotesNavGraph()
            }
        }
    }
}
