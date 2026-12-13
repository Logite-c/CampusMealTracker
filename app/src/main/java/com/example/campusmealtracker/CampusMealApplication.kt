package com.example.campusmealtracker

import android.app.Application
import com.example.campusmealtracker.data.AppContainer
import com.example.campusmealtracker.data.DefaultAppContainer

class CampusMealApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
