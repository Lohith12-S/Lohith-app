package com.homemanagement.composting

import android.app.Application
import com.homemanagement.composting.data.AppContainer

class HomeManagementApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        appContainer.notificationHelper.createNotificationChannel()
    }
}
