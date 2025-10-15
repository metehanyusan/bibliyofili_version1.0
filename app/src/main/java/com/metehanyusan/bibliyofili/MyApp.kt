package com.metehanyusan.bibliyofili

import android.app.Application
import com.metehanyusan.bibliyofili.data.AppDatabase
import com.metehanyusan.bibliyofili.repository.KitapRepository

class MyApp : Application() {
    val repository: KitapRepository by lazy {
        val db = AppDatabase.getDatabase(this)
        KitapRepository(db.kitapDao())
    }

}
