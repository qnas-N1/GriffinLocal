# Griffin Local

**Minecraft Java 1.21.4–1.21.11 · Fabric Loader 0.16.10+ · Java 21**

[Download JAR / Скачать JAR](https://github.com/steamdana268-debug/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) · [English](#english) · [Русский](#русский) · [Releases / Релизы](https://github.com/steamdana268-debug/GriffinLocal/releases)

Play as Peter Griffin on your own screen. Everyone else still sees your usual skin.

Играй за Питера Гриффина на своём экране. Остальные игроки по-прежнему видят твой обычный скин.

<p align="center">
  <img src="docs/images/liquid-glass-day.png" width="100%" alt="No menu in daylight with the model enabled / Стеклянное меню днём с включённой моделью">
</p>
<p align="center">
  <img src="docs/images/peter-grove.png" width="49%" alt="Peter Griffin in third person in a flowering grove / Питер Гриффин от третьего лица в цветущей роще">
  <img src="docs/images/liquid-glass-night.png" width="49%" alt="No menu at night / Стеклянное меню ночью">
</p>

## English

Griffin Local is a client-side Fabric mod that replaces your character with a custom 3D Peter Griffin model in third person and in your inventory. His glasses, white shirt and green trousers move with the vanilla player animations.

### Install and play

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version and close the game.
2. Put [the mod JAR](https://github.com/steamdana268-debug/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) in your game profile’s `mods` folder. Remove any older copy. Fabric API is optional.
3. Launch the Fabric profile and enter a world. Press **F5** twice from first person to see Peter from the front.
4. Press **F12** to open **No menu**. Use **Модель** (Model) to switch between Peter and your regular skin. Click **Готово** (Done) or press **Esc** or **F12** to close the menu.

**New in 1.2.0** — The world blurs only behind the rounded glass panel. A soft highlight follows your cursor along the top edge. The live preview, labels and sliding switch stay sharp. The [GLSL shaders](src/main/resources/assets/griffin/shaders) are included in the mod. If they cannot load, the menu falls back to Minecraft’s built-in background effect.

The model starts enabled. The menu is in Russian and saves your choice in `config/griffinlocal.properties`.

### What changes in multiplayer?

Only your client draws the model. Other players keep their own appearances, and the server needs no mod. Your armor, cape and elytra are hidden on Peter, while held items stay visible. Equipment still works normally. Your hitbox and first-person view stay the same.

## Русский

Griffin Local — клиентский мод для Fabric. В инвентаре и от третьего лица вместо своего персонажа ты увидишь объёмного Питера Гриффина в очках, белой рубашке и зелёных брюках. Модель повторяет стандартные движения игрока.

### Установка и управление

1. Установи [Fabric Loader](https://fabricmc.net/use/installer/) для своей версии Minecraft и закрой игру.
2. Скачай [JAR мода](https://github.com/steamdana268-debug/GriffinLocal/releases/latest/download/GriffinLocal-1.21.4-1.21.11.jar) и положи его в папку `mods` своего профиля. Удали старую копию, если она есть. Fabric API устанавливать необязательно.
3. Запусти профиль Fabric и зайди в мир. Чтобы увидеть Питера спереди, дважды нажми **F5** из вида от первого лица.
4. Нажми **F12**, чтобы открыть **No menu**. Переключатель **«Модель»** возвращает обычный скин или включает Питера. Закрыть меню можно кнопкой **«Готово»**, клавишей **Esc** или **F12**.

**Новое в 1.2.0** — Мир размывается только под стеклянной панелью со скруглёнными углами. Мягкий блик на верхней кромке следует за курсором. Предпросмотр персонажа, надписи и плавный переключатель остаются чёткими. [Шейдеры GLSL](src/main/resources/assets/griffin/shaders) уже внутри мода. Если они не загрузятся, меню использует стандартный фон Minecraft.

При первом запуске модель включена. Меню на русском языке, выбор сохраняется в `config/griffinlocal.properties`.

### Что меняется на сервере?

Модель видишь только ты. Внешность других игроков остаётся прежней. На сервер ничего устанавливать не нужно. Броня, плащ и элитры скрыты на модели Питера, а предметы в руках видны. Экипировка работает как обычно. Хитбокс и вид от первого лица не меняются.

## Versions / Версии

| Release / Релиз | Menu / Меню | Switch model / Переключение модели |
| --- | --- | --- |
| [1.2.0](https://github.com/steamdana268-debug/GriffinLocal/releases/tag/v1.2.0) | F12 | Menu only / Только в меню |
| [1.1.1](https://github.com/steamdana268-debug/GriffinLocal/releases/tag/v1.1.1) | F12 | Menu only / Только в меню |
| [1.1.0](https://github.com/steamdana268-debug/GriffinLocal/releases/tag/v1.1.0) | F8 | Menu or F7 / В меню или по F7 |
| [1.0.0](https://github.com/steamdana268-debug/GriffinLocal/releases/tag/v1.0.0) | — | F7 |

## Build / Сборка

Use JDK 25 to build. The mod runs on Java 21.<br>
Для сборки используй JDK 25. Для игры достаточно Java 21.

| Platform / Платформа | Command / Команда |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat clean build` |
| Linux / macOS | `./gradlew clean build` |

Output / Готовый JAR — `build/libs/`.

## Contributors / Участники

- [steamdana268-debug](https://github.com/steamdana268-debug) — project author and maintainer / автор проекта.
- OpenAI Codex — AI coding assistant / ИИ-помощник по разработке.

[Contributions / Вклад участников](CONTRIBUTORS.md)

## License / Лицензия

The original code and documentation are available under the [MIT License](LICENSE). This unofficial fan project grants no rights to third-party characters, trademarks or assets.

На оригинальный код и документацию распространяется [лицензия MIT](LICENSE). Этот неофициальный фанатский проект не предоставляет прав на чужих персонажей, товарные знаки и материалы.
