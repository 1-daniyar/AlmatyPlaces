package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.model.Place
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterPlacesUseCaseTest {

    private val filterPlaces = FilterPlacesUseCase()

    private val places = listOf(
        place(1, "Zeta Park", "Parks"),
        place(2, "alpha cafe", "Cafe"),
        place(3, "Beta Park", "Parks")
    )

    @Test
    fun `no filters keeps the original order`() {
        val result = filterPlaces(places, query = "", category = null, sortByName = false)

        assertEquals(listOf(1, 2, 3), result.map { it.id })
    }

    @Test
    fun `category keeps only places of that category`() {
        val result = filterPlaces(places, query = "", category = "Parks", sortByName = false)

        assertEquals(listOf(1, 3), result.map { it.id })
    }

    @Test
    fun `search ignores case and surrounding spaces`() {
        val result = filterPlaces(places, query = "  ALPHA ", category = null, sortByName = false)

        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun `sort by name ignores case`() {
        val result = filterPlaces(places, query = "", category = null, sortByName = true)

        assertEquals(listOf(2, 3, 1), result.map { it.id })
    }

    @Test
    fun `search and category work together`() {
        val result = filterPlaces(places, query = "park", category = "Parks", sortByName = true)

        assertEquals(listOf(3, 1), result.map { it.id })
    }

    private fun place(id: Int, name: String, category: String) = Place(
        id = id,
        name = name,
        category = category,
        rating = 4.0,
        description = "",
        imageUrl = ""
    )
}
