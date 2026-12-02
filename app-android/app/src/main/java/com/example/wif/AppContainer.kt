package com.example.wif

import android.content.Context
import com.example.wif.data.AndroidNoticeNotifications
import com.example.wif.data.LocalDemoStore
import com.example.wif.data.LocalPdfStorage
import com.example.wif.data.Pbkdf2PasswordHasher
import com.example.wif.domain.AuthRepository
import com.example.wif.domain.ClassRepository
import com.example.wif.domain.DemoClassRepository
import com.example.wif.domain.DemoHistoryRepository
import com.example.wif.domain.DemoNoticeReader
import com.example.wif.domain.DemoNoticeRepository
import com.example.wif.domain.DemoStore
import com.example.wif.domain.DemoUserRepository
import com.example.wif.domain.HistoryRepository
import com.example.wif.domain.LocalAuthRepository
import com.example.wif.domain.NoticeNotificationCoordinator
import com.example.wif.domain.NoticeReader
import com.example.wif.domain.NoticeRepository
import com.example.wif.domain.PasswordHasher
import com.example.wif.domain.PdfStorage
import com.example.wif.domain.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val store: DemoStore = LocalDemoStore(context.applicationContext)
    private val passwordHasher: PasswordHasher = Pbkdf2PasswordHasher()
    val auth: AuthRepository = LocalAuthRepository(store, passwordHasher)
    val pdfStorage: PdfStorage = LocalPdfStorage(context.applicationContext)
    val classes: ClassRepository = DemoClassRepository(store, auth)
    val users: UserRepository = DemoUserRepository(store, auth, passwordHasher)
    val notices: NoticeRepository = DemoNoticeRepository(store, auth, pdfStorage)
    val noticeReader: NoticeReader = DemoNoticeReader(store, auth, pdfStorage)
    val history: HistoryRepository = DemoHistoryRepository(store, auth)
    val notifications = AndroidNoticeNotifications(context.applicationContext)
    private val notificationCoordinator = NoticeNotificationCoordinator(store, auth, notifications)
    private val notificationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        notificationScope.launch {
            combine(store.data, auth.session, notifications.availability) { data, session, _ -> data to session }.catch { runCatching { notifications.cancelExcept(null, emptySet()) } }.collectLatest { (data, session) ->
                try { notificationCoordinator.reconcile(data, session) } catch (error: CancellationException) { throw error } catch (_: Exception) { runCatching { notifications.cancelExcept(null, emptySet()) } }
            }
        }
    }
}
