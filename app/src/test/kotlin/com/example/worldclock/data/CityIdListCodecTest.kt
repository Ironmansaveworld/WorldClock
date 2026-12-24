package com.example.worldclock.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CityIdListCodecTest {

  @Test
  fun encodeKeepsOrderAndDropsDuplicatesAndBlankEntries() {
    assertEquals("sydney,tokyo,london", CityIdListCodec.encode(listOf("sydney", " tokyo ", "", "london", "sydney")))
  }

  @Test
  fun encodeOfEmptyListIsEmptyString() {
    assertEquals("", CityIdListCodec.encode(emptyList()))
  }

  @Test
  fun decodeOfEmptyStringIsEmptyList() {
    assertEquals(emptyList<String>(), CityIdListCodec.decode(""))
  }

  @Test
  fun decodeTrimsDropsEmptyEntriesAndDropsDuplicates() {
    assertEquals(listOf("beijing", "new_york"), CityIdListCodec.decode(" beijing ,,new_york,beijing,"))
  }

  @Test
  fun roundTripPreservesAnOrderedSelection() {
    val ids = listOf("sydney", "beijing", "zurich", "lima")
    assertEquals(ids, CityIdListCodec.decode(CityIdListCodec.encode(ids)))
  }
}
