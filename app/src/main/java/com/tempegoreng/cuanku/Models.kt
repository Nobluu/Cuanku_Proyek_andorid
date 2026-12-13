package com.tempegoreng.cuanku

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Kategori(val label: String) {
    MAKAN("Makan"),
    TRANSPORT("Transport"),
    PULSA("Pulsa"),
    BELANJA("Belanja"),
    HIBURAN("Hiburan"),
    LAINNYA("Lainnya"),
}

data class Pengeluaran(
    val id: Long,
    val nominal: Long,
    val kategori: Kategori,
    val tanggal: LocalDate,
    val catatan: String,
)

/** Seluruh keadaan aplikasi. Semua angka turunan dihitung di sini supaya mudah diuji. */
data class CuankuState(
    val hariIni: LocalDate,
    val saldoAlokasi: Long,        // saldo yang dialokasikan pada awal periode
    val periodeMulai: LocalDate,   // hari saldo terakhir diatur
    val tanggalGajian: LocalDate,
    val pengeluaran: List<Pengeluaran>,
) {
    /** Total pengeluaran sejak periode dimulai. */
    val totalKeluar: Long
        get() = pengeluaran.filter { !it.tanggal.isBefore(periodeMulai) }.sumOf { it.nominal }

    val sisaSaldo: Long get() = saldoAlokasi - totalKeluar

    val sisaHari: Int
        get() = maxOf(1, ChronoUnit.DAYS.between(hariIni, tanggalGajian).toInt())

    /** Jatah harian = sisa saldo dibagi sisa hari (UC-03, dihitung ulang oleh UC-05). */
    val jatahHarian: Long get() = maxOf(0L, sisaSaldo) / sisaHari

    /** Jatah harian seandainya pengeluaran sebesar [nominal] dicatat sekarang. */
    fun jatahSetelah(nominal: Long): Long = maxOf(0L, sisaSaldo - nominal) / sisaHari

    val keluarHariIni: Long
        get() = pengeluaran.filter { it.tanggal == hariIni }.sumOf { it.nominal }

    val tigaTerakhir: List<Pengeluaran>
        get() = pengeluaran
            .sortedWith(compareByDescending<Pengeluaran> { it.tanggal }.thenByDescending { it.id })
            .take(3)

    /** Batas harian sepanjang periode, dipakai sebagai garis pembanding pada grafik. */
    val batasHarian: Long
        get() = saldoAlokasi / maxOf(1, ChronoUnit.DAYS.between(periodeMulai, tanggalGajian).toInt())

    /** Pengeluaran per hari selama 15 hari terakhir (termasuk hari ini). */
    val hari15: List<Pair<LocalDate, Long>>
        get() = (14 downTo 0).map { k ->
            val d = hariIni.minusDays(k.toLong())
            d to pengeluaran.filter { it.tanggal == d }.sumOf { it.nominal }
        }

    val rincianKategori: List<Pair<Kategori, Long>>
        get() {
            val awal = hariIni.minusDays(14)
            return pengeluaran
                .filter { !it.tanggal.isBefore(awal) }
                .groupBy { it.kategori }
                .map { (k, list) -> k to list.sumOf { it.nominal } }
                .sortedByDescending { it.second }
        }
}

/** Data contoh (belum dari database): 15 hari pengeluaran dengan saldo Rp 1.200.000. */
fun dataContoh(hariIni: LocalDate): CuankuState {
    val nominal = listOf(32000L, 45000L, 18000L, 67000L, 25000L, 90000L, 40000L, 15000L, 52000L, 30000L, 75000L, 22000L, 48000L, 35000L, 28000L)
    val kategori = listOf(
        Kategori.MAKAN, Kategori.TRANSPORT, Kategori.MAKAN, Kategori.BELANJA, Kategori.PULSA,
        Kategori.HIBURAN, Kategori.MAKAN, Kategori.TRANSPORT, Kategori.BELANJA, Kategori.MAKAN,
        Kategori.HIBURAN, Kategori.MAKAN, Kategori.TRANSPORT, Kategori.LAINNYA, Kategori.MAKAN,
    )
    val catatan = listOf(
        "Sarapan", "Ojek ke kampus", "Makan siang", "Alat tulis", "Paket data",
        "Nonton", "Makan malam", "Bensin", "Belanja bulanan", "Kopi susu",
        "Main bareng", "Makan siang", "Parkir", "Fotokopi", "Es kopi susu & roti bakar",
    )
    val list = nominal.indices.map { i ->
        Pengeluaran(
            id = i + 1L,
            nominal = nominal[i],
            kategori = kategori[i],
            tanggal = hariIni.minusDays((14 - i).toLong()),
            catatan = catatan[i],
        )
    }
    return CuankuState(
        hariIni = hariIni,
        saldoAlokasi = 1_200_000L,
        periodeMulai = hariIni.minusDays(14),
        tanggalGajian = hariIni.plusDays(14),
        pengeluaran = list,
    )
}
