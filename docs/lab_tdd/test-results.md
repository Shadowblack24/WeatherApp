# Результаты запусков

## Окружение

- Windows 11.
- JDK 21: `C:/Users/Max/.jdks/ms-21.0.13.0.2`.
- Gradle Wrapper 8.13.
- Android SDK из `local.properties`.
- UI-эмулятор: `Medium_Phone_API_37.0` (Android 17).

## Фактические команды и результаты

| Команда | Результат |
|---|---|
| `./gradlew testDebugUnitTest --tests com.example.weatherapp.PrecipitationAlertUseCaseTest` до реализации | RED: 3 теста, 1 failure |
| Та же команда после GREEN | PASS, `BUILD SUCCESSFUL` |
| `./gradlew testDebugUnitTest` после REFACTOR | PASS, `BUILD SUCCESSFUL`; 12 unit JVM-тестов суммарно: 12 успешных |
| `./gradlew assembleDebug testDebugUnitTest compileDebugAndroidTestKotlin` | PASS, `BUILD SUCCESSFUL` |
| `./gradlew connectedDebugAndroidTest` — первый запуск | 1 UI failure на проверке поздней карточки; тест исправлен добавлением tag/уточнением semantics |
| `./gradlew connectedDebugAndroidTest` — повторный запуск | PASS, 3 теста на эмуляторе: 3 успешных, включая 2 обязательных UI-теста |

## Обязательные тесты

- Unit: 5/5 успешно.
- Integration: 3/3 успешно.
- UI: 2/2 успешно на эмуляторе.
- Дополнительные TDD: 3/3 успешно после GREEN и REFACTOR.

## Предупреждения сборки

Gradle сообщил существующее предупреждение Room о не заданном каталоге экспортируемой схемы и предупреждения deprecated API `hiltViewModel`; сборка и тесты при этом завершились успешно. Эти unrelated предупреждения не отключались.

## Невыполненные проверки

Полный ручной регрессионный сценарий с реальными запросами Open-Meteo, включая отсутствие интернета и фактическую смену города в запущенном UI, автоматически не выполнялся. Тесты изолированы от сети; ручная инструкция приведена в итоговом отчёте агента.
