package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettingsEntity
import com.example.data.local.DemoOfferEntity
import com.example.data.local.FunPayDatabase
import com.example.data.local.FunPaySeedData
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WalletAccountEntity
import com.example.data.repository.FunPayRepository
import com.example.util.FunPayQrPayload
import com.example.util.SoundEffects
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SendDraft(
    val recipientName: String = "",
    val recipientHandle: String = "",
    val amountText: String = "",
    val message: String = ""
)

class FunPayViewModel(
    private val repository: FunPayRepository
) : ViewModel() {

    val wallet: StateFlow<WalletAccountEntity> = repository.wallet
        .map { it ?: FunPaySeedData.defaultWallet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FunPaySeedData.defaultWallet()
        )

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val transactionCount: StateFlow<Int> = repository.transactionCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val profile: StateFlow<UserProfileEntity> = repository.profile
        .map { it ?: FunPaySeedData.defaultProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FunPaySeedData.defaultProfile()
        )

    val settings: StateFlow<AppSettingsEntity> = repository.settings
        .map { it ?: FunPaySeedData.defaultSettings() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FunPaySeedData.defaultSettings()
        )

    val offers: StateFlow<List<DemoOfferEntity>> = repository.offers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val claimedOfferCount: StateFlow<Int> = repository.claimedOfferCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    private val _isBalanceVisible = MutableStateFlow(true)
    val isBalanceVisible: StateFlow<Boolean> = _isBalanceVisible.asStateFlow()

    private val _sendDraft = MutableStateFlow(SendDraft())
    val sendDraft: StateFlow<SendDraft> = _sendDraft.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
            _isReady.value = true
        }
    }

    fun toggleBalanceVisibility() {
        _isBalanceVisible.value = !_isBalanceVisible.value
        SoundEffects.playTapChime(settings.value.soundEffectsEnabled)
    }

    fun prefillSendDraft(payload: FunPayQrPayload) {
        val amountStr = payload.amountCents?.let { cents ->
            val whole = cents / 100
            val frac = cents % 100
            if (frac == 0L) whole.toString() else "$whole.${frac.toString().padStart(2, '0')}"
        }.orEmpty()
        _sendDraft.value = SendDraft(
            recipientName = payload.name,
            recipientHandle = payload.handle,
            amountText = amountStr,
            message = payload.note
        )
    }

    fun clearSendDraft() {
        _sendDraft.value = SendDraft()
    }

    fun sendDemoMoney(
        recipientName: String,
        recipientHandle: String,
        amountCents: Long,
        message: String,
        onResult: (Result<TransactionEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.sendDemoMoney(recipientName, recipientHandle, amountCents, message)
            result.onSuccess {
                SoundEffects.playSuccessChime(settings.value.soundEffectsEnabled)
                if (settings.value.notificationsEnabled) {
                    _snackbarEvents.tryEmit("SIMULATED transfer to ${it.counterpartyName} complete")
                }
            }.onFailure {
                SoundEffects.playBlockedBuzz(settings.value.soundEffectsEnabled)
            }
            onResult(result)
        }
    }

    fun addDemoCredits(amountCents: Long, note: String = "Added virtual demo credits") {
        viewModelScope.launch {
            val result = repository.addDemoCredits(amountCents, note)
            result.onSuccess {
                SoundEffects.playSuccessChime(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit("Added demo credits (no real money)")
            }.onFailure {
                SoundEffects.playBlockedBuzz(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit(it.message ?: "Could not add demo credits")
            }
        }
    }

    fun simulateReceive(senderName: String, amountCents: Long, message: String) {
        viewModelScope.launch {
            val result = repository.simulateReceive(senderName, amountCents, message)
            result.onSuccess {
                SoundEffects.playSuccessChime(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit("Simulated incoming demo credits recorded")
            }.onFailure {
                SoundEffects.playBlockedBuzz(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit(it.message ?: "Could not simulate receive")
            }
        }
    }

    fun resetWalletBalance() {
        viewModelScope.launch {
            repository.resetWalletBalance()
            SoundEffects.playTapChime(settings.value.soundEffectsEnabled)
            _snackbarEvents.tryEmit("Demo wallet reset to FC 25,000.00")
        }
    }

    fun claimOffer(offer: DemoOfferEntity) {
        viewModelScope.launch {
            val result = repository.claimOffer(offer.id)
            result.onSuccess {
                SoundEffects.playSuccessChime(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit("Claimed ${offer.code} demo bonus!")
            }.onFailure {
                _snackbarEvents.tryEmit(it.message ?: "Offer already claimed")
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            SoundEffects.playTapChime(settings.value.soundEffectsEnabled)
            _snackbarEvents.tryEmit("Demo transaction history cleared")
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarUri: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.updateProfile(displayName, username, bio, avatarUri)
            result.onSuccess {
                SoundEffects.playTapChime(settings.value.soundEffectsEnabled)
                _snackbarEvents.tryEmit("Demo profile updated")
            }
            onResult(result)
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(settings.value.copy(darkMode = enabled))
        }
    }

    fun updateLanguage(code: String) {
        viewModelScope.launch {
            repository.updateSettings(settings.value.copy(languageCode = code))
            _snackbarEvents.tryEmit("Language updated")
        }
    }

    fun updateSoundEffects(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(settings.value.copy(soundEffectsEnabled = enabled))
            if (enabled) SoundEffects.playTapChime(true)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(settings.value.copy(notificationsEnabled = enabled))
        }
    }

    fun resetAllDemoData() {
        viewModelScope.launch {
            repository.resetAllDemoData()
            _sendDraft.value = SendDraft()
            _snackbarEvents.tryEmit("All demo data reset to defaults")
        }
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = FunPayDatabase.getInstance(application)
            val repo = FunPayRepository(db.funPayDao())
            return FunPayViewModel(repo) as T
        }
    }
}
