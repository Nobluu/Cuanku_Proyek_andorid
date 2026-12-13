package com.tempegoreng.cuanku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** L-05 Pengaturan. Isi layar belum ditentukan kelompok; hanya ada tombol atur ulang data contoh. */
@Composable
fun PengaturanScreen(onReset: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Navy)
        Text("Isi layar ini belum ditentukan oleh kelompok.")
        OutlinedButton(onClick = onReset) { Text("Atur ulang data contoh") }
    }
}
