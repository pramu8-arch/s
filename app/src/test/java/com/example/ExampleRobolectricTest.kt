package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CartLine
import com.example.data.PosRepository
import com.example.data.local.AppDatabase
import com.example.util.Formatters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: PosRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = PosRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Kasir Kopi", appName)
    }

    @Test
    fun `rupiah formatting uses Indonesian dot separator`() {
        assertEquals("Rp 15.000", Formatters.formatRupiah(15000))
        assertEquals("Rp 0", Formatters.formatRupiah(0))
        assertEquals("Rp 100.000", Formatters.formatRupiah(100000))
    }

    @Test
    fun `seed menu and checkout cash calculates change accurately`() = runBlocking {
        repo.ensureSeeded()
        val categories = repo.categories.first()
        val menus = repo.menuItems.first()
        assertTrue(categories.size >= 5)
        assertTrue(menus.size >= 20)

        repo.openCashDrawer(openingCash = 100_000L, notes = "Shift malam")
        val kopi = menus.first { it.name.contains("Kopi") }
        val sate = menus.first { it.name.contains("Sate") }
        val cart = listOf(
            CartLine(kopi, 2),
            CartLine(sate, 3),
        )
        val expectedTotal = (kopi.price * 2) + (sate.price * 3)
        val receipt = repo.checkoutOrder(
            cartLines = cart,
            customerNameOrTable = "Meja 4",
            orderNote = "Kopi tanpa gula",
            paymentMethod = "TUNAI",
            paymentChannelLabel = "Tunai",
            paidAmount = 50_000L,
        )

        assertEquals(expectedTotal, receipt.transaction.totalAmount)
        assertEquals(50_000L - expectedTotal, receipt.transaction.changeAmount)
        assertEquals(2, receipt.items.size)
    }
}
