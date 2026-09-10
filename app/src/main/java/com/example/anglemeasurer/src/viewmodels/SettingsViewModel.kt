package com.example.anglemeasurer.src.viewmodels

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import com.example.anglemeasurer.src.Settings

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = Settings(application)

    private val _lock = MutableLiveData<Boolean>()
    val lock: LiveData<Boolean> get() = _lock

    private val _isDarkMode = MutableLiveData<Boolean>()
    val isDarkMode: LiveData<Boolean> get() = _isDarkMode

    init {
        _lock.value = settings.Lock
        _isDarkMode.value = settings.DarkMode
    }

    fun switchLock() {
        val newVal = !settings.Lock
        settings.Lock = newVal
        _lock.value = newVal
    }

    fun setLock(locked: Boolean) {
        settings.Lock = locked
        _lock.value = locked
    }

    fun switchDarkMode() {
        val newVal = !settings.DarkMode
        settings.DarkMode = newVal
        _isDarkMode.value = newVal
    }
}