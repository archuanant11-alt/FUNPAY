package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object TxType {
    const val SENT = "SENT"
    const val RECEIVED = "RECEIVED"
    const val TOP_UP = "TOP_UP"
    const val REWARD = "REWARD"
    const val RESET = "RESET"
}

@Entity(tableName = "wallet_account")
data class WalletAccountEntity(
    @PrimaryKey val id: Int = 1,
    val balanceCents: Long,
    val totalAddedCents: Long,
    val totalSentCents: Long,
    val totalReceivedCents: Long,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "demo_transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val txCode: String,
    val type: String,
    val counterpartyName: String,
    val counterpartyHandle: String,
    val amountCents: Long,
    val message: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val status: String = "SIMULATED",
    val isDemo: Boolean = true,
    val balanceAfterCents: Long
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val username: String,
    val avatarUri: String? = null,
    val bio: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val darkMode: Boolean = true,
    val languageCode: String = "EN",
    val soundEffectsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
)

@Entity(tableName = "demo_offers")
data class DemoOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val code: String,
    val category: String,
    val bonusCreditsCents: Long,
    val isClaimed: Boolean = false,
    val bannerKey: String
)
