package com.example.wif

import android.content.Context
import com.example.wif.data.LocalDemoStore
import com.example.wif.domain.AuthRepository
import com.example.wif.domain.DemoAuthRepository
import com.example.wif.domain.DemoStore

class AppContainer(context: Context) {
    val classes: com.example.wif.domain.ClassRepository by lazy { com.example.wif.domain.DemoClassRepository(store, auth) }
    val users: com.example.wif.domain.UserRepository by lazy { com.example.wif.domain.DemoUserRepository(store, auth) }
    val store: DemoStore = LocalDemoStore(context.applicationContext)
    val auth: AuthRepository = DemoAuthRepository(store, BuildConfig.DEMO_MODE)
}
