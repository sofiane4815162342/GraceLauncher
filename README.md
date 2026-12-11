# Grace Launcher

Fork of [Galaxy-rio/GraceLauncher](https://github.com/Galaxy-rio/GraceLauncher). The `feature/multilingual-app-index` branch adds the features described below; everything else is the original launcher.

## Multilingual app index

The index of the app list files each app under the first letter of its name. For names written in Cyrillic or Greek that is the letter you see, not the first letter of a transliteration, so you look for an app where its name starts instead of transliterating it in your head.

| Name | Before | Now | Why |
| --- | --- | --- | --- |
| Яндекс | Y | **Я** | Keeps its Cyrillic letter |
| Φωτογραφίες | P | **Φ** | Keeps its Greek letter |
| Календарь | K | **K** | Cyrillic **К** looks like Latin **K**, so both share one section |
| Сбербанк | S | **C** | Cyrillic **С** looks like Latin **C** |
| Ρολόι | R | **P** | Greek **Ρ** looks like Latin **P** |
| 微信 | W | **W** | Names in other scripts stay in the romanized A–Z; Chinese names use pinyin |

The index runs A–Z first, then the Cyrillic letters in Russian alphabet order (other Cyrillic letters such as **І** and **Ї** follow), then the Greek letters in Greek order. A shared section is shown by its Latin letter only, so no letter is listed twice and, by default, each app has exactly one place in the list. Search accepts both spellings: `янд` and `yand` find the same app.

| Section **Я** | Shared section **K** |
| --- | --- |
| <a href="docs/images/multilingual-index-native.png"><img src="docs/images/multilingual-index-native.png" alt="App list scrolled to the Cyrillic letter Я: seven Yandex apps, a Я indicator bubble and a letter rail that ends with Б, Г, Д, З, Ч, Ш, Я" width="380"></a> | <a href="docs/images/multilingual-index-shared-k.png"><img src="docs/images/multilingual-index-shared-k.png" alt="App list scrolled to K: Календарь, Кинопоиск, Kiwi Browser and Контакты sit in one section" width="380"></a> |

*Sample app list on an emulator; the icons are placeholders.*

Two switches under *Settings → Appearance → A-Z list* control this:

- **Native-script sections** (on by default) — turn it off to file every name by its transliteration again.
- **Duplicate in Latin index** (off by default) — also list an app under the Latin letter of its transliterated name, so Яндекс appears under both **Я** and **Y**.

## Suspended apps

Android can suspend an installed app without uninstalling it; Hail does this in its Suspend mode through Shizuku. Grace now shows that state. A suspended app stays in the app list, in folders, in search and among the home screen favorites, but its icon turns black-and-white and is dimmed. A themed icon has no colour to lose, so it is only dimmed. The normal icon returns by itself as soon as the app is resumed.

Before, the launcher ignored this state, so a frozen app looked exactly like a running one.
