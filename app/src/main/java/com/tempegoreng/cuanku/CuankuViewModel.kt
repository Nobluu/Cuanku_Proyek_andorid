package com.tempegoreng.cuanku

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/** Penyimpanan masih di memori; data hilang saat proses aplikasi dimatikan. */
class CuankuViewModel : ViewModel() {
    private val _state = MutableStateFlow(dataContoh(LocalDate.now()))
    val state: StateFlow<CuankuState> = _state.asStateFlow()

    /** UC-01: atur saldo dan tanggal gajian, mulai periode baru hari ini. */
    fun simpanSaldo(saldo: Long, tanggalGajian: LocalDate) {
        _state.update {
            it.copy(saldoAlokasi = saldo, tanggalGajian = tanggalGajian, periodeMulai = it.hariIni)
        }
    }

    /** UC-02: catat pengeluaran. Jatah harian ikut berubah karena dihitung dari state (UC-05). */
    fun tambahPengeluaran(nominal: Long, kategori: Kategori, tanggal: LocalDate, catatan: String) {
        _state.update {
            val id = (it.pengeluaran.maxOfOrNull { p -> p.id } ?: 0L) + 1L
            it.copy(pengeluaran = it.pengeluaran + Pengeluaran(id, nominal, kategori, tanggal, catatan))
        }
    }

    fun resetDataContoh() {
        _state.value = dataContoh(LocalDate.now())
    }
}
