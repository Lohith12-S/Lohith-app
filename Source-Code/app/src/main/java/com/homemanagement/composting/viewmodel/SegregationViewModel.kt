package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.SegregationItem
import com.homemanagement.composting.usecase.GetSegregationGuideUseCase

class SegregationViewModel(
    getSegregationGuide: GetSegregationGuideUseCase
) : ViewModel() {

    val items: List<SegregationItem> = getSegregationGuide()

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SegregationViewModel(
                    getSegregationGuide = container.getSegregationGuideUseCase
                )
            }
        }
    }
}
