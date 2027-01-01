# Griffin Local

**Minecraft Java 1.21.4–1.21.11 · Fabric Loader 0.16.10+ · Java 21**

[Download JAR / Скачать JAR](https://github.com/qnas-N1/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) · [English](#english) · [Русский](#русский) · [Releases / Релизы](https://github.com/qnas-N1/GriffinLocal/releases)

Play as Peter Griffin on your own screen. Everyone else still sees your usual skin.

Играй за Питера Гриффина на своём экране. Остальные игроки по-прежнему видят твой обычный скин.

<p align="center">
  <img src="docs/images/wardrobe.png" width="100%" alt="F12 wardrobe, mountain hoodie / Гардероб по F12, худи с горами">
</p>
<p align="center">
  <img src="docs/images/climbing.png" width="49%" alt="Climbing a ladder / Подъём по лестнице">
  <img src="docs/images/swimming.png" width="49%" alt="Swimming underwater / Плавание под водой">
</p>
<p align="center">
  <img src="docs/images/classic.png" width="49%" alt="Classic shirt / Классическая рубашка">
  <img src="docs/images/tuxedo.png" width="49%" alt="Tuxedo and bow tie / Смокинг с бабочкой">
</p>

## English

Griffin Local is a client-side Fabric mod that replaces your character with a custom 3D Peter Griffin model in third person and in your inventory. Peter blinks, swings his arms when running and changes pose when jumping. He alternates handholds as he climbs and uses a front crawl with a flutter kick when swimming.

### Install and play

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version and close the game.
2. Put [the mod JAR](https://github.com/qnas-N1/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) in your game profile’s `mods` folder. Remove any older copy. Fabric API is optional.
3. Launch the Fabric profile and enter a world. Press **F5** twice from first person to see Peter from the front.
4. Press **F12** to open **No menu**. Use **Модель** (Model) to switch between Peter and your regular skin. Click **Готово** (Done) or press **Esc** or **F12** to close the menu.

**Liquid Glass** — The world blurs only behind the rounded glass panel. A soft highlight follows your cursor along the top edge. The live preview, labels and sliding switch stay sharp. The [GLSL shaders](src/main/resources/assets/griffin/shaders) are included in the mod. If they cannot load, a tinted panel keeps the controls readable.

### New in 1.3.0

- Drag the title to move the panel. Drag Peter horizontally to rotate the preview. The arrows below him turn the model by 45°. Click **360°** to face forward.
- Click **RU** to switch to English. Cycle through the three outfits using the arrows below **Model**. The shirt has a pen pocket, the tuxedo has a red bow tie and satin lapels, and the hoodie has a mountain print. Each has matching cuffs, trousers and shoes.
- **Glass** controls transparency and blur. The mod checks GitHub once per game session when you first enter a world. If a newer release is available, you get a local chat message and a HUD notification. Open **F12 → Glass → Open GitHub** to view it.
- Set `autoUpdates=false` in `config/griffinlocal.properties` before launching to disable automatic checks. **Check updates** still works manually. No automatic downloads or installation.
- The model starts enabled. Outfit, language, glass settings and the model switch are saved in `config/griffinlocal.properties`.

### What changes in multiplayer?

Only your client draws the model. Other players keep their own appearances, and the server needs no mod. Your armor, cape and elytra are hidden on Peter, while held items stay visible. Equipment still works normally. Your hitbox stays the same. The first-person arm matches the selected outfit.

## Русский

Griffin Local — клиентский мод для Fabric. В инвентаре и от третьего лица вместо своего персонажа ты увидишь объёмного Питера Гриффина в очках, белой рубашке и зелёных брюках. Питер моргает, размахивает руками при беге и меняет позу в прыжке. На лестнице он поочерёдно перехватывает перекладины, а в воде плывёт кролем.

### Установка и управление

1. Установи [Fabric Loader](https://fabricmc.net/use/installer/) для своей версии Minecraft и закрой игру.
2. Скачай [JAR мода](https://github.com/qnas-N1/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) и положи его в папку `mods` своего профиля. Удали старую копию, если она есть. Fabric API устанавливать необязательно.
3. Запусти профиль Fabric и зайди в мир. Чтобы увидеть Питера спереди, дважды нажми **F5** из вида от первого лица.
4. Нажми **F12**, чтобы открыть **No menu**. Переключатель **«Модель»** возвращает обычный скин или включает Питера. Закрыть меню можно кнопкой **«Готово»**, клавишей **Esc** или **F12**.

**Liquid Glass** — Мир размывается только под стеклянной панелью со скруглёнными углами. Мягкий блик на верхней кромке следует за курсором. Предпросмотр персонажа, надписи и плавный переключатель остаются чёткими. [Шейдеры GLSL](src/main/resources/assets/griffin/shaders) уже внутри мода. Если они не загрузятся, появится затемнённая панель.

### Новое в 1.3.0

- Перетаскивай панель за заголовок. Веди мышью по Питеру для поворота. Стрелки под ним поворачивают модель на 45°, а **360°** возвращает вид спереди.
- Нажми **RU / EN** для смены языка. Стрелками под переключателем **Модель** выбери рубашку с нагрудным карманом, смокинг с красной бабочкой или худи с горным пейзажем. Для каждого образа предусмотрены свои манжеты, брюки и обувь.
- В разделе **Стекло** настрой прозрачность и размытие. При первом входе в мир после запуска игры мод один раз проверяет GitHub. Если вышла новая версия, ты увидишь номер версии над панелью предметов и в локальном чате. Открой **F12 → Стекло → Открыть GitHub**, чтобы перейти к релизу.
- Для отключения автопроверки задай `autoUpdates=false` в `config/griffinlocal.properties` до запуска игры. Кнопка **Обновления** продолжит работать. Автоматической загрузки и установки нет.
- При первом запуске модель включена. Переключатель, костюм, язык и настройки стекла сохраняются в `config/griffinlocal.properties`.

### Что меняется на сервере?

Модель видишь только ты. Внешность других игроков остаётся прежней. На сервер ничего устанавливать не нужно. Броня, плащ и элитры скрыты на модели Питера, а предметы в руках видны. Экипировка работает как обычно. Хитбокс не меняется. От первого лица видна рука в выбранном костюме.

## Versions / Версии

| Release / Релиз | Menu / Меню | Switch model / Переключение модели |
| --- | --- | --- |
| [1.3.0](https://github.com/qnas-N1/GriffinLocal/releases/tag/v1.3.0) | F12 | Menu only / Только в меню |
| [1.2.0](https://github.com/qnas-N1/GriffinLocal/releases/tag/v1.2.0) | F12 | Menu only / Только в меню |
| [1.1.1](https://github.com/qnas-N1/GriffinLocal/releases/tag/v1.1.1) | F12 | Menu only / Только в меню |
| [1.1.0](https://github.com/qnas-N1/GriffinLocal/releases/tag/v1.1.0) | F8 | Menu or F7 / В меню или по F7 |
| [1.0.0](https://github.com/qnas-N1/GriffinLocal/releases/tag/v1.0.0) | — | F7 |

## Build / Сборка

Use JDK 25 to build. The mod runs on Java 21.<br>
Для сборки используй JDK 25. Для игры достаточно Java 21.

| Platform / Платформа | Command / Команда |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat clean build` |
| Linux / macOS | `./gradlew clean build` |

Output / Готовый JAR — `build/libs/`.

### Wardrobe / Гардероб

Run `java tools/Wardrobe.java` to regenerate the clothing texture atlas. Для обновления текстур одежды запусти `java tools/Wardrobe.java`.

### Minecraft Rus · 1.3.0

Griffin Local 1.3.0 uses [Minecraft Rus by Baldionlyfont](https://fontstruct.com/fontstructions/show/2590208) under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). Run `java tools/GlassAtlas.java` from the project root after editing the labels. The generator uses the original font in `tools/minecraft-rus/` and renders the labels at four GUI scales.

В версии 1.3.0 надписи меню выполнены шрифтом Minecraft Rus от Baldionlyfont (CC BY 3.0). После правки текста запусти `java tools/GlassAtlas.java` из корня проекта. Генератор использует оригинальный шрифт из `tools/minecraft-rus/` и создаёт надписи для четырёх масштабов интерфейса.

## Contributors / Участники

- [qnas-N1](https://github.com/qnas-N1) — project author and maintainer / автор проекта.
- OpenAI Codex — AI coding assistant / ИИ-помощник по разработке.

[Contributions / Вклад участников](CONTRIBUTORS.md)

## License / Лицензия

The original code and documentation are available under the [MIT License](LICENSE). This unofficial fan project grants no rights to third-party characters, trademarks or assets.

На оригинальный код и документацию распространяется [лицензия MIT](LICENSE). Этот неофициальный фанатский проект не предоставляет прав на чужих персонажей, товарные знаки и материалы.
