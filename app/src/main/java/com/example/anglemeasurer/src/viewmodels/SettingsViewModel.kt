package com.example.anglemeasurer.src.viewmodels

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import com.example.anglemeasurer.src.Settings

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = Settings(application)

    // Just copy and paste this shi below to add new settings (check init as well)
    private val _lock = MutableLiveData<Boolean>()
    val lock : LiveData<Boolean> get() = _lock

    init{
        _lock.value = settings.Lock
    }

    fun switchLock(){
        settings.Lock = !settings.Lock
        _lock.value = !(_lock.value)!!
    }


}