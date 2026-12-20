package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FunPayDao {

    @Query("SELECT * FROM wallet_account WHERE id = 1")
    fun observeWallet(): Flow<WalletAccountEntity?>

    @Query("SELECT * FROM wallet_account WHERE id = 1")
    suspend fun getWalletOnce(): WalletAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletAccountEntity)

    @Query("SELECT * FROM demo_transactions ORDER BY timestampMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM demo_transactions WHERE id = :id")
    fun observeTransactionById(id: Long): Flow<TransactionEntity?>

    @Query("SELECT COUNT(*) FROM demo_transactions")
    fun observeTransactionCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<TransactionEntity>)

    @Query("DELETE FROM demo_transactions")
    suspend fun clearAllTransactions()

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("SELECT * FROM demo_offers ORDER BY isClaimed ASC, id ASC")
    fun observeOffers(): Flow<List<DemoOfferEntity>>

    @Query("SELECT * FROM demo_offers WHERE id = :offerId")
    suspend fun getOfferById(offerId: Long): DemoOfferEntity?

    @Query("SELECT COUNT(*) FROM demo_offers WHERE isClaimed = 1")
    fun observeClaimedOfferCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<DemoOfferEntity>)

    @Update
    suspend fun updateOffer(offer: DemoOfferEntity)

    @Query("DELETE FROM demo_offers")
    suspend fun clearAllOffers()

    @Transaction
    suspend fun executeDemoSend(
        recipientName: String,
        recipientHandle: String,
        amountCents: Long,
        message: String,
        txCode: String
    ): TransactionEntity? {
        val wallet = getWalletOnce() ?: return null
        if (amountCents <= 0L || wallet.balanceCents < amountCents) return null
        val newBalance = wallet.balanceCents - amountCents
        val now = System.currentTimeMillis()
        upsertWallet(
            wallet.copy(
                balanceCents = newBalance,
                totalSentCents = wallet.totalSentCents + amountCents,
                updatedAtMillis = now
            )
        )
        val tx = TransactionEntity(
            txCode = txCode,
            type = TxType.SENT,
            counterpartyName = recipientName.trim(),
            counterpartyHandle = recipientHandle.trim().ifBlank { "@funpay.demo" },
            amountCents = amountCents,
            message = message.trim(),
            timestampMillis = now,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = newBalance
        )
        val insertedId = insertTransaction(tx)
        return tx.copy(id = insertedId)
    }

    @Transaction
    suspend fun executeDemoCredit(
        type: String,
        sourceName: String,
        sourceHandle: String,
        amountCents: Long,
        message: String,
        txCode: String
    ): TransactionEntity? {
        val wallet = getWalletOnce() ?: return null
        if (amountCents <= 0L) return null
        val newBalance = wallet.balanceCents + amountCents
        val now = System.currentTimeMillis()
        upsertWallet(
            wallet.copy(
                balanceCents = newBalance,
                totalAddedCents = if (type == TxType.TOP_UP) wallet.totalAddedCents + amountCents else wallet.totalAddedCents,
                totalReceivedCents = if (type == TxType.RECEIVED || type == TxType.REWARD) wallet.totalReceivedCents + amountCents else wallet.totalReceivedCents,
                updatedAtMillis = now
            )
        )
        val tx = TransactionEntity(
            txCode = txCode,
            type = type,
            counterpartyName = sourceName.trim(),
            counterpartyHandle = sourceHandle.trim(),
            amountCents = amountCents,
            message = message.trim(),
            timestampMillis = now,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = newBalance
        )
        val insertedId = insertTransaction(tx)
        return tx.copy(id = insertedId)
    }

    @Transaction
    suspend fun executeClaimOffer(offerId: Long, txCode: String): TransactionEntity? {
        val offer = getOfferById(offerId) ?: return null
        if (offer.isClaimed) return null
        updateOffer(offer.copy(isClaimed = true))
        return executeDemoCredit(
            type = TxType.REWARD,
            sourceName = offer.title,
            sourceHandle = "@rewards.demo",
            amountCents = offer.bonusCreditsCents,
            message = "Claimed demo coupon ${offer.code}",
            txCode = txCode
        )
    }
}
