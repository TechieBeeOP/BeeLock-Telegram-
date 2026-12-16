package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.example.ui.BeeLockApp
import com.example.ui.BeeLockViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: BeeLockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeeLockApp(
                viewModel = viewModel,
                activity = this
            )
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppBackgrounded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
        viewModel.refreshAll()
    }
}
