package dev.edengilbertus.bodademo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

private val orange = Color(0xFFFF902F)
private val ink = Color(0xFF132738)
private val panel = RoundedCornerShape(18.dp)
private fun money(value: Int) = (if (value < 0) "-UGX " else "UGX ") +
    String.format(Locale.US, "%,d", kotlin.math.abs(value.toLong()))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val demo = viewModel<Demo>()
            val dark = demo.dark
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            Passenger(demo)
        }
    }
}

private val tabs = listOf(
    Page.Home to Icons.Default.Home, Page.Wallet to Icons.Default.AccountBalanceWallet,
    Page.Activity to Icons.Default.ReceiptLong, Page.Account to Icons.Default.Person
)
private val services = listOf(
    "Boda" to Icons.Default.TwoWheeler, "Car" to Icons.Default.DirectionsCar,
    "Parcel" to Icons.Default.Inventory2, "Airtime" to Icons.Default.PhoneAndroid,
    "Data" to Icons.Default.SignalCellularAlt, "Bills" to Icons.Default.Lightbulb
)

@Composable
private fun Passenger(d: Demo) {
    val root = tabs.any { it.first == d.page }
    val canBack = d.page != Page.Home && d.page != Page.Welcome
    BackHandler(canBack) { d.back() }
    val colors = if (d.dark) darkColorScheme(primary = orange, onPrimary = ink, background = ink,
        surface = Color(0xFF21394A), surfaceContainer = Color(0xFF21394A), onSurface = Color.White)
        else lightColorScheme(primary = Color(0xFF993900), onPrimary = Color.White,
            background = Color(0xFFF1F6FA), onBackground = ink, surface = Color.White, onSurface = ink)
    MaterialTheme(colorScheme = colors) {
        Scaffold(bottomBar = {
            if (root) NavigationBar {
                tabs.forEach { (page, icon) ->
                    NavigationBarItem(d.page == page, { d.page = page },
                        icon = { Icon(icon, null) }, label = { Text(page.name) })
                }
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                key(d.page) {
                    Column(Modifier.widthIn(max = 610.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (canBack && !root) IconButton(onClick = d::back) {
                                Icon(Icons.Default.ArrowBack, "Back")
                            }
                            Text("Kampala  /  Offline demo", style = MaterialTheme.typography.labelLarge)
                        }
                        when (d.page) {
                            Page.Welcome -> {
                                RouteMap(d)
                                Heading("Around Kampala")
                                Text("Try a ride, send a parcel or spend a sample balance. Everything stays on this device.")
                                Action("Try the passenger demo") { d.page = Page.Login }
                            }
                            Page.Login -> {
                                Heading("Demo sign-in")
                                Text("Sample passenger  ·  +256 7XX XXX XXX")
                                Text("Use the built-in profile. No SMS will be sent.")
                                Action("Use sample account") { d.page = Page.Code }
                            }
                            Page.Code -> {
                                Heading("Verify sample account")
                                Text("Demo code")
                                Text("4   2   0   6", style = MaterialTheme.typography.displaySmall)
                                Action("Confirm demo code", click = d::home)
                            }
                            Page.Home -> Dashboard(d)
                            Page.Route, Page.Track -> Journey(d)
                            Page.Shop -> Shop(d)
                            Page.Wallet, Page.Activity -> {
                                Heading(d.page.name)
                                if (d.page == Page.Wallet) {
                                    Balance(d)
                                    Action("Add UGX 10,000 in demo") {
                                        d.topUp(10000)
                                    }
                                }
                                Text("Recent transactions", fontWeight = FontWeight.Bold)
                                val history = d.entries.filter { d.page == Page.Activity || !it.cash }
                                if (history.isEmpty()) Text("No transactions here yet. Choose a service on Home to try one.")
                                history.forEach { Receipt(it) }
                            }
                            Page.Receipt -> {
                                Heading("Demo complete")
                                d.entries.firstOrNull()?.let { Receipt(it) }
                                Text("Remaining wallet balance: ${money(d.balance)}")
                                Action("Return home", click = d::home)
                            }
                            Page.Account -> {
                                Heading("Sample passenger")
                                Text("Kampala, Uganda · Unofficial UI study")
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Dark theme", Modifier.weight(1f))
                                    Switch(d.dark, { d.dark = it })
                                }
                                Text("Reset clears trips and purchases and restores the sample balance.")
                                Action("Reset demo session", click = d::reset)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Heading(label: String) {
    Text(label, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun Action(label: String, enabled: Boolean = true, click: () -> Unit) {
    Button(onClick = click, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(orange, ink)) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Balance(d: Demo) {
    Surface(color = if (d.dark) Color(0xFF304E62) else ink, contentColor = Color.White,
        shape = panel, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Demo wallet", color = orange)
            Heading(money(d.balance))
        }
    }
}

@Composable
private fun Receipt(entry: Entry) {
    Column {
        Text(entry.title, fontWeight = FontWeight.SemiBold)
        Text("${money(entry.amount)}  ·  ${if (entry.cash) "Cash" else "Wallet"}")
        HorizontalDivider(Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun Dashboard(d: Demo) {
    Heading("Hello, passenger")
    Box(Modifier.clip(panel).clickable(onClickLabel = "View wallet", role = Role.Button) {
        d.page = Page.Wallet
    }) { Balance(d) }
    Surface(color = orange, contentColor = ink, shape = panel) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Choose a service", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            services.chunked(3).forEachIndexed { index, group ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.forEach { (name, icon) ->
                        Surface(onClick = {
                            d.service = name
                            d.page = if (index == 0) Page.Route else Page.Shop
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(name, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
    Text("Quick trip from Nakasero", style = MaterialTheme.typography.titleMedium)
    d.stops.forEachIndexed { i, place ->
        Surface(onClick = { d.stop = i; d.service = "Boda"; d.page = Page.Route }, shape = panel) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, null)
                Text(place, Modifier.weight(1f).padding(horizontal = 8.dp))
                Text("Boda")
            }
        }
    }
}

@Composable
private fun Journey(d: Demo) {
    Heading(if (d.tracking) d.stages[d.step] else "${d.service} from Nakasero")
    RouteMap(d)
    if (d.tracking) {
        Text("${d.service} · Nakasero to ${d.stops[d.stop]}")
        Text("${money(d.fare)} · ${if (d.cash) "Cash" else "Wallet"}")
        LinearProgressIndicator(progress = { (d.step + 1) / 5f }, modifier = Modifier.fillMaxWidth())
        Action(listOf("Match driver", "Arrive at pickup", "Start trip", "Reach destination", "Finish trip")[d.step],
            click = d::advance)
        TextButton(onClick = d::home) { Text("Cancel simulation") }
    } else {
        Text("Drop-off", fontWeight = FontWeight.Bold)
        Column(Modifier.selectableGroup()) {
            d.stops.forEachIndexed { index, name -> Choice(name, index == d.stop) { d.stop = index } }
        }
        Heading(money(d.fare))
        Column(Modifier.selectableGroup()) {
            Choice("Wallet · ${money(d.balance)}", !d.cash) { d.cash = false }
            Choice("Cash", d.cash) { d.cash = true }
        }
        val enough = d.cash || d.balance >= d.fare
        if (!enough) Text("Wallet balance too low. Select cash or add demo funds in Wallet.")
        Action("Confirm demo ${d.service.lowercase()}", enough, d::start)
    }
}

@Composable
private fun Choice(name: String, selected: Boolean, choose: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = choose).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null, modifier = Modifier.padding(horizontal = 12.dp))
        Text(name)
    }
}

@Composable
private fun Shop(d: Demo) {
    val products = when (d.service) {
        "Data" -> listOf("500 MB" to 2000, "2 GB" to 6000)
        "Bills" -> listOf("Electricity" to 15000, "Water" to 10000)
        else -> listOf("Airtime" to 1000, "Airtime" to 5000)
    }
    Heading(d.service)
    Balance(d)
    var selected by remember { mutableIntStateOf(0) }
    Column(Modifier.selectableGroup()) {
        products.forEachIndexed { i, (product, cost) ->
            Choice("$product · ${money(cost)}", i == selected) { selected = i }
        }
    }
    val (product, cost) = products[selected]
    Text(if (cost > d.balance) "Add demo funds in Wallet to continue." else "For the sample account only.")
    Action("Simulate payment of ${money(cost)}", cost <= d.balance) { d.buy(product, cost) }
}

@Composable
private fun RouteMap(d: Demo) {
    val progress by animateFloatAsState(if (d.tracking) (d.step - 2).coerceAtLeast(0) / 2f else 0f,
        label = "Trip position")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(170.dp).clip(panel).background(Color(0xFFE2EBE6))) {
            fun point(x: Float, y: Float) = Offset(x * size.width, y * size.height)
            for (i in -1..6) {
                val x = i / 5f
                drawLine(Color.White, point(x, 0f), point(x + .15f, 1f), 7.dp.toPx())
                drawLine(Color.White, point(0f, x), point(1f, x - .23f), 5.dp.toPx())
            }
            val start = point(.12f, .77f)
            val bend = point(.44f, .39f)
            val end = point(.63f + .12f * d.stop, .17f + .21f * d.stop)
            for ((a, b) in listOf(start to bend, bend to end)) {
                drawLine(ink, a, b, 5.dp.toPx(), StrokeCap.Round)
            }
            drawCircle(ink, 9.dp.toPx(), end)
            drawCircle(Color.White, 4.dp.toPx(), end)
            val pos = if (progress <= .5f) start + (bend - start) * (progress * 2)
                else bend + (end - bend) * (progress * 2 - 1)
            drawCircle(ink, 12.dp.toPx(), pos)
            drawCircle(orange, 8.dp.toPx(), pos)
        }
        Text("Sample route: Nakasero to ${d.stops[d.stop]}", style = MaterialTheme.typography.bodyMedium)
    }
}
