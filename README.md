# PHP Packagist Catalog — KMP

Кроссплатформенное приложение (Compose Multiplatform): каталог пакетов PHP из [Packagist](https://packagist.org).

**Предметная область:** каталог PHP-пакетов. Список пакетов с описанием и статистикой; поиск по названию; постраничная загрузка; избранное; экран детали пакета со списком зависимостей (`require`) и переходом по зависимостям в другой пакет.

**Данные:** живой API Packagist.

- список и поиск — `https://packagist.org/search.json?q=…&page=…&per_page=20`
- популярные пакеты (пустой запрос) — `https://packagist.org/explore/popular.json?page=…&per_page=20`
- деталь пакета — `https://packagist.org/packages/{vendor}/{name}.json`

## Структура

- `shared` — общий модуль: `domain` (модели и интерфейсы), `data` (Ktor-клиент, DTO, мапперы, источник данных), `presentation` (экраны, ViewModel, тема, ресурсы `ru`/`en`).
- `androidApp` — Android-приложение.
- `desktopApp` — десктопное приложение (JVM).
- `webApp` — веб-приложение (JS и WasmJS), с историей браузера.

HTTP-движок выбирается под таргет через `expect`/`actual`: OkHttp на Android, CIO на JVM, JS-движок на web.

## Запуск

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- Web (JS): `./gradlew :webApp:jsBrowserDevelopmentRun`

## Тема и язык

Переключение светлой/тёмной/системной темы и языка RU/EN — кнопками в шапке приложения.
