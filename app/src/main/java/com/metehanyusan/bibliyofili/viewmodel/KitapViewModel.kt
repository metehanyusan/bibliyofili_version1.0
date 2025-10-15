package com.metehanyusan.bibliyofili.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metehanyusan.bibliyofili.data.Kitap
import com.metehanyusan.bibliyofili.data.OkumaDurumu
import com.metehanyusan.bibliyofili.repository.KitapRepository
import kotlinx.coroutines.launch

class KitapViewModel(private val repository: KitapRepository): ViewModel() {

    val tumKitaplar: LiveData<List<Kitap>> = repository.tumKitaplar

    fun kitaplariDurumaGoreGetir(durumu: OkumaDurumu): LiveData<List<Kitap>> {
        return  repository.kitaplariDurumaGoreGetir(durumu)
    }

    fun kitapEkle(kitap: Kitap) = viewModelScope.launch {
        repository.kitapEkle(kitap)
    }

    fun kitapGuncelle(kitap: Kitap) = viewModelScope.launch {
        repository.kitapGuncelle(kitap)
    }

    fun kitapSil(kitap: Kitap) = viewModelScope.launch {
        repository.kitapSil(kitap)
    }

    fun aktifOkunanKitap(onResult: (Kitap?) -> Unit) = viewModelScope.launch {
        onResult(repository.aktifOkunanKitap())
    }

    fun kitapSayisi(onResult: (Int) -> Unit) = viewModelScope.launch {
        onResult(repository.kitapSayisi())
    }

    fun okunanKitapSayisi(onResult: (Int) -> Unit) = viewModelScope.launch {
        onResult(repository.okunanKitapSayisi())
    }

    fun ortalamaPuan(onResult: (Float?) -> Unit) = viewModelScope.launch {
        onResult(repository.ortalamaPuan())
    }

    fun kitaplariKategoriyeGoreGetir(kategori: String): LiveData<List<Kitap>> {
        return repository.kitaplariKategoriyeGoreGetir(kategori)
    }

    fun kitaplariDurumaVeKategoriyeGoreGetir(durum: OkumaDurumu, kategori: String): LiveData<List<Kitap>> {
        return repository.kitaplariDurumaVeKategoriyeGoreGetir(durum, kategori)
    }




}