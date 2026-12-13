package com.tempegoreng.cuanku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** L-01 Beranda */
@Composable
fun BerandaScreen(state: CuankuState, onTambah: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Cuanku", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Navy)

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Navy)) {
            Column(Modifier.padding(20.dp)) {
                Text("Jatah harian hari ini", color = Color.White.copy(alpha = 0.8f))
                Text(
                    rupiah(state.jatahHarian),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Yellow,
                )
                Text(
                    "Tersisa ${state.sisaHari} hari sampai gajian (${tanggalPendek(state.tanggalGajian)})",
                    color = Color.White,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoKecil("Sisa saldo", rupiah(state.sisaSaldo), Modifier.weight(1f))
            InfoKecil("Keluar hari ini", rupiah(state.keluarHariIni), Modifier.weight(1f))
        }

        Button(
            onClick = onTambah,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Color(0xFF1A1A1A)),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Tambah pengeluaran")
        }

        Text("Pengeluaran terakhir", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (state.tigaTerakhir.isEmpty()) {
            Text("Belum ada pengeluaran. Ketuk “Tambah pengeluaran” untuk mencatat yang pertama.")
        } else {
            state.tigaTerakhir.forEach { BarisPengeluaran(it) }
        }
    }
}
