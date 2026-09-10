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

import com.example.anglemeasurer.src.Settings

class AngleViewModel(application: Application) : AndroidViewModel(application) {
    private val angleSensor = AngleSensor(application)
    private val settings = Settings(application)

    private val _mode = MutableStateFlow(MeasurementMode.SIDEWAYS)
    private val _baseline = MutableStateFlow(BaselineMode.HORIZONTAL)
    private val _isLocked = MutableStateFlow(settings.Lock)

    @OptIn(ExperimentalCoroutinesApi::class)
    val angleData: StateFlow<AngleData> = combine(_mode, _baseline, _isLocked) { mode, baseline, locked ->
        Triple(mode, baseline, locked)
    }.flatMapLatest { (mode, baseline, locked) ->
        if (locked) {
            // When locked, we don't emit new sensor data. 
            // The stateIn will keep the last value.
            // However, flatMapLatest will stop the previous flow.
            // So we just return an empty flow or a flow that doesn't emit.
            kotlinx.coroutines.flow.emptyFlow()
        } else {
            angleSensor.getAngleData(mode, baseline)
        }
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

    fun setLocked(locked: Boolean) {
        _isLocked.value = locked
    }
}
