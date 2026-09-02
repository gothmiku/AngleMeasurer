package com.example.anglemeasurer.src

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AngleViewModel(application: Application) : AndroidViewModel(application) {
    private val angleSensor = AngleSensor(application)

    val angleData: StateFlow<AngleData> = angleSensor.getAngleData()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AngleData()
        )
}
