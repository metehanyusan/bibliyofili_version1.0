package com.metehanyusan.bibliyofili.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.metehanyusan.bibliyofili.MyApp
import com.metehanyusan.bibliyofili.R
import com.metehanyusan.bibliyofili.adapter.KitapAdapter
import com.metehanyusan.bibliyofili.data.OkumaDurumu
import com.metehanyusan.bibliyofili.databinding.FragmentKitapListBinding
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModel
import com.metehanyusan.bibliyofili.viewmodel.KitapViewModelFactory

class KitapListFragment : Fragment() {

    private var _binding: FragmentKitapListBinding? = null
    private val binding get() = _binding!!

    private var tumKitaplarModu = false

    private val kitapViewModel: KitapViewModel by viewModels {
        KitapViewModelFactory((requireActivity().application as MyApp).repository)
    }

    private lateinit var kitapAdapter: KitapAdapter

    private var seciliDurum: OkumaDurumu = OkumaDurumu.OKUYORUM
    private val kategoriler = listOf("Tümü", "Roman", "Tarih", "Biyografi", "Bilim", "Kişisel Gelişim")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKitapListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        kitapAdapter = KitapAdapter(emptyList()) { secilenKitap ->
            val action = KitapListFragmentDirections
                .actionKitapListFragmentToKitapDetayFragment(secilenKitap)
            findNavController().navigate(action)
        }

        binding.rvKitaplar.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = kitapAdapter
        }

        // Spinner
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, kategoriler)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKategori.adapter = spinnerAdapter

        binding.spinnerKategori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filtrele()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Okuma durumu filtreleri
        binding.tvOkuyorum.setOnClickListener {
            tumKitaplarModu = false
            seciliDurum = OkumaDurumu.OKUYORUM
            seciliDurumRenkleriAyarla(binding.tvOkuyorum)
            filtrele()
        }

        binding.tvOkunacak.setOnClickListener {
            tumKitaplarModu = false
            seciliDurum = OkumaDurumu.OKUNACAK
            seciliDurumRenkleriAyarla(binding.tvOkunacak)
            filtrele()
        }

        binding.tvOkundu.setOnClickListener {
            tumKitaplarModu = false
            seciliDurum = OkumaDurumu.OKUDUM
            seciliDurumRenkleriAyarla(binding.tvOkundu)
            filtrele()
        }

        binding.tvTumKitaplar.setOnClickListener {
            kitapViewModel.tumKitaplar.observe(viewLifecycleOwner) {
                kitapAdapter.guncelleListe(it)
            }
            seciliDurum = OkumaDurumu.OKUYORUM // varsayılan duruma dönmek istersen
            spinnerKategoriSeciminiTemizle()
            durumFiltreRenkleriniSifirla()
            binding.tvTumKitaplar.setTextColor(Color.parseColor("#1976D2"))
        }



        // Swipe to refresh
        binding.swipeRefreshLayout.setOnRefreshListener {
            filtrele()
            binding.swipeRefreshLayout.isRefreshing = false
        }

        // FAB
        binding.fabKitapEkle.setOnClickListener {
            findNavController().navigate(R.id.kitapEkleFragment)
        }

        // İlk yükleme
        seciliDurumRenkleriAyarla(binding.tvOkuyorum)
        filtrele()
    }

    private fun filtrele() {

        if (tumKitaplarModu) {
            return
        }

        val seciliKategori = binding.spinnerKategori.selectedItem.toString()

        if (seciliKategori == "Tümü") {
            kitapViewModel.kitaplariDurumaGoreGetir(seciliDurum).observe(viewLifecycleOwner) {
                kitapAdapter.guncelleListe(it)
            }
        } else {
            kitapViewModel.kitaplariDurumaVeKategoriyeGoreGetir(seciliDurum, seciliKategori)
                .observe(viewLifecycleOwner) {
                    kitapAdapter.guncelleListe(it)
                }
        }
    }

    private fun seciliDurumRenkleriAyarla(secili: TextView) {
        binding.tvOkuyorum.setTextColor(if (secili == binding.tvOkuyorum) Color.BLACK else Color.GRAY)
        binding.tvOkunacak.setTextColor(if (secili == binding.tvOkunacak) Color.BLACK else Color.GRAY)
        binding.tvOkundu.setTextColor(if (secili == binding.tvOkundu) Color.BLACK else Color.GRAY)
    }

    private fun spinnerKategoriSeciminiTemizle() {
        binding.spinnerKategori.setSelection(0) // Tümü seç
    }

    private fun durumFiltreRenkleriniSifirla() {
        binding.tvOkuyorum.setTextColor(Color.GRAY)
        binding.tvOkunacak.setTextColor(Color.GRAY)
        binding.tvOkundu.setTextColor(Color.GRAY)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
