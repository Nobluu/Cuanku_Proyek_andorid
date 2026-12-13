package com.tempegoreng.cuanku

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Diagram batang: merah bila melewati batas harian, biru bila di bawahnya, garis kuning = batas. */
@Composable
fun DiagramBatang(nilai: List<Long>, batas: Long, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val maxV = maxOf(nilai.maxOrNull() ?: 1L, batas, 1L).toFloat() * 1.15f
        val slot = size.width / maxOf(nilai.size, 1)
        val lebarBatang = slot * 0.55f
        nilai.forEachIndexed { i, v ->
            val tinggi = size.height * (v.toFloat() / maxV)
            drawRect(
                color = if (v > batas) OverRed else Navy,
                topLeft = Offset(i * slot + (slot - lebarBatang) / 2f, size.height - tinggi),
                size = Size(lebarBatang, tinggi),
            )
        }
        val y = size.height - size.height * (batas.toFloat() / maxV)
        drawLine(
            color = Yellow,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
        )
    }
}

/** L-04 Grafik Bulanan (15 hari terakhir) */
@Composable
fun GrafikScreen(state: CuankuState) {
    val harian = state.hari15
    val totalKeluar = harian.sumOf { it.second }
    val overLimit = harian.count { it.second > state.batasHarian }
    val rincian = state.rincianKategori

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Pengeluaran 15 hari terakhir", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Navy)

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tren pengeluaran vs jatah harian", fontWeight = FontWeight.SemiBold)
                Text("Batas harian periode ini: ${rupiah(state.batasHarian)}", style = MaterialTheme.typography.bodySmall)
                if (totalKeluar == 0L) {
                    Text("Belum ada pengeluaran pada 15 hari terakhir.")
                } else {
                    DiagramBatang(harian.map { it.second }, state.batasHarian, Modifier.fillMaxWidth().height(180.dp))
                    Text("Biru: di bawah jatah · Merah: melebihi jatah · Garis kuning: batas harian", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoKecil("Total keluar", rupiah(totalKeluar), Modifier.weight(1f))
            InfoKecil("Over-limit", "$overLimit hari", Modifier.weight(1f))
            InfoKecil("Sisa saldo", rupiah(state.sisaSaldo), Modifier.weight(1f))
        }

        Text("Rincian kategori", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (rincian.isEmpty()) {
            Text("Belum ada data kategori.")
        } else {
            val jumlah = rincian.sumOf { it.second }.toFloat()
            rincian.forEach { (k, n) ->
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${k.label} (${(n / jumlah * 100).toInt()}%)")
                        Text(rupiah(n), fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { n / jumlah }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                }
            }
        }
    }
}
