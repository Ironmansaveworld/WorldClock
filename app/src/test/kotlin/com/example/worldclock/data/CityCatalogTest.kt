package com.example.worldclock.data

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CityCatalogTest {

  @Test
  fun catalogIsLargeEnoughAndIdsAndNamesAreUnique() {
    assertTrue("Expected at least 90 cities", CityCatalog.cities.size >= 90)
    assertEquals(CityCatalog.cities.size, CityCatalog.cities.map { it.id }.toSet().size)
    assertEquals(CityCatalog.cities.size, CityCatalog.cities.map { it.name }.toSet().size)
  }

  @Test
  fun defaultCitiesExistAndAreUnique() {
    assertEquals(5, CityCatalog.defaultCityIds.size)
    assertEquals(5, CityCatalog.defaultCityIds.toSet().size)
    CityCatalog.defaultCityIds.forEach { id ->
      assertNotNull("Default city $id must exist", CityCatalog.find(id))
    }
  }

  @Test
  fun everyZoneIdIsValidAndHasRules() {
    val instant = Instant.parse("2026-12-24T02:40:33Z")
    CityCatalog.cities.forEach { city ->
      val zone = ZoneId.of(city.zoneId)
      assertNotNull("No offset rules for ${city.zoneId}", zone.rules.getOffset(instant))
      assertEquals(zone, city.zone)
    }
  }

  @Test
  fun catalogCoversAllMajorWorldRegions() {
    val prefixes = CityCatalog.cities.map { it.zoneId.substringBefore('/') }.toSet()
    assertTrue(prefixes.containsAll(setOf("Asia", "Europe", "America", "Africa", "Australia", "Pacific", "Atlantic")))
  }

  @Test
  fun searchMatchesChineseName() {
    assertEquals(listOf("mumbai"), CityCatalog.search("孟买").map { it.id })
    assertEquals(listOf("tokyo"), CityCatalog.search("东京").map { it.id })
  }

  @Test
  fun searchMatchesEnglishNameIgnoringCase() {
    assertEquals(listOf("mumbai"), CityCatalog.search("MUMBAI").map { it.id })
    // Rio shares the America/Sao_Paulo zone, so both Brazilian cities are valid matches.
    assertEquals(listOf("sao_paulo", "rio_de_janeiro"), CityCatalog.search("sao paulo").map { it.id })
    assertEquals(listOf("osaka"), CityCatalog.search("osaka japan").map { it.id })
  }

  @Test
  fun searchMatchesChineseAndEnglishCountryNames() {
    assertEquals(listOf("new_delhi", "mumbai"), CityCatalog.search("印度").map { it.id })
    assertEquals(listOf("new_delhi", "mumbai"), CityCatalog.search("india").map { it.id })
    assertEquals(listOf("tokyo", "osaka"), CityCatalog.search("日本").map { it.id })
  }

  @Test
  fun searchMatchesCommonAliasesWithoutSubstringNoise() {
    assertEquals(listOf("london"), CityCatalog.search("UK").map { it.id })
    assertEquals(listOf("beijing"), CityCatalog.search("Peking").map { it.id })
    val usa = CityCatalog.search("USA").map { it.id }
    assertTrue(usa.containsAll(listOf("new_york", "los_angeles", "honolulu")))
    assertEquals(10, usa.size)
    assertTrue(CityCatalog.search("US").map { it.id }.containsAll(usa))
  }

  @Test
  fun searchMatchesTimeZoneId() {
    assertEquals(listOf("tokyo", "osaka"), CityCatalog.search("Asia/Tokyo").map { it.id })
    assertEquals(listOf("new_york", "washington", "boston"), CityCatalog.search("America/New_York").map { it.id })
  }

  @Test
  fun searchCombinesMultipleTerms() {
    assertEquals(listOf("new_york", "washington", "boston"), CityCatalog.search("york usa").map { it.id })
  }

  @Test
  fun emptyQueryReturnsFullCatalogueAndUnknownQueryReturnsNothing() {
    assertEquals(CityCatalog.cities, CityCatalog.search(""))
    assertEquals(CityCatalog.cities, CityCatalog.search("   "))
    assertTrue(CityCatalog.search("no-such-city-xyz").isEmpty())
  }
}
