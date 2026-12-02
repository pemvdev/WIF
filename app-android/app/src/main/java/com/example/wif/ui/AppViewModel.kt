package com.example.wif.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wif.AppContainer
import com.example.wif.domain.DemoData
import com.example.wif.domain.DomainException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(val container: AppContainer) : ViewModel() {
    private val mutableMessage = MutableStateFlow<String?>(null)
    val message = mutableMessage.asStateFlow()
    private val mutableBusy = MutableStateFlow(false)
    val busy = mutableBusy.asStateFlow()
    val session = container.auth.session
    val data = container.store.data.map { it.copy(credentials = emptyList()) }.catch {
        mutableMessage.value =
            "Não foi possível carregar os dados locais. Tente reabrir o aplicativo."
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DemoData(credentials = emptyList()))

    fun execute(success: String? = null, action: suspend () -> Unit) {
        if (mutableBusy.value) return
        mutableBusy.value = true
        viewModelScope.launch {
            try {
                action()
                if (success != null) mutableMessage.value = success
            } catch (error: CancellationException) {
                throw error
            } catch (error: DomainException) {
                mutableMessage.value = error.message
            } catch (_: Exception) {
                mutableMessage.value = "Não foi possível concluir a operação. Tente novamente."
            } finally {
                mutableBusy.value = false
            }
        }
    }

    fun clearMessage() {
        mutableMessage.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AppViewModel(container) as T
            }
    }
}
