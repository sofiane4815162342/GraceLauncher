# Grace Launcher

Fork of [Galaxy-rio/GraceLauncher](https://github.com/Galaxy-rio/GraceLauncher). The `feature/tweaks` branch adds the features described below; everything else is the original launcher.

## Multilingual app index

The index of the app list files each app under the first letter of its name. For names written in Cyrillic or Greek that is the letter you see, not the first letter of a transliteration, so you look for an app where its name starts instead of transliterating it in your head.

| Name | Before | Now | Why |
| --- | --- | --- | --- |
| Яндекс | Y | **Я** | Keeps its Cyrillic letter |
| Φωτογραφίες | P | **Φ** | Keeps its Greek letter |
| ВКонтакте | V | **В** | Keeps its Cyrillic letter, although **В** looks like Latin **B** |
| Календарь | K | **К** | Same for **К**: its own section, after **Й** in Russian order |
| Ρολόι | R | **Ρ** | Same for Greek **Ρ** |
| 微信 | W | **W** | Names in other scripts stay in the romanized A–Z; Chinese names use pinyin |

The index runs A–Z first, then the Cyrillic letters in Russian alphabet order (other Cyrillic letters such as **І** and **Ї** follow), then the Greek letters in Greek order. Cyrillic and Greek letters that match a Latin one — **А**, **В**, **Е**, **К**, **М**, **Н**, **О**, **Р**, **С**, **Т**, **Х** and their Greek counterparts — get a section of their own as well, so the rail shows Latin **B** in its usual place and Cyrillic **В** after A–Z. Turn *Separate look-alike letters* off to merge them into the matching Latin section, where the rail lists each letter only once. Search accepts both spellings: `янд` and `yand` find the same app.

| Section **Я** | Own section **В** | Merged section **K** |
| --- | --- | --- |
| <a href="docs/images/multilingual-index-native.png"><img src="docs/images/multilingual-index-native.png" alt="App list scrolled to the Cyrillic letter Я: seven Yandex apps, a Я indicator bubble and a letter rail that ends with А, Б, В, Г, Д, З, К, Н, Т, Ч, Ш, Я" width="300"></a> | <a href="docs/images/multilingual-index-split-v.png"><img src="docs/images/multilingual-index-split-v.png" alt="App list scrolled to the Cyrillic letter В: ВКонтакте alone under its own letter, with a В indicator bubble" width="300"></a> | <a href="docs/images/multilingual-index-shared-k.png"><img src="docs/images/multilingual-index-shared-k.png" alt="App list scrolled to K with look-alike letters merged: Календарь, Кинопоиск, Kiwi Browser and Контакты sit in one section" width="300"></a> |

*Sample app list on an emulator with renamed apps; the icons are placeholders. The first two screenshots show the default, the third has **Separate look-alike letters** turned off.*

Three switches under *Settings → App list → A-Z list* control this:

- **Native-script sections** (on by default) — turn it off to file every name by its transliteration again.
- **Separate look-alike letters** (on by default) — letters that match a Latin one get their own section; turn it off to file them under that Latin letter, so Календарь sits under **K**.
- **Duplicate in Latin index** (off by default) — also list an app under the Latin letter of its transliterated name, so Яндекс appears under both **Я** and **Y**.

## Suspended apps

Android can suspend an installed app without uninstalling it; Hail does this in its Suspend mode through Shizuku. Grace now shows that state. A suspended app stays in the app list, in folders, in search and among the home screen favorites, but its icon turns black-and-white and is dimmed. A themed icon has no colour to lose, so it is only dimmed. The normal icon returns by itself as soon as the app is resumed.

Before, the launcher ignored this state, so a frozen app looked exactly like a running one.
