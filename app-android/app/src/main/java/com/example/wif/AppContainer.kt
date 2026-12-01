package com.example.wif

import android.content.Context
import com.example.wif.data.LocalDemoStore
import com.example.wif.data.LocalPdfStorage
import com.example.wif.domain.AuthRepository
import com.example.wif.domain.ClassRepository
import com.example.wif.domain.DemoAuthRepository
import com.example.wif.domain.DemoClassRepository
import com.example.wif.domain.DemoHistoryRepository
import com.example.wif.domain.DemoNoticeReader
import com.example.wif.domain.DemoNoticeRepository
import com.example.wif.domain.DemoStore
import com.example.wif.domain.DemoUserRepository
import com.example.wif.domain.HistoryRepository
import com.example.wif.domain.NoticeReader
import com.example.wif.domain.NoticeRepository
import com.example.wif.domain.PdfStorage
import com.example.wif.domain.UserRepository

class AppContainer(context: Context) {
    val store: DemoStore = LocalDemoStore(context.applicationContext)
    val auth: AuthRepository = DemoAuthRepository(store, BuildConfig.DEMO_MODE)
    val pdfStorage: PdfStorage = LocalPdfStorage(context.applicationContext)
    val classes: ClassRepository = DemoClassRepository(store, auth)
    val users: UserRepository = DemoUserRepository(store, auth)
    val notices: NoticeRepository = DemoNoticeRepository(store, auth, pdfStorage)
    val noticeReader: NoticeReader = DemoNoticeReader(store, auth, pdfStorage)
    val history: HistoryRepository = DemoHistoryRepository(store, auth)
}
