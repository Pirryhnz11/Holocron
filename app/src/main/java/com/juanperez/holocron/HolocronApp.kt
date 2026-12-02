package com.juanperez.holocron

import android.app.Application
import com.juanperez.holocron.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}

