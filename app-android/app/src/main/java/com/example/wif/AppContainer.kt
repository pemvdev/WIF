package com.example.wif

import android.content.Context
import com.example.wif.data.AndroidNoticeNotifications
import com.example.wif.data.RoomDemoStore
import com.example.wif.data.LocalPdfStorage
import com.example.wif.data.Pbkdf2PasswordHasher
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.turmas.ClassRepository
import com.example.wif.domain.turmas.DemoClassRepository
import com.example.wif.domain.historico.DemoHistoryRepository
import com.example.wif.domain.avisos.DemoNoticeReader
import com.example.wif.domain.avisos.DemoNoticeRepository
import com.example.wif.domain.DemoStore
import com.example.wif.domain.usuarios.DemoUserRepository
import com.example.wif.domain.historico.HistoryRepository
import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.avisos.NoticeNotificationCoordinator
import com.example.wif.domain.avisos.NoticeReader
import com.example.wif.domain.avisos.NoticeRepository
import com.example.wif.domain.auth.PasswordHasher
import com.example.wif.domain.avisos.PdfStorage
import com.example.wif.domain.usuarios.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val store: DemoStore = RoomDemoStore(context.applicationContext)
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
            combine(
                store.data,
                auth.session,
                notifications.availability
            ) { data, session, _ -> data to session }.catch {
                runCatching {
                    notifications.cancelExcept(
                        null,
                        emptySet()
                    )
                }
            }.collectLatest { (data, session) ->
                try {
                    notificationCoordinator.reconcile(data, session)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    runCatching { notifications.cancelExcept(null, emptySet()) }
                }
            }
        }
    }
}
