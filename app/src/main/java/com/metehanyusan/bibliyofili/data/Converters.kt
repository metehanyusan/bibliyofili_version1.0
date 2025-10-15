package com.metehanyusan.bibliyofili.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromOkumaDurumu(durum: OkumaDurumu): String {
        return durum.name
    }

    @TypeConverter
    fun toOkumaDurumu(name: String): OkumaDurumu {
        return OkumaDurumu.valueOf(name)
    }
}