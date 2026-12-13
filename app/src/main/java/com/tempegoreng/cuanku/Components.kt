package com.tempegoreng.cuanku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeId: Locale = Locale.forLanguageTag("id-ID")

fun rupiah(n: Long): String = "Rp " + NumberFormat.getInstance(localeId).format(n)

fun tanggalPendek(d: LocalDate): String =
    d.format(DateTimeFormatter.ofPattern("d MMM yyyy", localeId))

fun Kategori.ikon(): ImageVector = when (this) {
    Kategori.MAKAN -> Icons.Filled.Restaurant
    Kategori.TRANSPORT -> Icons.Filled.DirectionsCar
    Kategori.PULSA -> Icons.Filled.PhoneAndroid
    Kategori.BELANJA -> Icons.Filled.ShoppingBag
    Kategori.HIBURAN -> Icons.Filled.SportsEsports
    Kategori.LAINNYA -> Icons.Filled.GridView
}

@Composable
fun InfoKecil(judul: String, nilai: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SoftBlue)) {
        Column(Modifier.padding(12.dp)) {
            Text(judul, style = MaterialTheme.typography.labelMedium)
            Text(nilai, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BarisPengeluaran(p: Pengeluaran) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(p.kategori.ikon(), contentDescription = p.kategori.label, tint = Navy)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(p.kategori.label, fontWeight = FontWeight.SemiBold)
                Text(
                    if (p.catatan.isBlank()) tanggalPendek(p.tanggal) else "${p.catatan} · ${tanggalPendek(p.tanggal)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Text(rupiah(p.nominal), fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihTanggalDialog(awal: LocalDate, onPilih: (LocalDate) -> Unit, onTutup: () -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = awal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TextButton(onClick = {
                pickerState.selectedDateMillis?.let {
                    onPilih(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onTutup()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onTutup) { Text("Batal") } },
    ) {
        DatePicker(state = pickerState)
    }
}
