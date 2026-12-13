package com.tempegoreng.cuanku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate

/** L-03 Tambah Pengeluaran */
@Composable
fun TambahPengeluaranScreen(
    state: CuankuState,
    onSimpan: (Long, Kategori, LocalDate, String) -> Unit,
    onTutup: () -> Unit,
) {
    var nominalText by rememberSaveable { mutableStateOf("") }
    var kategoriNama by rememberSaveable { mutableStateOf<String?>(null) }
    var tanggalHari by rememberSaveable { mutableStateOf(state.hariIni.toEpochDay()) }
    var catatan by rememberSaveable { mutableStateOf("") }
    var tampilPicker by rememberSaveable { mutableStateOf(false) }

    val nominal = nominalText.toLongOrNull() ?: 0L
    val kategori = kategoriNama?.let { Kategori.valueOf(it) }
    val tanggal = LocalDate.ofEpochDay(tanggalHari)
    val bolehSimpan = nominal > 0L && kategori != null
    val lewatJatah = nominal > state.jatahHarian

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onTutup) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") }
            Text("Catat Pengeluaran", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Navy)
        }

        OutlinedTextField(
            value = nominalText,
            onValueChange = { v -> nominalText = v.filter { it.isDigit() }.take(10) },
            label = { Text("Jumlah pengeluaran") },
            prefix = { Text("Rp ") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(10_000L to "+10 rb", 20_000L to "+20 rb", 50_000L to "+50 rb", 100_000L to "+100 rb").forEach { (n, label) ->
                AssistChip(onClick = { nominalText = (nominal + n).toString() }, label = { Text(label) })
            }
        }

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SoftBlue)) {
            Column(Modifier.padding(16.dp)) {
                Text("Jatah harian setelah ini", style = MaterialTheme.typography.labelMedium)
                Text(rupiah(state.jatahSetelah(nominal)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Sebelumnya ${rupiah(state.jatahHarian)}")
                if (lewatJatah) {
                    Text("Pengeluaran ini melebihi jatah harian; jatah hari-hari berikutnya akan berkurang.", color = OverRed)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pilih kategori", fontWeight = FontWeight.SemiBold)
            Text("Wajib dipilih", style = MaterialTheme.typography.labelMedium, color = Navy)
        }
        Kategori.entries.chunked(3).forEach { baris ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                baris.forEach { k ->
                    FilterChip(
                        selected = kategori == k,
                        onClick = { kategoriNama = k.name },
                        label = { Text(k.label) },
                        leadingIcon = { Icon(k.ikon(), contentDescription = null) },
                    )
                }
            }
        }

        OutlinedButton(onClick = { tampilPicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Tanggal transaksi: ${tanggalPendek(tanggal)}")
        }
        OutlinedTextField(
            value = catatan,
            onValueChange = { catatan = it.take(80) },
            label = { Text("Catatan (opsional)") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (kategori == null && nominal > 0L) {
            Text("Pilih kategori terlebih dahulu.", color = OverRed)
        }

        Button(
            onClick = { if (kategori != null) onSimpan(nominal, kategori, tanggal, catatan.trim()) },
            enabled = bolehSimpan,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Color(0xFF1A1A1A)),
        ) { Text("Simpan Pengeluaran") }
    }

    if (tampilPicker) {
        PilihTanggalDialog(
            awal = tanggal,
            onPilih = { tanggalHari = it.toEpochDay() },
            onTutup = { tampilPicker = false },
        )
    }
}
