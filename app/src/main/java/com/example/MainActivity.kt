package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AppDatabase
import com.example.data.backup.BackupManager
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.JourneyRepository
import com.example.ui.JourneyViewModel
import com.example.ui.JourneyViewModelFactory
import com.example.ui.MainApp

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val settingsRepository by lazy { SettingsRepository(this) }
    private val backupManager by lazy { BackupManager(this) }
    private val repository by lazy {
        JourneyRepository(
            database = database,
            settingsRepository = settingsRepository,
            backupManager = backupManager
        )
    }

    private val viewModel: JourneyViewModel by viewModels {
        JourneyViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.recordDailyLogin()
    }
}
