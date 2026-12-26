package com.galaxyrio.gracelauncher

import android.content.ComponentName
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.galaxyrio.gracelauncher.data.FolderPlacement
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.data.LauncherAppOrder
import com.galaxyrio.gracelauncher.data.LauncherFolder
import com.galaxyrio.gracelauncher.data.appOrder
import com.galaxyrio.gracelauncher.data.sectionForLabel
import com.galaxyrio.gracelauncher.ui.drawer.AppListModel
import com.galaxyrio.gracelauncher.ui.drawer.DrawerItem
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Uses the device's real ICU data, rather than Android's local-unit-test stubs. */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class LauncherSortingTest {
    @Test
    fun supportedScriptsShareLatinSections() {
        mapOf(
            "相机" to "X", "微信" to "W", "支付寶" to "Z",
            "カメラ" to "K", "카메라" to "K", "Камера" to "K", "Κάμερα" to "K",
            "Éditeur" to "E", "İstanbul" to "I", "Ｃａｍｅｒａ" to "C",
            "1Password" to "#",
        ).forEach { (label, section) -> assertEquals(label, section, sectionForLabel(label)) }
    }

    @Test
    fun pinyinAndEnglishInterleaveInBothTheModelAndAppOrder() {
        val apps = listOf("支付宝", "WhatsApp", "相机", "Bing", "微信", "百度", "Alipay").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        val expected = listOf("Alipay", "百度", "Bing", "微信", "WhatsApp", "相机", "支付宝")
        assertEquals(expected, apps.sortedWith(LauncherAppOrder).map { it.label })
        assertEquals(expected, AppListModel(apps).items.filterIsInstance<DrawerItem.App>().map { it.app.label })
        assertEquals("A", apps.first().copy(label = "Alipay").section)
    }

    @Test
    fun disablingMultilingualSectionsRestoresTheRomanizedAlphabet() {
        val apps = listOf("Галерея", "Яндекс", "Chrome").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        val items = AppListModel(apps, multilingualSections = false).items
        assertEquals(listOf("C", "G", "Y"), items.filterIsInstance<DrawerItem.Header>().map { it.section })
        // One row per app, each under its transliterated letter.
        assertEquals(listOf("Chrome", "Галерея", "Яндекс"),
            items.filterIsInstance<DrawerItem.App>().map { it.app.label })
    }

    @Test
    fun greekAppsKeepTheirNativeSectionsInTheModel() {
        val apps = listOf("Χάρτες", "Chrome", "Δοκιμή", "Λειτουργικό").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        val items = AppListModel(apps).items
        // Latin first, then Greek in alphabet order; Χ shares the Latin X glyph.
        assertEquals(listOf("C", "X", "Δ", "Λ"), items.filterIsInstance<DrawerItem.Header>().map { it.section })
        assertEquals(listOf("Chrome", "Χάρτες", "Δοκιμή", "Λειτουργικό"),
            items.filterIsInstance<DrawerItem.App>().map { it.app.label })
    }

    @Test
    fun duplicatedAppsAppearUnderBothTheirNativeAndRomanizedLetters() {
        val apps = listOf("Галерея", "Chrome").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        val items = AppListModel(apps, duplicateRomanized = true).items
        assertEquals(listOf("C", "G", "Г"), items.filterIsInstance<DrawerItem.Header>().map { it.section })
        val rows = items.filterIsInstance<DrawerItem.App>()
        // The Latin app is never duplicated; the Cyrillic one appears twice.
        assertEquals(listOf("Chrome", "Галерея", "Галерея"), rows.map { it.app.label })
        assertEquals(listOf("C", "G", "Г"), rows.map { it.section })
        // LazyColumn keys stay unique across the two copies.
        assertEquals(rows.map { it.key }.toSet().size, rows.size)
    }

    @Test
    fun duplicatedInlineFoldersKeepDistinctKeys() {
        val folder = LauncherFolder("gallery", "Галерея", emptyList(), FolderPlacement.AppList, appListAtBottom = false)
        val items = AppListModel(emptyList(), listOf(folder), duplicateRomanized = true).items
        assertEquals(listOf("G", "Г"), items.filterIsInstance<DrawerItem.Folder>().map { it.section })
        // The same folder in two sections must not share a LazyColumn key.
        assertEquals(items.size, items.map { it.key }.distinct().size)
    }

    @Test
    fun lookAlikeLettersGetTheirOwnSectionsWhenSplit() {
        val apps = listOf("ВКонтакте", "Chrome", "Bank", "Календарь", "Яндекс").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        // By default В and К share the Latin sections.
        assertEquals(listOf("B", "C", "K", "Я"), AppListModel(apps).items.filterIsInstance<DrawerItem.Header>().map { it.section })
        val items = AppListModel(apps, splitLookAlike = true).items
        // Latin first, then Cyrillic in Russian order: В before К before Я.
        assertEquals(listOf("B", "C", "В", "К", "Я"), items.filterIsInstance<DrawerItem.Header>().map { it.section })
        assertEquals(listOf("Bank", "Chrome", "ВКонтакте", "Календарь", "Яндекс"),
            items.filterIsInstance<DrawerItem.App>().map { it.app.label })
        // Duplicated apps keep unique keys, and the native copy keeps the app's own key.
        val rows = AppListModel(apps, duplicateRomanized = true, splitLookAlike = true).items.filterIsInstance<DrawerItem.App>()
        assertEquals(rows.map { it.key }.toSet().size, rows.size)
        assertEquals(apps.first().key, rows.first { it.section == "В" }.key)
    }

    @Test
    fun selectionListsFollowTheSameLookAlikePolicy() {
        val apps = listOf("ВКонтакте", "Chrome").mapIndexed { i, label ->
            LauncherApp(ComponentName("example.sorting", "App$i"), label, null)
        }
        assertEquals(listOf("ВКонтакте", "Chrome"), apps.sortedWith(appOrder { sectionForLabel(it.label) }).map { it.label })
        // Split, В follows A–Z, so Chrome comes first.
        assertEquals(listOf("Chrome", "ВКонтакте"),
            apps.sortedWith(appOrder { sectionForLabel(it.label, splitLookAlike = true) }).map { it.label })
    }
}
