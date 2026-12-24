package com.example.worldclock.data

import android.content.Context
import androidx.core.content.edit

/**
 * Converts the selected city ids to and from the string kept in SharedPreferences.
 * The order is preserved and duplicates or blank entries are dropped.
 */
object CityIdListCodec {
  private const val SEPARATOR = ","

  fun encode(ids: List<String>): String = ids.map(String::trim).filter(String::isNotEmpty).distinct().joinToString(SEPARATOR)

  fun decode(raw: String): List<String> =
    if (raw.isEmpty()) emptyList() else raw.split(SEPARATOR).map(String::trim).filter(String::isNotEmpty).distinct()
}

/**
 * Persists the user's city list. An absent key means "first launch", so defaults are used.
 * An existing but empty value means the user removed every city and must stay empty.
 */
class SelectedCitiesStore(context: Context) {

  private val preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): List<String> {
    if (!preferences.contains(KEY_SELECTED_IDS)) return CityCatalog.defaultCityIds
    return CityIdListCodec.decode(preferences.getString(KEY_SELECTED_IDS, "").orEmpty())
  }

  fun save(ids: List<String>) {
    preferences.edit { putString(KEY_SELECTED_IDS, CityIdListCodec.encode(ids)) }
  }

  companion object {
    const val PREFS_NAME = "world_clock"
    const val KEY_SELECTED_IDS = "selected_city_ids"
  }
}
