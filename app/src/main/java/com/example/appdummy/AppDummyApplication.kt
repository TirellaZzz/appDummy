package com.example.appdummy

import android.app.Application
import com.example.appdummy.data.di.AppContainer
import com.example.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}