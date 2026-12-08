# FASTLAUNCHER Client — Fabric-мод для Minecraft Java 1.21.4

Внутриигровое меню на **RIGHT SHIFT** (игра не ставится на паузу): Visuals, Sky, Fog, Enchantments,
Particles, Interface, Profiles, Settings. Все настройки реально меняют графику и сохраняются в
`.minecraft/config/fastlauncher/config.json`.

## Сборка (нужна один раз)

### Вариант A — GitHub Actions (ничего ставить не нужно)
1. Создайте репозиторий на GitHub, загрузите в него содержимое этой папки (вместе с `.github/`).
2. Вкладка **Actions → Build FASTLAUNCHER Client → Run workflow**.
3. Скачайте артефакт `fastlauncher-client` — внутри `fastlauncher-client-1.0.0.jar`.

### Вариант B — локально
Нужны JDK 21 и Gradle 8.11+ (или откройте папку в IntelliJ IDEA — она сама всё настроит):
```
gradle build
```
Готовый файл: `build/libs/fastlauncher-client-1.0.0.jar` (не `-sources`).

## Установка
1. Установите **Fabric Loader** для 1.21.4: https://fabricmc.net/use/installer/
2. Положите в `.minecraft/mods`: **Fabric API** (для 1.21.4) и `fastlauncher-client-1.0.0.jar`.
3. Запустите профиль Fabric 1.21.4, зайдите в мир, нажмите **Right Shift**.

## Как работает каждая вкладка
- **Sky** — цвет неба днём/ночью (с учётом дождя), градиент зенит→горизонт, цвета заката и рассвета,
  яркость звёзд, звёзды днём. RGB-ползунки, HEX-поле, палитра, превью.
- **Fog** — режимы Vanilla / Custom / Off, цвет, плотность, дальность, прозрачность, плавность перехода, превью.
  Под водой, в лаве и при слепоте туман остаётся ванильным.
- **Enchantments** — перекраска свечения зачарований (голубой, фиолетовый, красный, зелёный, белый, свой цвет),
  яркость, интенсивность, эффекты Classic / Soft / Sharp / Rainbow / Inverted.
  Работает подменой текстур свечения во время игры.
- **Particles** — цвет (Solid / Rainbow / Gradient), размер, яркость, количество; отдельные настройки частиц зелий;
  кнопка «Spawn test particles» для проверки.
- **Interface** — цвет акцента/текста меню, прозрачность и масштаб меню, анимации, тонировка ванильных экранов,
  HUD-элементы (FPS, координаты, watermark), которые перетаскиваются мышью.
- **Profiles** — сохранение/загрузка/удаление профилей, импорт и экспорт через буфер обмена (строка `FV1:...`),
  пресеты FASTVISUALS (Neon Night, Aurora, Sunset Dream, Crimson Void, Frozen Ice, Clear View), полный сброс.
- **Settings** — смена клавиши меню, сохранение, папка конфига, диагностика хуков рендера.

## Диагностика
Код написан под Yarn 1.21.4+build.8 без возможности запустить игру при написании. Во вкладке
**Settings → Render hook diagnostics** видно, какие хуки реально сработали (`[ACTIVE]`).
Если хук остаётся `[waiting]` после входа в мир, значит соответствующий метод Minecraft назван иначе —
пришлите `.minecraft/logs/latest.log` (и лог сборки, если сборка падает), я поправлю.
Если версия Fabric API `0.119.2+1.21.4` в `gradle.properties` не находится, возьмите актуальную для 1.21.4
на https://modrinth.com/mod/fabric-api/versions.
