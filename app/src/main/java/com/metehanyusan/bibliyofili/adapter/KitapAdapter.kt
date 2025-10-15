package com.metehanyusan.bibliyofili.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.metehanyusan.bibliyofili.data.Kitap
import com.metehanyusan.bibliyofili.databinding.ItemKitapBinding

class KitapAdapter(
    private var kitapList: List<Kitap>,
    private val onKitapTiklandi: (Kitap) -> Unit
) : RecyclerView.Adapter<KitapAdapter.KitapViewHolder>() {

    inner class KitapViewHolder(val binding: ItemKitapBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KitapViewHolder {
        val binding = ItemKitapBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KitapViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KitapViewHolder, position: Int) {
        val kitap = kitapList[position]
        val binding = holder.binding

        binding.tvBaslik.text = kitap.baslik
        binding.tvYazar.text = kitap.yazar

        // Okuma yüzdesi ve progress bar
        if (kitap.kaldigimSayfa != null && kitap.toplamSayfa != null && kitap.toplamSayfa > 0) {
            val oran = (kitap.kaldigimSayfa.toFloat() / kitap.toplamSayfa) * 100
            binding.tvIlerleme.text = "%${oran.toInt()} okundu"
            binding.progressBar.progress = oran.toInt()
        } else {
            binding.tvIlerleme.text = ""
            binding.progressBar.progress = 0
        }

        // Kapak resmi göster
        if (!kitap.kapakResmi.isNullOrEmpty()) {
            Glide.with(binding.imgKapak.context)
                .load(Uri.parse(kitap.kapakResmi))
                .into(binding.imgKapak)
        } else {
            binding.imgKapak.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Detay butonuna tıklama
        binding.btnDetay.setOnClickListener {
            onKitapTiklandi(kitap)
        }
    }

    override fun getItemCount(): Int = kitapList.size

    fun guncelleListe(yeniListe: List<Kitap>) {
        kitapList = yeniListe
        notifyDataSetChanged()
    }
}
