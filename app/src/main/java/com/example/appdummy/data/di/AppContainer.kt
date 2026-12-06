package com.example.appdummy.data.di

import com.example.appdummy.data.repository.LibrosRepository
import android.content.Context
import com.example.appdummy.data.datasource.local.AppDatabase
import com.example.appdummy.data.datasource.local.LocalDataSource
import okhttp3.OkHttpClient
import com.example.appdummy.data.datasource.remote.RetrofitClient
import com.example.appdummy.data.datasource.remote.RemoteDataSource
import com.example.appdummy.utils.ObservadorConectividad

interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
    val observadorConectividad: ObservadorConectividad
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database by lazy {
        AppDatabase.getDatabase(context)
    }

    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.libroDao())
    }

    override val okHttpClient: OkHttpClient by lazy {
        RetrofitClient.okHttpClient
    }

    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.openLibraryApiService)
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource)
    }

    override val observadorConectividad: ObservadorConectividad by lazy {
        ObservadorConectividad(context.applicationContext)
    }
}
