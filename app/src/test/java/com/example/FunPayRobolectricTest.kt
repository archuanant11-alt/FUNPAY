package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FunPayDatabase
import com.example.data.local.FunPaySeedData
import com.example.data.local.TxType
import com.example.data.repository.FunPayRepository
import com.example.util.CurrencyFormat
import com.example.util.DemoQrCodec
import com.example.util.FunPayQrPayload
import com.example.util.QrDecodeResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FunPayRobolectricTest {

    private lateinit var db: FunPayDatabase
    private lateinit var repo: FunPayRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FunPayDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = FunPayRepository(db.funPayDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `currency formatter uses fictional FC prefix and parses decimals`() {
        assertEquals("FC 1,250.50", CurrencyFormat.formatCredits(125050L))
        assertEquals("+FC 500.00", CurrencyFormat.formatSignedCredits(50000L, isPositive = true))
        assertEquals("-FC 25.75", CurrencyFormat.formatSignedCredits(2575L, isPositive = false))
        assertEquals(25050L, CurrencyFormat.parseToCents("250.5"))
        assertEquals(100000L, CurrencyFormat.parseToCents("1,000"))
        assertNull(CurrencyFormat.parseToCents("abc"))
        assertNull(CurrencyFormat.parseToCents("-50"))
        assertFalse(CurrencyFormat.formatCredits(1000L).contains("$"))
        assertFalse(CurrencyFormat.formatCredits(1000L).contains("₹"))
    }

    @Test
    fun `demo qr codec round-trips funpay payloads and blocks real payment uris`() {
        val original = FunPayQrPayload(
            name = "Nebula Arcade",
            handle = "@nebula.arcade",
            amountCents = 45000L,
            note = "VR Tokens"
        )
        val encoded = DemoQrCodec.encodePayload(original)
        val decoded = DemoQrCodec.decodeText(encoded)
        assertTrue(decoded is QrDecodeResult.ValidFunPay)
        val valid = decoded as QrDecodeResult.ValidFunPay
        assertEquals("Nebula Arcade", valid.payload.name)
        assertEquals("@nebula.arcade", valid.payload.handle)
        assertEquals(45000L, valid.payload.amountCents)
        assertEquals("VR Tokens", valid.payload.note)

        assertTrue(DemoQrCodec.decodeText("upi://pay?pa=real@bank&am=500") is QrDecodeResult.BlockedRealPayment)
        assertTrue(DemoQrCodec.decodeText("https://example.com/pay") is QrDecodeResult.BlockedRealPayment)
        assertTrue(DemoQrCodec.decodeText("random text") is QrDecodeResult.Invalid)
    }

    @Test
    fun `repository seeds offline demo vault and executes simulated send safely`() = runTest {
        repo.ensureSeeded()
        val initialWallet = repo.wallet.first()
        assertNotNull(initialWallet)
        assertEquals(FunPaySeedData.DEFAULT_WALLET_CENTS, initialWallet!!.balanceCents)

        val sendResult = repo.sendDemoMoney("Maya Lin", "@maya.funpay", 150000L, "Demo coffee")
        assertTrue(sendResult.isSuccess)
        val tx = sendResult.getOrThrow()
        assertTrue(tx.isDemo)
        assertEquals(TxType.SENT, tx.type)
        assertEquals(FunPaySeedData.DEFAULT_WALLET_CENTS - 150000L, repo.wallet.first()!!.balanceCents)

        // Insufficient balance must fail cleanly
        val failResult = repo.sendDemoMoney("Huge Demo", "@big", 99_999_999L, "Too much")
        assertTrue(failResult.isFailure)

        // Offer claim adds demo credits once
        val offer = repo.offers.first().first()
        val beforeBalance = repo.wallet.first()!!.balanceCents
        assertTrue(repo.claimOffer(offer.id).isSuccess)
        assertEquals(beforeBalance + offer.bonusCreditsCents, repo.wallet.first()!!.balanceCents)
        assertTrue(repo.claimOffer(offer.id).isFailure)
    }
}
