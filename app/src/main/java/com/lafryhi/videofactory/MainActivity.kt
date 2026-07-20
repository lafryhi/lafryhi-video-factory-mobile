package com.lafryhi.videofactory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.media.DebugExportBootstrapper
import com.lafryhi.videofactory.ui.theme.LafryhiVideoFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val runAutoExport = intent?.getBooleanExtra(EXTRA_RUN_TEST_EXPORT, false) == true
        setContent {
            LafryhiVideoFactoryTheme {
                val projectViewModel: ProjectViewModel = viewModel()
                if (runAutoExport) {
                    AutoExportTrigger(viewModel = projectViewModel)
                }
                LafryhiVideoFactoryApp(viewModel = projectViewModel)
            }
        }
    }

    companion object {
        const val EXTRA_RUN_TEST_EXPORT = "RUN_TEST_EXPORT"
    }
}

@Composable
private fun AutoExportTrigger(viewModel: ProjectViewModel) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        DebugExportBootstrapper.loadAndStartExport(context, viewModel)
    }
}
