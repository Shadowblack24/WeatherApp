# Изменения

## Созданные файлы

- `app/src/main/java/com/example/weatherapp/domain/usecase/GetPrecipitationAlertUseCase.kt` — domain-логика предупреждения.
- `app/src/main/java/com/example/weatherapp/presentation/components/WeatherSummaryCard.kt` — выделенная карточка текущей погоды.
- `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` — 5 unit-тестов.
- `app/src/test/java/com/example/weatherapp/LayerIntegrationTest.kt` — 3 интеграционных теста.
- `app/src/test/java/com/example/weatherapp/PrecipitationAlertUseCaseTest.kt` — TDD-тесты.
- `app/src/androidTest/java/com/example/weatherapp/WeatherUiTest.kt` — 2 Compose UI-теста.
- `docs/lab_tdd/*` — документация и фактические логи TDD.

## Изменённые файлы

- `app/build.gradle.kts`, `gradle/libs.versions.toml` — добавлены `androidx.arch.core:core-testing` и `kotlinx-coroutines-test`.
- `HomeViewModel.kt` — расчёт предупреждения при каждом обновлении погодных данных.
- `HomeScreen.kt` — заметная карточка предупреждения под текущей погодой; карточка не отображается при `null`.
- `HourlyForecastSection.kt` — semantic tag для стабильной проверки прокрутки.

## Архитектурные решения

Расчёт не размещён в Compose: `GetPrecipitationAlertUseCase` принимает уже существующий `hourlyForecast`, ограничивает анализ 24 часами и поддерживает настраиваемый threshold. `HomeViewModel` преобразует результат в UI state, а экран только отображает его.

Интеграционные тесты не используют внешний интернет: API и DAO заменены контролируемыми fake-реализациями, при этом repository, use case и ViewModel остаются реальными.
