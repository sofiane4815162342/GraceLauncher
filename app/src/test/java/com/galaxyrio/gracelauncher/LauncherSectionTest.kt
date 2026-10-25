package com.galaxyrio.gracelauncher

import com.galaxyrio.gracelauncher.data.sectionForLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherSectionTest {
    @Test
    fun latinLabelsAreGroupedCaseInsensitively() {
        assertEquals("C", sectionForLabel("chrome"))
        assertEquals("N", sectionForLabel("  Notes"))
    }

    @Test
    fun accentedLabelsUseTheirLatinSection() {
        assertEquals("E", sectionForLabel("Éditeur"))
    }

    @Test
    fun numericAndEmptyLabelsUseFallbackSection() {
        assertEquals("#", sectionForLabel("1Password"))
        assertEquals("#", sectionForLabel(""))
    }

    @Test
    fun fullWidthLatinLabelsUseTheirLatinSection() {
        assertEquals("C", sectionForLabel("Ｃａｍｅｒａ"))
    }

    @Test
    fun cyrillicLabelsKeepTheirNativeSection() {
        assertEquals("Я", sectionForLabel("Яндекс"))
        assertEquals("Ш", sectionForLabel("Шазам"))
        assertEquals("Б", sectionForLabel("банк"))
        assertEquals("Ё", sectionForLabel("ёлка"))
    }

    @Test
    fun cyrillicHomoglyphsJoinTheLatinSection() {
        assertEquals("A", sectionForLabel("Аптека"))
        assertEquals("B", sectionForLabel("ВКонтакте"))
        assertEquals("C", sectionForLabel("Сбербанк"))
        assertEquals("E", sectionForLabel("Еда"))
        assertEquals("H", sectionForLabel("Настройки"))
        assertEquals("K", sectionForLabel("Календарь"))
        assertEquals("M", sectionForLabel("Музыка"))
        assertEquals("O", sectionForLabel("Огород"))
        assertEquals("P", sectionForLabel("Радио"))
        assertEquals("T", sectionForLabel("Такси"))
        assertEquals("X", sectionForLabel("Хабр"))
    }
}
