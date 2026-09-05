package com.example.anglemeasurer.src.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.anglemeasurer.src.AngleData
import com.example.anglemeasurer.src.AngleSensor
import com.example.anglemeasurer.src.BaselineMode
import com.example.anglemeasurer.src.MeasurementMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class AngleViewModel(application: Application) : AndroidViewModel(application) {
    private val angleSensor = AngleSensor(application)

    private val _mode = MutableStateFlow(MeasurementMode.SIDEWAYS)
    private val _baseline = MutableStateFlow(BaselineMode.HORIZONTAL)

    @OptIn(ExperimentalCoroutinesApi::class)
    val angleData: StateFlow<AngleData> = combine(_mode, _baseline) { mode, baseline ->
        mode to baseline
    }.flatMapLatest { (mode, baseline) ->
        angleSensor.getAngleData(mode, baseline)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AngleData()
    )

    fun setMode(mode: MeasurementMode) {
        _mode.value = mode
    }

    fun setBaseline(baseline: BaselineMode) {
        _baseline.value = baseline
    }
}
