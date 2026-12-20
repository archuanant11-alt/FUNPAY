package com.example.data.repository

import com.example.data.local.AppSettingsEntity
import com.example.data.local.DemoOfferEntity
import com.example.data.local.FunPayDao
import com.example.data.local.FunPaySeedData
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.data.local.UserProfileEntity
import com.example.data.local.WalletAccountEntity
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class FunPayRepository(private val dao: FunPayDao) {

    val wallet: Flow<WalletAccountEntity?> = dao.observeWallet()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val transactionCount: Flow<Int> = dao.observeTransactionCount()
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val settings: Flow<AppSettingsEntity?> = dao.observeSettings()
    val offers: Flow<List<DemoOfferEntity>> = dao.observeOffers()
    val claimedOfferCount: Flow<Int> = dao.observeClaimedOfferCount()

    fun observeTransaction(id: Long): Flow<TransactionEntity?> = dao.observeTransactionById(id)

    suspend fun ensureSeeded() {
        val existingWallet = dao.getWalletOnce()
        if (existingWallet == null) {
            val now = System.currentTimeMillis()
            dao.upsertWallet(FunPaySeedData.defaultWallet(now))
            dao.upsertProfile(FunPaySeedData.defaultProfile())
            dao.upsertSettings(FunPaySeedData.defaultSettings())
            dao.insertTransactions(FunPaySeedData.initialTransactions(now))
            dao.insertOffers(FunPaySeedData.initialOffers())
        } else {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(FunPaySeedData.defaultProfile())
            }
            if (dao.getSettingsOnce() == null) {
                dao.upsertSettings(FunPaySeedData.defaultSettings())
            }
        }
    }

    suspend fun sendDemoMoney(
        recipientName: String,
        recipientHandle: String,
        amountCents: Long,
        message: String
    ): Result<TransactionEntity> {
        val cleanName = recipientName.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a recipient display name."))
        }
        if (amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("Amount must be greater than FC 0.00."))
        }
        if (amountCents > 100_000_000L) {
            return Result.failure(IllegalArgumentException("Maximum simulated transfer is FC 1,000,000.00."))
        }
        val tx = dao.executeDemoSend(
            recipientName = cleanName,
            recipientHandle = recipientHandle.trim().ifBlank { "@${cleanName.lowercase().replace(Regex("[^a-z0-9]"), "").take(14)}.demo" },
            amountCents = amountCents,
            message = message.trim().ifBlank { "Simulated FunPay transfer" },
            txCode = generateTxCode()
        )
        return if (tx != null) {
            Result.success(tx)
        } else {
            Result.failure(IllegalStateException("Insufficient demo wallet credits."))
        }
    }

    suspend fun addDemoCredits(
        amountCents: Long,
        note: String = "Added virtual demo credits"
    ): Result<TransactionEntity> {
        if (amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("Enter a positive demo credit amount."))
        }
        if (amountCents > 50_000_000L) {
            return Result.failure(IllegalArgumentException("Add up to FC 500,000.00 at a time."))
        }
        val tx = dao.executeDemoCredit(
            type = TxType.TOP_UP,
            sourceName = "Demo Credit Top-Up",
            sourceHandle = "@vault.demo",
            amountCents = amountCents,
            message = note.trim().ifBlank { "Added virtual demo credits" },
            txCode = generateTxCode()
        )
        return if (tx != null) Result.success(tx)
        else Result.failure(IllegalStateException("Unable to update demo wallet."))
    }

    suspend fun simulateReceive(
        senderName: String,
        amountCents: Long,
        message: String
    ): Result<TransactionEntity> {
        if (senderName.isBlank() || amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("Valid sender and amount required."))
        }
        val tx = dao.executeDemoCredit(
            type = TxType.RECEIVED,
            sourceName = senderName.trim(),
            sourceHandle = "@${senderName.lowercase().replace(Regex("[^a-z0-9]"), "").take(12)}.demo",
            amountCents = amountCents,
            message = message.trim().ifBlank { "Simulated incoming credits" },
            txCode = generateTxCode()
        )
        return if (tx != null) Result.success(tx)
        else Result.failure(IllegalStateException("Unable to simulate incoming demo credits."))
    }

    suspend fun resetWalletBalance() {
        val now = System.currentTimeMillis()
        val current = dao.getWalletOnce()
        val baseBalance = FunPaySeedData.DEFAULT_WALLET_CENTS
        dao.upsertWallet(
            WalletAccountEntity(
                id = 1,
                balanceCents = baseBalance,
                totalAddedCents = (current?.totalAddedCents ?: 0L),
                totalSentCents = (current?.totalSentCents ?: 0L),
                totalReceivedCents = (current?.totalReceivedCents ?: 0L),
                updatedAtMillis = now
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                txCode = generateTxCode(),
                type = TxType.RESET,
                counterpartyName = "Wallet Reset",
                counterpartyHandle = "@system.demo",
                amountCents = baseBalance,
                message = "Demo balance reset to default",
                timestampMillis = now,
                status = "SIMULATED",
                isDemo = true,
                balanceAfterCents = baseBalance
            )
        )
    }

    suspend fun claimOffer(offerId: Long): Result<TransactionEntity> {
        val tx = dao.executeClaimOffer(offerId, generateTxCode())
        return if (tx != null) Result.success(tx)
        else Result.failure(IllegalStateException("Offer already claimed or unavailable."))
    }

    suspend fun clearHistory() {
        dao.clearAllTransactions()
    }

    suspend fun updateProfile(displayName: String, username: String, bio: String, avatarUri: String?): Result<Unit> {
        val cleanName = displayName.trim()
        val cleanUser = username.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        if (cleanUser.length < 3) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        }
        val normalizedHandle = if (cleanUser.startsWith("@")) cleanUser else "@$cleanUser"
        dao.upsertProfile(
            UserProfileEntity(
                id = 1,
                displayName = cleanName,
                username = normalizedHandle,
                avatarUri = avatarUri,
                bio = bio.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings)
    }

    suspend fun resetAllDemoData() {
        val now = System.currentTimeMillis()
        dao.clearAllTransactions()
        dao.clearAllOffers()
        dao.upsertWallet(FunPaySeedData.defaultWallet(now))
        dao.upsertProfile(FunPaySeedData.defaultProfile())
        dao.upsertSettings(FunPaySeedData.defaultSettings())
        dao.insertTransactions(FunPaySeedData.initialTransactions(now))
        dao.insertOffers(FunPaySeedData.initialOffers())
    }

    private fun generateTxCode(): String {
        val number = Random.nextInt(1000, 9999)
        val suffix = ('A'..'Z').random()
        return "FP-DEMO-$number$suffix"
    }
}
