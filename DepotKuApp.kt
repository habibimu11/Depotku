package id.co.depotku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.co.depotku.data.AppUser
import id.co.depotku.data.UserRole
import java.text.NumberFormat
import java.util.Locale

private val Blue = Color(0xFF1769AA)
private val Navy = Color(0xFF102A43)
private val Muted = Color(0xFF6B7C93)
private val PageBg = Color(0xFFF3F7FB)
private val Teal = Color(0xFF16A6A1)

private enum class DepotPage(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard),
    ORDERS("Pesanan", Icons.Default.ReceiptLong),
    CUSTOMERS("Pelanggan", Icons.Default.People),
    STOCK("Stok Galon", Icons.Default.Inventory2),
    DELIVERY("Pengiriman", Icons.Default.LocalShipping),
    REPORTS("Laporan", Icons.Default.BarChart),
    SETTINGS("Pengaturan", Icons.Default.Settings)
}

@Composable
fun DepotKuApp(vm: LoginViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    when (val s = state) {
        LoginState.SignedOut -> LoginScreen(null, false, vm::login)
        LoginState.Submitting -> LoginScreen(null, true, vm::login)
        is LoginState.Error -> LoginScreen(s.message, false, vm::login)
        is LoginState.SignedIn -> MainShell(s.user, vm::logout)
    }
}

@Composable
private fun LoginScreen(error: String?, loading: Boolean, onLogin: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(PageBg).padding(22.dp), contentAlignment = Alignment.Center) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(54.dp).background(Blue, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.WaterDrop, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Text("DepotKu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Navy)
                Text("Galon Air Minum Haradin", color = Muted)
                OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
                OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true)
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = { onLogin(email, password) }, enabled = !loading && email.isNotBlank() && password.isNotBlank(), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text("Masuk ke aplikasi")
                }
                Text("Akses khusus Owner, Admin, dan Kurir", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun MainShell(user: AppUser, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf(DepotPage.DASHBOARD) }
    var drawerOpen by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val role = user.parsedRole()
    val pages = when (role) {
        UserRole.KURIR -> listOf(DepotPage.DASHBOARD, DepotPage.DELIVERY)
        UserRole.ADMIN -> listOf(DepotPage.DASHBOARD, DepotPage.ORDERS, DepotPage.CUSTOMERS, DepotPage.STOCK, DepotPage.DELIVERY)
        else -> DepotPage.values().toList()
    }
    LaunchedEffect(drawerOpen) { if (drawerOpen) drawerState.open() else drawerState.close() }
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(286.dp), drawerContainerColor = Color.White) {
                Column(Modifier.fillMaxWidth().background(Navy).padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(48.dp).background(Color(0xFF1C789F), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.WaterDrop, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Text("DepotKu", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Galon Air Minum Haradin", color = Color(0xFFD5E5F2), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text(user.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(role?.name ?: "ROLE TIDAK VALID", color = Color(0xFF9DDAD6), style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(12.dp))
                pages.forEach { page ->
                    NavigationDrawerItem(
                        icon = { Icon(page.icon, null) }, label = { Text(page.label) },
                        selected = selected == page, onClick = { selected = page; drawerOpen = false },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = Color(0xFFE8F2FB), selectedIconColor = Blue, selectedTextColor = Blue)
                    )
                }
                Spacer(Modifier.weight(1f))
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                NavigationDrawerItem(icon = { Icon(Icons.Default.Logout, null) }, label = { Text("Keluar") }, selected = false, onClick = onLogout, modifier = Modifier.padding(12.dp))
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Column(Modifier.fillMaxSize().background(PageBg)) {
            TopAppBar(
                title = { Column { Text(selected.label, fontWeight = FontWeight.Bold, color = Navy); Text("Galon Air Minum Haradin", style = MaterialTheme.typography.labelSmall, color = Muted) } },
                navigationIcon = { IconButton(onClick = { drawerOpen = true }) { Icon(Icons.Default.Menu, "Buka menu", tint = Navy) } },
                actions = { Box(Modifier.padding(end = 16.dp).size(36.dp).background(Color(0xFFE5F0F9), CircleShape), contentAlignment = Alignment.Center) { Text(user.name.take(1).uppercase(), color = Blue, fontWeight = FontWeight.Bold) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
            if (selected == DepotPage.DASHBOARD) DashboardContent(user, role) else PlaceholderPage(selected)
        }
    }
}

@Composable
private fun DashboardContent(user: AppUser, role: UserRole?) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Selamat datang, ${user.name.ifBlank { "Pengguna" }} 👋", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Navy)
            Text("Berikut ringkasan operasional depot hari ini.", color = Muted)
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("OPERASIONAL DEPOT", color = Color(0xFFB9D5E9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Air bersih, layanan terbaik.", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Pantau pesanan, stok, dan pengiriman dalam satu aplikasi.", color = Color(0xFFD5E5F2), style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Default.WaterDrop, null, tint = Color(0xFF70D2D0), modifier = Modifier.size(54.dp))
                }
            }
        }
        item {
            Text("Ringkasan hari ini", style = MaterialTheme.typography.titleMedium, color = Navy, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Pesanan", "0", "Belum ada data", Icons.Default.ReceiptLong, Modifier.weight(1f))
                MetricCard("Pendapatan", rupiah(0), "Hari ini", Icons.Default.Payments, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Stok galon", "0", "Perlu diperbarui", Icons.Default.Inventory2, Modifier.weight(1f))
                MetricCard("Pengiriman", "0", "Belum ditugaskan", Icons.Default.LocalShipping, Modifier.weight(1f))
            }
        }
        item {
            Text("Harga produk", style = MaterialTheme.typography.titleMedium, color = Navy, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            PriceRow("Air isi ulang", rupiah(7000), Icons.Default.WaterDrop)
            Spacer(Modifier.height(8.dp))
            PriceRow("Galon baru", rupiah(35000), Icons.Default.LocalDrink)
        }
        item {
            Text("Akun aktif", style = MaterialTheme.typography.titleMedium, color = Navy, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, null, tint = Teal, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(role?.name ?: "Role tidak dikenal", color = Navy, fontWeight = FontWeight.SemiBold)
                        Text("Menu ditampilkan sesuai hak akses akun.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, note: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(23.dp))
            Text(title, color = Muted, style = MaterialTheme.typography.bodySmall)
            Text(value, color = Navy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(note, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PriceRow(title: String, price: String, icon: ImageVector) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(Color(0xFFE8F2FB), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Blue)
            }
            Spacer(Modifier.width(12.dp))
            Text(title, Modifier.weight(1f), color = Navy, fontWeight = FontWeight.Medium)
            Text(price, color = Blue, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PlaceholderPage(page: DepotPage) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(page.icon, null, tint = Blue, modifier = Modifier.size(42.dp))
        Text(page.label, style = MaterialTheme.typography.headlineSmall, color = Navy, fontWeight = FontWeight.Bold)
        Text("Halaman ${page.label.lowercase()} sudah tersedia pada navigasi. Modul pengelolaan data dikembangkan pada tahap berikutnya.", color = Muted)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Text("Belum ada data untuk ditampilkan.", Modifier.padding(18.dp), color = Muted)
        }
    }
}

private fun rupiah(value: Long): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(value).replace(",00", "")
