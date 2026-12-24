package com.example.worldclock.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.worldclock.data.City
import com.example.worldclock.data.CityCatalog
import com.example.worldclock.data.SelectedCitiesStore
import java.time.ZonedDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive

class WorldClockViewModel(application: Application) : AndroidViewModel(application) {

  private val store = SelectedCitiesStore(application)

  private val selectedIds = MutableStateFlow(sanitize(store.load()))

  val selectedCities: StateFlow<List<City>> =
    selectedIds
      .map { ids -> ids.mapNotNull(CityCatalog::find) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = selectedIds.value.mapNotNull(CityCatalog::find),
      )

  /**
   * Emits the current time once at creation and then near each second boundary.
   * Collection is lifecycle-aware in the UI, so the ticker stops while the app is not visible.
   */
  val now: StateFlow<ZonedDateTime> =
    clockTicker()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(0),
        initialValue = ZonedDateTime.now(),
      )

  fun addCity(cityId: String) {
    if (CityCatalog.find(cityId) == null) return
    val current = selectedIds.value
    if (cityId in current) return
    updateSelection(current + cityId)
  }

  fun removeCity(cityId: String) {
    val current = selectedIds.value
    if (cityId !in current) return
    updateSelection(current - cityId)
  }

  private fun updateSelection(ids: List<String>) {
    val sanitized = sanitize(ids)
    selectedIds.value = sanitized
    store.save(sanitized)
  }

  private fun sanitize(ids: List<String>): List<String> =
    ids.distinct().filter { CityCatalog.find(it) != null }

  private fun clockTicker(): Flow<ZonedDateTime> = flow {
    while (currentCoroutineContext().isActive) {
      emit(ZonedDateTime.now())
      val waitForNextSecond = 1000L - (System.currentTimeMillis() % 1000L)
      delay(waitForNextSecond)
    }
  }.flowOn(Dispatchers.Default)
}
