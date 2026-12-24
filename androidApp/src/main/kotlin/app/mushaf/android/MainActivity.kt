package app.mushaf.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.edit
import app.mushaf.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = getSharedPreferences("reading", MODE_PRIVATE)
        val start = intent.getIntExtra("page", store.getInt("page", 1))
        setContent {
            App(startPage = start, onPage = { page -> store.edit { putInt("page", page) } }, onReady = ::reportFullyDrawn)
        }
    }
}
