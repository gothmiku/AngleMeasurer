package com.example.anglemeasurer.src

import android.content.Context
import android.content.SharedPreferences


class Settings(val context : Context){
    private val settings : SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var Lock : Boolean
        get() = settings.getBoolean("angle_lock", false)
        set(value) = settings.edit().putBoolean("angle_lock", value).apply()

    var DarkMode : Boolean
        get() = settings.getBoolean("dark_mode", true)
        set(value) = settings.edit().putBoolean("dark_mode", value).apply()

    var TargetAngle : Int
        get() = settings.getInt("target_angle", 0)
        set(value) = settings.edit().putInt("target_angle", value).apply()

    var IsTargetEnabled : Boolean
        get() = settings.getBoolean("is_target_enabled", false)
        set(value) = settings.edit().putBoolean("is_target_enabled", value).apply()

}
