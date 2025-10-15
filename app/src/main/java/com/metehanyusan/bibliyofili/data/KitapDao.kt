package com.metehanyusan.bibliyofili.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface KitapDao {

    @Insert
    suspend fun kitapEkle(kitap: Kitap)

    @Update
    suspend fun kitapGuncelle(kitap: Kitap)

    @Delete
    suspend fun kitapSil(kitap: Kitap)

    @Query("SELECT * FROM kitaplar ORDER BY guncellenmeTarihi DESC")
    fun tumKitaplar(): LiveData<List<Kitap>>

    @Query("SELECT * FROM kitaplar WHERE durum = :durum ORDER BY guncellenmeTarihi DESC")
    fun kitaplariDurumaGoreGetir(durum: OkumaDurumu): LiveData<List<Kitap>>

    @Query("SELECT * FROM kitaplar WHERE durum = 'OKUYORUM' ORDER BY guncellenmeTarihi DESC LIMIT 1")
    suspend fun aktifOkunanKitap(): Kitap?

    @Query("SELECT COUNT(*) FROM kitaplar")
    suspend fun kitapSayisi(): Int

    @Query("SELECT COUNT(*) FROM kitaplar WHERE durum = 'OKUDUM'")
    suspend fun okunanKitapSayisi(): Int

    @Query("SELECT AVG(puan) FROM kitaplar WHERE durum = 'OKUDUM'")
    suspend fun ortalamaPuan(): Float?

    @Query("SELECT * FROM kitaplar WHERE kategori = :kategori")
    fun kitaplariKategoriyeGoreGetir(kategori: String): LiveData<List<Kitap>>

    @Query("SELECT * FROM kitaplar WHERE durum = :durum AND kategori = :kategori")
    fun kitaplariDurumaVeKategoriyeGoreGetir(durum: OkumaDurumu, kategori: String): LiveData<List<Kitap>>
}
