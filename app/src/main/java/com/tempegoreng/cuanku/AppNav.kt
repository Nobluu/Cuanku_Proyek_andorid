package com.tempegoreng.cuanku

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private data class Tab(val route: String, val label: String, val ikon: ImageVector)

private const val RUTE_TAMBAH = "tambah"

private fun NavHostController.keTab(route: String) {
    navigate(route) {
        popUpTo("beranda") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun CuankuApp(vm: CuankuViewModel = viewModel()) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    val rute = nav.currentBackStackEntryAsState().value?.destination?.route
    val tabs = listOf(
        Tab("beranda", "Beranda", Icons.Filled.Home),
        Tab("grafik", "Grafik", Icons.Filled.BarChart),
        Tab("saldo", "Saldo", Icons.Filled.AccountBalanceWallet),
        Tab("pengaturan", "Pengaturan", Icons.Filled.Settings),
    )

    Scaffold(
        bottomBar = {
            if (rute != RUTE_TAMBAH) {
                NavigationBar {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = rute == t.route,
                            onClick = { nav.keTab(t.route) },
                            icon = { Icon(t.ikon, contentDescription = t.label) },
                            label = { Text(t.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "beranda", modifier = Modifier.padding(padding)) {
            composable("beranda") {
                BerandaScreen(state, onTambah = { nav.navigate(RUTE_TAMBAH) })
            }
            composable("grafik") { GrafikScreen(state) }
            composable("saldo") {
                AturSaldoScreen(state, onSimpan = { saldo, gajian ->
                    vm.simpanSaldo(saldo, gajian)
                    nav.keTab("beranda")
                })
            }
            composable("pengaturan") { PengaturanScreen(onReset = { vm.resetDataContoh() }) }
            composable(RUTE_TAMBAH) {
                TambahPengeluaranScreen(
                    state,
                    onSimpan = { nominal, kategori, tanggal, catatan ->
                        vm.tambahPengeluaran(nominal, kategori, tanggal, catatan)
                        nav.popBackStack()
                    },
                    onTutup = { nav.popBackStack() },
                )
            }
        }
    }
}
