package com.metehanyusan.bibliyofili.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.metehanyusan.bibliyofili.data.Kitap
import com.metehanyusan.bibliyofili.data.OkumaDurumu
import com.metehanyusan.bibliyofili.databinding.FragmentKitapEkleBinding
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModel
import com.google.android.material.snackbar.Snackbar
import com.metehanyusan.bibliyofili.MyApp
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModelFactory

class KitapEkleFragment : Fragment() {

    private var _binding: FragmentKitapEkleBinding? = null
    private val binding get() = _binding!!

    private val kitapViewModel: KitapViewModel by viewModels {
        KitapViewModelFactory((requireActivity().application as MyApp).repository)
    }

    private var secilenKapakUri: String? = null
    private val args: KitapEkleFragmentArgs by navArgs()

    private val kategoriler = listOf("Roman", "Tarih", "Biyografi", "Bilim", "Kişisel Gelişim")

    // Galeriden resim seçmek için
    private val resimSecActivity =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                binding.imgKapak.setImageURI(uri)
                secilenKapakUri = uri.toString()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKitapEkleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mevcutKitap = args.kitap

        // Kategori spinner'ı doldur
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, kategoriler)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKategori.adapter = adapter

        // Okuma durumu spinner'ı doldur
        val durumAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            OkumaDurumu.values().map { it.name }  // ["OKUNACAK", "OKUYORUM", "OKUDUM"]
        )
        durumAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDurum.adapter = durumAdapter


        // Güncelleme moduysa alanları doldur
        mevcutKitap?.let { kitap ->
            binding.etBaslik.setText(kitap.baslik)
            binding.etYazar.setText(kitap.yazar)
            binding.etYayinevi.setText(kitap.yayinevi)
            binding.etBasimYili.setText(kitap.basimYili?.toString() ?: "")
            binding.etSayfa.setText(kitap.toplamSayfa?.toString() ?: "")
            kitap.kapakResmi?.let {
                binding.imgKapak.setImageURI(Uri.parse(it))
                secilenKapakUri = it
            }

            // Spinner'da kategori seçimi
            val kategoriIndex = kategoriler.indexOf(kitap.kategori)
            if (kategoriIndex >= 0) {
                binding.spinnerKategori.setSelection(kategoriIndex)
            }

            val durumIndex = OkumaDurumu.values().indexOf(kitap.durum)
            if (durumIndex >= 0) {
                binding.spinnerDurum.setSelection(durumIndex)
            }


            binding.btnKitapEkle.text = "GÜNCELLE"
            binding.btnSil.visibility = View.VISIBLE
        }

        // Kapak resmi seçme
        binding.imgKapak.setOnClickListener {
            resimSecActivity.launch("image/*")
        }

        // KAYDET / GÜNCELLE butonu
        binding.btnKitapEkle.setOnClickListener {
            val baslik = binding.etBaslik.text.toString()
            val yazar = binding.etYazar.text.toString()
            val yayinevi = binding.etYayinevi.text.toString().ifBlank { null }
            val basimYili = binding.etBasimYili.text.toString().toIntOrNull()
            val toplamSayfa = binding.etSayfa.text.toString().toIntOrNull()
            val kategori = binding.spinnerKategori.selectedItem.toString()
            val seciliDurumStr = binding.spinnerDurum.selectedItem.toString()
            val seciliDurum = OkumaDurumu.valueOf(seciliDurumStr)

            if (baslik.isNotEmpty() && yazar.isNotEmpty() && toplamSayfa != null) {
                val kitap = Kitap(
                    id = mevcutKitap?.id ?: 0,
                    baslik = baslik,
                    yazar = yazar,
                    yayinevi = yayinevi,
                    basimYili = basimYili,
                    kategori = kategori,
                    durum = seciliDurum,
                    kaldigimSayfa = mevcutKitap?.kaldigimSayfa ?: 0,
                    toplamSayfa = toplamSayfa,
                    puan = mevcutKitap?.puan,
                    notlar = mevcutKitap?.notlar,
                    kapakResmi = secilenKapakUri,
                    guncellenmeTarihi = System.currentTimeMillis()
                )

                if (mevcutKitap != null) {
                    kitapViewModel.kitapGuncelle(kitap)
                    Snackbar.make(view, "Kitap güncellendi", Snackbar.LENGTH_SHORT).show()
                } else {
                    kitapViewModel.kitapEkle(kitap)
                    Snackbar.make(view, "Kitap eklendi", Snackbar.LENGTH_SHORT).show()
                }

                findNavController().navigateUp()
            } else {
                Snackbar.make(view, "Zorunlu alanları doldurun", Snackbar.LENGTH_SHORT).show()
            }
        }


        // SİL butonu
        binding.btnSil.setOnClickListener {
            mevcutKitap?.let {
                kitapViewModel.kitapSil(it)
                Snackbar.make(view, "Kitap silindi", Snackbar.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
