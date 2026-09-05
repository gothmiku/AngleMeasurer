package com.example.anglemeasurer.src

import android.content.Context
import android.content.SharedPreferences


class Settings(val context : Context){
    private val settings : SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var Lock : Boolean
        get() = settings.getBoolean("angle_lock", false) ?: false
        set(value) = settings.edit().putBoolean("angle_lock", value).apply()

}
