package com.juanperez.holocron.di

import com.juanperez.holocron.data.remote.RetrofitClient
import com.juanperez.holocron.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}

