package com.metehanyusan.bibliyofili.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.metehanyusan.bibliyofili.MyApp
import com.metehanyusan.bibliyofili.data.Kitap
import com.metehanyusan.bibliyofili.data.OkumaDurumu
import com.metehanyusan.bibliyofili.databinding.FragmentKitapDetayBinding
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModel
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModelFactory

class KitapDetayFragment : Fragment() {

    private var _binding: FragmentKitapDetayBinding? = null
    private val binding get() = _binding!!

    private val args: KitapDetayFragmentArgs by navArgs()
    private lateinit var kitap: Kitap

    private val kitapViewModel: KitapViewModel by viewModels {
        KitapViewModelFactory((requireActivity().application as MyApp).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKitapDetayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        kitap = args.kitap

        with(binding) {
            tvDetayBaslik.text = kitap.baslik
            tvDetayYazar.text = kitap.yazar
            tvDetayKategori.text = "Tür: ${kitap.kategori ?: "Belirtilmemiş"}"
            tvDetayYayinevi.text = kitap.yayinevi.orEmpty()
            tvDetaySayfa.text = "${kitap.kaldigimSayfa} / ${kitap.toplamSayfa} sayfa (%${progressYuzde(kitap)})"
            etNotlar.setText(kitap.notlar.orEmpty())
            etKaldigimSayfa.setText(kitap.kaldigimSayfa?.toString() ?: "")

            kitap.kapakResmi?.let { uri ->
                Glide.with(requireContext()).load(uri).into(imgDetayKapak)
            }

            // Spinner setup
            val durumlar = OkumaDurumu.values().map { it.name }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, durumlar)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerDetayDurum.adapter = adapter

            val seciliIndex = durumlar.indexOf(kitap.durum.name)
            if (seciliIndex >= 0) spinnerDetayDurum.setSelection(seciliIndex)

            spinnerDetayDurum.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    val yeniDurum = OkumaDurumu.valueOf(durumlar[position])
                    if (yeniDurum != kitap.durum) {
                        val guncellenmisKitap = kitap.copy(
                            durum = yeniDurum,
                            guncellenmeTarihi = System.currentTimeMillis()
                        )
                        kitapViewModel.kitapGuncelle(guncellenmisKitap)
                        kitap = guncellenmisKitap
                        Toast.makeText(requireContext(), "Durum güncellendi", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            btnSayfaKaydet.setOnClickListener {
                val yeniSayfa = etKaldigimSayfa.text.toString().toIntOrNull()

                if (yeniSayfa != null && yeniSayfa >= 0 && (kitap.toplamSayfa == null || yeniSayfa <= kitap.toplamSayfa!!)) {
                    val guncellenmis = kitap.copy(
                        kaldigimSayfa = yeniSayfa,
                        guncellenmeTarihi = System.currentTimeMillis()
                    )
                    kitapViewModel.kitapGuncelle(guncellenmis)
                    kitap = guncellenmis
                    Toast.makeText(requireContext(), "Sayfa güncellendi", Toast.LENGTH_SHORT).show()
                    tvDetaySayfa.text = "${kitap.kaldigimSayfa} / ${kitap.toplamSayfa} sayfa (%${progressYuzde(kitap)})"
                } else {
                    Toast.makeText(requireContext(), "Geçerli bir sayfa sayısı gir", Toast.LENGTH_SHORT).show()
                }
            }

            btnNotuKaydet.setOnClickListener {
                val yeniNot = etNotlar.text.toString()
                val guncellenmisKitap = kitap.copy(
                    notlar = yeniNot,
                    guncellenmeTarihi = System.currentTimeMillis()
                )
                kitapViewModel.kitapGuncelle(guncellenmisKitap)
                Toast.makeText(requireContext(), "Not kaydedildi", Toast.LENGTH_SHORT).show()
            }

            btnKitapSil.setOnClickListener {
                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Kitabı Sil")
                    .setMessage("Bu kitabı silmek istediğinize emin misiniz?")
                    .setPositiveButton("Evet") { _, _ ->
                        kitapViewModel.kitapSil(kitap)
                        Toast.makeText(requireContext(), "Kitap silindi", Toast.LENGTH_SHORT).show()
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                    .setNegativeButton("Vazgeç", null)
                    .show()
            }



        }
    }

    private fun progressYuzde(kitap: Kitap): Int {
        return if ((kitap.toplamSayfa ?: 0) > 0)
            (((kitap.kaldigimSayfa ?: 0).toFloat() / (kitap.toplamSayfa ?: 1)) * 100).toInt()
        else 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
