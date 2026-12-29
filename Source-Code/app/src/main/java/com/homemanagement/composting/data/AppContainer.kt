package com.homemanagement.composting.data

import android.content.Context
import com.homemanagement.composting.data.repository.CompostActivityRepositoryImpl
import com.homemanagement.composting.data.repository.CompostReminderRepositoryImpl
import com.homemanagement.composting.data.repository.CompostRepositoryImpl
import com.homemanagement.composting.data.repository.FavoriteTipsRepositoryImpl
import com.homemanagement.composting.data.repository.RoomSettingsRepository
import com.homemanagement.composting.data.repository.SettingsRepositoryImpl
import com.homemanagement.composting.data.repository.SetupChecklistRepositoryImpl
import com.homemanagement.composting.data.repository.UserSettingsRepositoryImpl
import com.homemanagement.composting.data.repository.WasteRepositoryImpl
import com.homemanagement.composting.database.HomeManagementDatabase
import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.domain.repository.CompostReminderRepository
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.FavoriteTipsRepository
import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.notifications.ReminderScheduler
import com.homemanagement.composting.notifications.WorkManagerReminderScheduler
import com.homemanagement.composting.usecase.AddCompostBatchUseCase
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.ClearWasteEntriesUseCase
import com.homemanagement.composting.usecase.CompleteCompostBatchUseCase
import com.homemanagement.composting.usecase.DeleteCompostBatchUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetAppSettingsUseCase
import com.homemanagement.composting.usecase.GetCompostGuideUseCase
import com.homemanagement.composting.usecase.GetCompostOverviewUseCase
import com.homemanagement.composting.usecase.GetCompostSetupGuideUseCase
import com.homemanagement.composting.usecase.GetCompostingMethodsGuideUseCase
import com.homemanagement.composting.usecase.GetMaintenanceChecklistUseCase
import com.homemanagement.composting.usecase.GetDailyTipUseCase
import com.homemanagement.composting.usecase.GetDashboardDataUseCase
import com.homemanagement.composting.usecase.GetSegregationGuideUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetWasteReportUseCase
import com.homemanagement.composting.usecase.GetWasteSummaryUseCase
import com.homemanagement.composting.usecase.SetNotificationsEnabledUseCase
import com.homemanagement.composting.usecase.SetThemeModeUseCase
import com.homemanagement.composting.usecase.UpdateWasteEntryUseCase

/**
 * Simple manual dependency container shared across the app.
 * Keeps construction of database, repositories and use cases in one place.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: HomeManagementDatabase =
        HomeManagementDatabase.getInstance(appContext)

    val wasteRepository: WasteRepository =
        WasteRepositoryImpl(database.wasteEntryDao())

    val compostRepository: CompostRepository =
        CompostRepositoryImpl(database.compostBatchDao())

    val compostActivityRepository: CompostActivityRepository =
        CompostActivityRepositoryImpl(database.compostActivityDao())

    val compostReminderRepository: CompostReminderRepository =
        CompostReminderRepositoryImpl(database.compostReminderDao())

    val userSettingsRepository: UserSettingsRepository =
        UserSettingsRepositoryImpl(database.userSettingsDao())

    private val settingsRepository: SettingsRepository =
        RoomSettingsRepository(userSettingsRepository)

    val setupChecklistRepository: SetupChecklistRepository =
        SetupChecklistRepositoryImpl(appContext)

    val favoriteTipsRepository: FavoriteTipsRepository =
        FavoriteTipsRepositoryImpl(appContext)

    val getWasteEntriesUseCase: GetWasteEntriesUseCase =
        GetWasteEntriesUseCase(wasteRepository)

    val getWasteSummaryUseCase: GetWasteSummaryUseCase =
        GetWasteSummaryUseCase(wasteRepository)

    val getWasteReportUseCase: GetWasteReportUseCase =
        GetWasteReportUseCase(wasteRepository)

    val addWasteEntryUseCase: AddWasteEntryUseCase =
        AddWasteEntryUseCase(wasteRepository)

    val updateWasteEntryUseCase: UpdateWasteEntryUseCase =
        UpdateWasteEntryUseCase(wasteRepository)

    val deleteWasteEntryUseCase: DeleteWasteEntryUseCase =
        DeleteWasteEntryUseCase(wasteRepository)

    val clearWasteEntriesUseCase: ClearWasteEntriesUseCase =
        ClearWasteEntriesUseCase(wasteRepository)

    val getCompostOverviewUseCase: GetCompostOverviewUseCase =
        GetCompostOverviewUseCase(compostRepository)

    val getDailyTipUseCase: GetDailyTipUseCase =
        GetDailyTipUseCase()

    val getDashboardDataUseCase: GetDashboardDataUseCase =
        GetDashboardDataUseCase(
            getWasteSummary = getWasteSummaryUseCase,
            getCompostOverview = getCompostOverviewUseCase,
            getDailyTip = getDailyTipUseCase
        )

    val addCompostBatchUseCase: AddCompostBatchUseCase =
        AddCompostBatchUseCase(compostRepository)

    val completeCompostBatchUseCase: CompleteCompostBatchUseCase =
        CompleteCompostBatchUseCase(compostRepository)

    val deleteCompostBatchUseCase: DeleteCompostBatchUseCase =
        DeleteCompostBatchUseCase(compostRepository)

    val getSegregationGuideUseCase: GetSegregationGuideUseCase =
        GetSegregationGuideUseCase()

    val getCompostGuideUseCase: GetCompostGuideUseCase =
        GetCompostGuideUseCase()

    val getCompostSetupGuideUseCase: GetCompostSetupGuideUseCase =
        GetCompostSetupGuideUseCase()

    val getCompostingMethodsGuideUseCase: GetCompostingMethodsGuideUseCase =
        GetCompostingMethodsGuideUseCase()

    val getMaintenanceChecklistUseCase: GetMaintenanceChecklistUseCase =
        GetMaintenanceChecklistUseCase()

    val getAppSettingsUseCase: GetAppSettingsUseCase =
        GetAppSettingsUseCase(settingsRepository)

    val setThemeModeUseCase: SetThemeModeUseCase =
        SetThemeModeUseCase(settingsRepository)

    val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase =
        SetNotificationsEnabledUseCase(settingsRepository)

    val notificationHelper: NotificationHelper = NotificationHelper(appContext)

    val reminderScheduler: ReminderScheduler = WorkManagerReminderScheduler(appContext)
}
