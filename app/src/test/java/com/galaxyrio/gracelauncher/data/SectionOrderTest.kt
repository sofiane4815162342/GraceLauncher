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

    @Test
    fun greekSectionsFollowCyrillicInGreekAlphabetOrder() {
        val sections = listOf("#", "Ω", "Γ", "Ξ", "Z", "A", "Я", "Σ", "І")
        assertEquals(listOf("A", "Z", "Я", "І", "Γ", "Ξ", "Σ", "Ω", "#"), sections.sortedWith(SectionOrder))
    }
}
