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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Tanggal berikutnya dengan hari-dalam-bulan [hari]; jika sudah lewat, bulan depan. */
private fun tanggalBerikutnya(hariIni: LocalDate, hari: Int): LocalDate {
    var d = hariIni.withDayOfMonth(minOf(hari, hariIni.lengthOfMonth()))
    if (!d.isAfter(hariIni)) {
        val bulanDepan = hariIni.plusMonths(1)
        d = bulanDepan.withDayOfMonth(minOf(hari, bulanDepan.lengthOfMonth()))
    }
    return d
}

/** L-02 Atur Saldo */
@Composable
fun AturSaldoScreen(state: CuankuState, onSimpan: (Long, LocalDate) -> Unit) {
    var saldoText by rememberSaveable { mutableStateOf(state.saldoAlokasi.toString()) }
    var gajianHari by rememberSaveable { mutableStateOf(state.tanggalGajian.toEpochDay()) }
    var tampilPicker by rememberSaveable { mutableStateOf(false) }

    val saldo = saldoText.toLongOrNull() ?: 0L
    val gajian = LocalDate.ofEpochDay(gajianHari)
    val sisaHari = ChronoUnit.DAYS.between(state.hariIni, gajian).toInt()

    val pesanSalah: String? = when {
        saldo <= 0L -> "Saldo harus lebih dari nol."
        sisaHari < 1 -> "Tanggal gajian harus setelah hari ini."
        else -> null
    }
    val simulasi = if (pesanSalah == null) saldo / sisaHari else 0L

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Atur Saldo & Anggaran", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Navy)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SoftBlue)) {
            Text(
                "Jatah harian dihitung dari saldo dibagi jumlah hari sampai gajian berikutnya. " +
                    "Begitu gajian tiba atau ada pengeluaran, jatah harianmu otomatis menyesuaikan.",
                Modifier.padding(16.dp),
            )
        }

        Text("Saldo yang dialokasikan (langkah 1/2)", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = saldoText,
            onValueChange = { v -> saldoText = v.filter { it.isDigit() }.take(12) },
            prefix = { Text("Rp ") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = saldo <= 0L,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { saldoText = (saldo + 500_000L).toString() }, label = { Text("+500 rb") })
            AssistChip(onClick = { saldoText = (saldo + 1_000_000L).toString() }, label = { Text("+1 jt") })
            AssistChip(onClick = { saldoText = (saldo + 2_000_000L).toString() }, label = { Text("+2 jt") })
            AssistChip(onClick = { saldoText = "" }, label = { Text("Reset") })
        }

        Text("Kapan tanggal gajian berikutnya? (langkah 2/2)", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { tampilPicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("${tanggalPendek(gajian)} · tersisa ${maxOf(sisaHari, 0)} hari")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(25, 28, 1).forEach { h ->
                AssistChip(
                    onClick = { gajianHari = tanggalBerikutnya(state.hariIni, h).toEpochDay() },
                    label = { Text("Tgl $h") },
                )
            }
        }

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4CC))) {
            Column(Modifier.padding(16.dp)) {
                Text("Simulasi jatah harianmu", fontWeight = FontWeight.SemiBold)
                if (pesanSalah == null) {
                    Text("${rupiah(simulasi)} / hari", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Rumus: ${rupiah(saldo)} ÷ $sisaHari hari")
                } else {
                    Text(pesanSalah, color = OverRed)
                }
            }
        }

        Button(
            onClick = { onSimpan(saldo, gajian) },
            enabled = pesanSalah == null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Color(0xFF1A1A1A)),
        ) { Text("Simpan Perubahan") }
    }

    if (tampilPicker) {
        PilihTanggalDialog(
            awal = gajian,
            onPilih = { gajianHari = it.toEpochDay() },
            onTutup = { tampilPicker = false },
        )
    }
}
