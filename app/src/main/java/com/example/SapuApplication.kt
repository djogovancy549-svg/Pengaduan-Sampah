package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.SapuDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.remote.GasApiClient
import com.example.data.repository.ReportRepository

class AppContainer(context: Context) {
    private val database: SapuDatabase = SapuDatabase.getInstance(context)
    val preferences: UserPreferencesDataStore = UserPreferencesDataStore(context)
    private val gasApiClient: GasApiClient = GasApiClient()
    val reportRepository: ReportRepository = ReportRepository(
        context = context.applicationContext,
        reportDao = database.reportDao(),
        gasApiClient = gasApiClient
    )
}

class SapuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
