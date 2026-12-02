package com.example.wif

import android.app.Application

class WifApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
