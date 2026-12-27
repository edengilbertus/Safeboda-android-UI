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
    val entries = mutableStateListOf<Entry>()
    val balance get() = 25000 + entries.sumOf { if (it.cash) 0 else it.amount }
    val stops = listOf("Wandegeya", "Makerere", "Kasubi")
    val fare get() = (3500 + stop * 1500) * when (service) {
        "Car" -> 3
        "Parcel" -> 2
        else -> 1
    }
    val tracking get() = page == Page.Track
    val stages = listOf("Finding a driver", "Driver assigned", "At pickup", "On the way", "At destination")

    fun start() {
        if (!cash && balance < fare) return
        step = 0
        page = Page.Track
    }

    fun advance() {
        if (!tracking) return
        if (step < stages.lastIndex) step++ else {
            entries.add(0, Entry("$service to ${stops[stop]}", -fare, cash))
            page = Page.Receipt
        }
    }

    fun buy(title: String, cost: Int) {
        if (cost !in 1..balance) return
        entries.add(0, Entry(title, -cost))
        page = Page.Receipt
    }

    fun home() {
        page = Page.Home
        step = 0
    }

    fun reset() {
        entries.clear()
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
            Page.Track -> page = Page.Route
            else -> home()
        }
    }
}
