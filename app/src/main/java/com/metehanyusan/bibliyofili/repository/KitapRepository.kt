package com.metehanyusan.bibliyofili.repository

import androidx.lifecycle.LiveData
import com.metehanyusan.bibliyofili.data.Kitap
import com.metehanyusan.bibliyofili.data.KitapDao
import com.metehanyusan.bibliyofili.data.OkumaDurumu

class KitapRepository(private val kitapDao: KitapDao) {

    val tumKitaplar: LiveData<List<Kitap>> = kitapDao.tumKitaplar()

    fun kitaplariDurumaGoreGetir(durum: OkumaDurumu): LiveData<List<Kitap>> {
        return kitapDao.kitaplariDurumaGoreGetir(durum)
    }

    fun kitaplariKategoriyeGoreGetir(kategori: String): LiveData<List<Kitap>> {
        return kitapDao.kitaplariKategoriyeGoreGetir(kategori)
    }

    suspend fun kitapEkle(kitap: Kitap) {
        kitapDao.kitapEkle(kitap)
    }

    suspend fun kitapGuncelle(kitap: Kitap) {
        kitapDao.kitapGuncelle(kitap)
    }

    suspend fun kitapSil(kitap: Kitap) {
        kitapDao.kitapSil(kitap)
    }

    suspend fun aktifOkunanKitap(): Kitap? {
        return kitapDao.aktifOkunanKitap()
    }

    suspend fun kitapSayisi(): Int {
        return kitapDao.kitapSayisi()
    }

    suspend fun okunanKitapSayisi(): Int {
        return kitapDao.okunanKitapSayisi()
    }

    suspend fun ortalamaPuan(): Float? {
        return kitapDao.ortalamaPuan()
    }

    fun kitaplariDurumaVeKategoriyeGoreGetir(durum: OkumaDurumu, kategori: String): LiveData<List<Kitap>> {
        return kitapDao.kitaplariDurumaVeKategoriyeGoreGetir(durum, kategori)
    }

}
