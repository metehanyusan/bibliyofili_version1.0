package com.metehanyusan.bibliyofili.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "kitaplar")
data class Kitap(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val baslik: String,
    val yazar: String,
    val yayinevi: String?,
    val basimYili: Int?,
    val kategori: String?,
    val durum: OkumaDurumu,
    val kaldigimSayfa: Int?,
    val toplamSayfa: Int?,
    val puan: Float?,
    val notlar: String?,
    val kapakResmi: String?,
    val guncellenmeTarihi: Long
) : Serializable
