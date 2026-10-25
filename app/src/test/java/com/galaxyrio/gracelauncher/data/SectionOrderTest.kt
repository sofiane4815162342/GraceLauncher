package com.galaxyrio.gracelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SectionOrderTest {
    @Test
    fun latinComesFirstThenRussianCyrillicThenOtherScriptsThenHash() {
        val sections = listOf("#", "Я", "І", "Ж", "Ё", "Е", "K", "A", "Б")
        assertEquals(listOf("A", "K", "Б", "Е", "Ё", "Ж", "Я", "І", "#"), sections.sortedWith(SectionOrder))
    }

    @Test
    fun russianYoSortsBetweenYeAndZhe() {
        assertEquals(listOf("Е", "Ё", "Ж"), listOf("Ж", "Ё", "Е").sortedWith(SectionOrder))
    }
}
