package com.homemanagement.composting.data

import android.content.Context
import com.homemanagement.composting.data.repository.SettingsRepositoryImpl
import com.homemanagement.composting.data.repository.WasteRepositoryImpl
import com.homemanagement.composting.database.HomeManagementDatabase
import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.ClearWasteEntriesUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetAppSettingsUseCase
import com.homemanagement.composting.usecase.GetCompostGuideUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetWasteReportUseCase
import com.homemanagement.composting.usecase.GetWasteSummaryUseCase
import com.homemanagement.composting.usecase.SetNotificationsEnabledUseCase
import com.homemanagement.composting.usecase.SetThemeModeUseCase

/**
 * Simple manual dependency container shared across the app.
 * Keeps construction of database, repositories and use cases in one place.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: HomeManagementDatabase =
        HomeManagementDatabase.getInstance(appContext)

    private val wasteRepository: WasteRepository =
        WasteRepositoryImpl(database.wasteEntryDao())

    private val settingsRepository: SettingsRepository =
        SettingsRepositoryImpl(appContext)

    val getWasteEntriesUseCase: GetWasteEntriesUseCase =
        GetWasteEntriesUseCase(wasteRepository)

    val getWasteSummaryUseCase: GetWasteSummaryUseCase =
        GetWasteSummaryUseCase(getWasteEntriesUseCase)

    val getWasteReportUseCase: GetWasteReportUseCase =
        GetWasteReportUseCase(getWasteEntriesUseCase)

    val addWasteEntryUseCase: AddWasteEntryUseCase =
        AddWasteEntryUseCase(wasteRepository)

    val deleteWasteEntryUseCase: DeleteWasteEntryUseCase =
        DeleteWasteEntryUseCase(wasteRepository)

    val clearWasteEntriesUseCase: ClearWasteEntriesUseCase =
        ClearWasteEntriesUseCase(wasteRepository)

    val getCompostGuideUseCase: GetCompostGuideUseCase =
        GetCompostGuideUseCase()

    val getAppSettingsUseCase: GetAppSettingsUseCase =
        GetAppSettingsUseCase(settingsRepository)

    val setThemeModeUseCase: SetThemeModeUseCase =
        SetThemeModeUseCase(settingsRepository)

    val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase =
        SetNotificationsEnabledUseCase(settingsRepository)

    val notificationHelper: NotificationHelper = NotificationHelper(appContext)
}
