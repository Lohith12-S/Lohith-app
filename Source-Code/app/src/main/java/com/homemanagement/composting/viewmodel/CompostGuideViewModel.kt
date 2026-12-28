package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.CompostGuideTopic
import com.homemanagement.composting.usecase.GetCompostGuideUseCase

class CompostGuideViewModel(
    getCompostGuide: GetCompostGuideUseCase
) : ViewModel() {

    val topics: List<CompostGuideTopic> = getCompostGuide()

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompostGuideViewModel(getCompostGuide = container.getCompostGuideUseCase)
            }
        }
    }
}
