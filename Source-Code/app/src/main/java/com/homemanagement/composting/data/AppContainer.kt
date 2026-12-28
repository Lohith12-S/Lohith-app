package com.homemanagement.composting.data

import android.content.Context
import com.homemanagement.composting.data.repository.WasteRepositoryImpl
import com.homemanagement.composting.database.HomeManagementDatabase
import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.notifications.NotificationHelper
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.GetWasteSummaryUseCase

/**
 * Simple manual dependency container shared across the app.
 * Keeps construction of database, repositories and use cases in one place.
 */
class AppContainer(context: Context) {

    private val database: HomeManagementDatabase =
        HomeManagementDatabase.getInstance(context)

    private val wasteRepository: WasteRepository =
        WasteRepositoryImpl(database.wasteEntryDao())

    val getWasteEntriesUseCase: GetWasteEntriesUseCase =
        GetWasteEntriesUseCase(wasteRepository)

    val getWasteSummaryUseCase: GetWasteSummaryUseCase =
        GetWasteSummaryUseCase(getWasteEntriesUseCase)

    val addWasteEntryUseCase: AddWasteEntryUseCase =
        AddWasteEntryUseCase(wasteRepository)

    val deleteWasteEntryUseCase: DeleteWasteEntryUseCase =
        DeleteWasteEntryUseCase(wasteRepository)

    val notificationHelper: NotificationHelper = NotificationHelper(context)
}
