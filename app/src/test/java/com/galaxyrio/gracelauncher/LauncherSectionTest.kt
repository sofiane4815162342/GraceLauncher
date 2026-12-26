package com.galaxyrio.gracelauncher

import com.galaxyrio.gracelauncher.data.romanizedSection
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
    fun theRomanizedSectionIgnoresNativeCyrillicLetters() {
        assertEquals("G", romanizedSection("Галерея"))
        assertEquals("Y", romanizedSection("Яндекс"))
        assertEquals("K", romanizedSection("Календарь"))
        assertEquals("C", romanizedSection("Chrome"))
        assertEquals("#", romanizedSection("1Password"))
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

    @Test
    fun lookAlikeLettersKeepTheirOwnSectionWhenSplit() {
        // The same letters as above, each in a section of its own.
        assertEquals("А", sectionForLabel("Аптека", splitLookAlike = true))
        assertEquals("В", sectionForLabel("ВКонтакте", splitLookAlike = true))
        assertEquals("Н", sectionForLabel("Настройки", splitLookAlike = true))
        assertEquals("Р", sectionForLabel("Радио", splitLookAlike = true))
        assertEquals("Ρ", sectionForLabel("Ρολόι", splitLookAlike = true))
        // Letters without a Latin twin are unaffected.
        assertEquals("Я", sectionForLabel("Яндекс", splitLookAlike = true))
        assertEquals("C", sectionForLabel("chrome", splitLookAlike = true))
    }

    @Test
    fun greekLabelsKeepTheirNativeSection() {
        assertEquals("Λ", sectionForLabel("Λειτουργικό"))
        assertEquals("Δ", sectionForLabel("δοκιμή"))
        // Accented capitals drop their tonos in section labels.
        assertEquals("Ω", sectionForLabel("ώρα"))
    }

    @Test
    fun greekHomoglyphsJoinTheLatinSection() {
        assertEquals("A", sectionForLabel("Άλφα"))
        assertEquals("B", sectionForLabel("Βιβλία"))
        assertEquals("E", sectionForLabel("Ελλάδα"))
        assertEquals("H", sectionForLabel("Ημερολόγιο"))
        assertEquals("I", sectionForLabel("Ιστορία"))
        assertEquals("K", sectionForLabel("Καιρός"))
        assertEquals("M", sectionForLabel("Μουσική"))
        assertEquals("N", sectionForLabel("Νέα"))
        assertEquals("O", sectionForLabel("Οικία"))
        assertEquals("P", sectionForLabel("Ρολόι"))
        assertEquals("T", sectionForLabel("Τηλέφωνο"))
        assertEquals("X", sectionForLabel("Χάρτες"))
        assertEquals("Y", sectionForLabel("Υγεία"))
        assertEquals("Z", sectionForLabel("Ζώνη"))
    }
}
