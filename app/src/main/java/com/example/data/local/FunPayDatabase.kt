package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WalletAccountEntity::class,
        TransactionEntity::class,
        UserProfileEntity::class,
        AppSettingsEntity::class,
        DemoOfferEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FunPayDatabase : RoomDatabase() {
    abstract fun funPayDao(): FunPayDao

    companion object {
        @Volatile
        private var INSTANCE: FunPayDatabase? = null

        fun getInstance(context: Context): FunPayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FunPayDatabase::class.java,
                    "funpay_demo.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object FunPaySeedData {
    const val DEFAULT_WALLET_CENTS = 2500000L // FC 25,000.00
    const val HOUR_MS = 3_600_000L
    const val DAY_MS = 86_400_000L

    fun defaultProfile() = UserProfileEntity(
        id = 1,
        displayName = "Aria Vance",
        username = "@aria.funpay",
        avatarUri = null,
        bio = "Arcade fan & demo credit explorer"
    )

    fun defaultWallet(now: Long = System.currentTimeMillis()) = WalletAccountEntity(
        id = 1,
        balanceCents = DEFAULT_WALLET_CENTS,
        totalAddedCents = 3000000L,
        totalSentCents = 750000L,
        totalReceivedCents = 250000L,
        updatedAtMillis = now
    )

    fun defaultSettings() = AppSettingsEntity(
        id = 1,
        darkMode = true,
        languageCode = "EN",
        soundEffectsEnabled = true,
        notificationsEnabled = true
    )

    fun initialTransactions(now: Long = System.currentTimeMillis()): List<TransactionEntity> = listOf(
        TransactionEntity(
            txCode = "FP-DEMO-9041",
            type = TxType.TOP_UP,
            counterpartyName = "FunPay Starter Vault",
            counterpartyHandle = "@vault.demo",
            amountCents = 3000000L,
            message = "Welcome demo credits (no real money)",
            timestampMillis = now - 5 * DAY_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 3000000L
        ),
        TransactionEntity(
            txCode = "FP-DEMO-9042",
            type = TxType.SENT,
            counterpartyName = "Nebula Arcade Cafe",
            counterpartyHandle = "@nebula.arcade",
            amountCents = 240000L,
            message = "VR lounge tokens",
            timestampMillis = now - 3 * DAY_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 2760000L
        ),
        TransactionEntity(
            txCode = "FP-DEMO-9043",
            type = TxType.RECEIVED,
            counterpartyName = "Rohan Mehta",
            counterpartyHandle = "@rohan.demo",
            amountCents = 150000L,
            message = "Trivia night split",
            timestampMillis = now - 2 * DAY_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 2910000L
        ),
        TransactionEntity(
            txCode = "FP-DEMO-9044",
            type = TxType.SENT,
            counterpartyName = "Starlight Cinema Club",
            counterpartyHandle = "@starlight.movies",
            amountCents = 320000L,
            message = "Sci-fi marathon seats",
            timestampMillis = now - 1 * DAY_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 2590000L
        ),
        TransactionEntity(
            txCode = "FP-DEMO-9045",
            type = TxType.REWARD,
            counterpartyName = "Streak Bonus Spinner",
            counterpartyHandle = "@rewards.demo",
            amountCents = 100000L,
            message = "Daily entertainment bonus",
            timestampMillis = now - 8 * HOUR_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 2690000L
        ),
        TransactionEntity(
            txCode = "FP-DEMO-9046",
            type = TxType.SENT,
            counterpartyName = "Maya Lin",
            counterpartyHandle = "@maya.funpay",
            amountCents = 190000L,
            message = "Simulated coffee treat",
            timestampMillis = now - 2 * HOUR_MS,
            status = "SIMULATED",
            isDemo = true,
            balanceAfterCents = 2500000L
        )
    )

    fun initialOffers(): List<DemoOfferEntity> = listOf(
        DemoOfferEntity(
            title = "Neon Arcade Drop",
            subtitle = "Claim fictional bonus tokens for your demo wallet playground.",
            code = "ARCADE500",
            category = "Gaming",
            bonusCreditsCents = 50000L,
            isClaimed = false,
            bannerKey = "arcade"
        ),
        DemoOfferEntity(
            title = "Starlight Movie Night",
            subtitle = "Entertainment-only demo voucher adds virtual FunCredits.",
            code = "CINEMA750",
            category = "Movies",
            bonusCreditsCents = 75000L,
            isClaimed = false,
            bannerKey = "cinema"
        ),
        DemoOfferEntity(
            title = "Synthwave Music Pass",
            subtitle = "Pretend concert perk celebrating offline payment fun.",
            code = "BEAT300",
            category = "Music",
            bonusCreditsCents = 30000L,
            isClaimed = false,
            bannerKey = "music"
        ),
        DemoOfferEntity(
            title = "Midnight Boba Boost",
            subtitle = "Demo café sticker reward with instant virtual credits.",
            code = "BOBA250",
            category = "Cafe",
            bonusCreditsCents = 25000L,
            isClaimed = false,
            bannerKey = "cafe"
        ),
        DemoOfferEntity(
            title = "Cosmic Crown Club",
            subtitle = "Royal FunPay simulation badge bonus — 100% free forever.",
            code = "CROWN1000",
            category = "VIP Demo",
            bonusCreditsCents = 100000L,
            isClaimed = false,
            bannerKey = "crown"
        ),
        DemoOfferEntity(
            title = "Weekend Squad Split",
            subtitle = "Extra practice credits for trying QR scan simulations.",
            code = "SQUAD400",
            category = "Social",
            bonusCreditsCents = 40000L,
            isClaimed = false,
            bannerKey = "squad"
        )
    )
}
