package com.example.appdummy.data.di

import com.example.appdummy.data.repository.LibrosRepository
import android.content.Context
import com.example.appdummy.data.datasource.local.AppDatabase
import com.example.appdummy.data.datasource.local.LocalDataSource

interface AppContainer {
    val librosRepository: LibrosRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database by lazy {
        AppDatabase.getDatabase(context)
    }

    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.libroDao())
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource)
    }
}
