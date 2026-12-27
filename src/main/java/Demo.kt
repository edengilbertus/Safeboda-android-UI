package dev.edengilbertus.bodademo

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel

enum class Page { Welcome, Login, Code, Home, Route, Track, Receipt, Wallet, Activity, Account, Shop }

data class Entry(val title: String, val amount: Int, val cash: Boolean = false)

class Demo : ViewModel() {
    var page by mutableStateOf(Page.Welcome)
    var service by mutableStateOf("Boda")
    var stop by mutableIntStateOf(0)
    var cash by mutableStateOf(false)
    var dark by mutableStateOf(false)
    var step by mutableIntStateOf(0)
        private set
    private val ledger = mutableStateListOf<Entry>()
    val entries: List<Entry> get() = ledger
    val balance get() = 25000 + entries.sumOf { if (it.cash) 0 else it.amount }
    val stops = listOf("Wandegeya", "Makerere", "Kasubi")
    val fare get() = (3500 + stop * 1500) * when (service) {
        "Car" -> 3
        "Parcel" -> 2
        else -> 1
    }
    val tracking get() = page == Page.Track
    val stages = listOf("Finding a driver", "Driver assigned", "At pickup", "On the way", "At destination")

    private var confirmed: Entry? = null

    fun start() {
        if (tracking || stop !in stops.indices || (!cash && balance < fare)) return
        confirmed = Entry("$service to ${stops[stop]}", -fare, cash)
        step = 0
        page = Page.Track
    }

    fun advance() {
        if (!tracking) return
        if (step < stages.lastIndex) step++ else {
            ledger.add(0, confirmed ?: return)
            confirmed = null
            page = Page.Receipt
        }
    }

    fun topUp(amount: Int) {
        if (!tracking && amount in 1..(Int.MAX_VALUE - balance)) {
            ledger.add(0, Entry("Demo top-up", amount))
        }
    }

    fun buy(title: String, cost: Int) {
        if (tracking || cost !in 1..balance) return
        ledger.add(0, Entry(title, -cost))
        page = Page.Receipt
    }

    fun home() {
        confirmed = null
        page = Page.Home
        step = 0
    }

    fun reset() {
        confirmed = null
        ledger.clear()
        service = "Boda"
        cash = false
        stop = 0
        step = 0
        page = Page.Welcome
    }

    fun back() {
        when (page) {
            Page.Login -> page = Page.Welcome
            Page.Code -> page = Page.Login
            Page.Track -> {
                confirmed = null
                step = 0
                page = Page.Route
            }
            else -> home()
        }
    }
}
