package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.usecase.GetDailyTipUseCase

class TipsViewModel(
    getDailyTip: GetDailyTipUseCase
) : ViewModel() {

    val dailyTip: DailyTip = getDailyTip()
    val allTips: List<DailyTip> = getDailyTip.allTips()

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TipsViewModel(getDailyTip = container.getDailyTipUseCase)
            }
        }
    }
}
