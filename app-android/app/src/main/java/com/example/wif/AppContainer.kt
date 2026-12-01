package com.example.wif

import android.content.Context
import com.example.wif.data.LocalDemoStore
import com.example.wif.domain.AuthRepository
import com.example.wif.domain.DemoAuthRepository
import com.example.wif.domain.DemoStore

class AppContainer(context: Context) {
    val classes: com.example.wif.domain.ClassRepository by lazy { com.example.wif.domain.DemoClassRepository(store, auth) }
    val users: com.example.wif.domain.UserRepository by lazy { com.example.wif.domain.DemoUserRepository(store, auth) }
    val pdfStorage: com.example.wif.domain.PdfStorage = com.example.wif.data.LocalPdfStorage(context.applicationContext)
    val notices: com.example.wif.domain.NoticeRepository by lazy { com.example.wif.domain.DemoNoticeRepository(store, auth, pdfStorage) }
    val noticeReader: com.example.wif.domain.NoticeReader by lazy { com.example.wif.domain.DemoNoticeReader(store, auth, pdfStorage) }
    val store: DemoStore = LocalDemoStore(context.applicationContext)
    val auth: AuthRepository = DemoAuthRepository(store, BuildConfig.DEMO_MODE)
}
