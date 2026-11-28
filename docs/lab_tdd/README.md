# Лабораторная работа: автоматизированное тестирование и TDD WeatherApp

## Цель

Добавить автоматизированные unit-, интеграционные и UI-тесты, а также разработать по циклу RED → GREEN → REFACTOR функцию предупреждения о высокой вероятности осадков.

## Исходный проект

WeatherApp («Погода+») на Kotlin и Jetpack Compose. Архитектура MVVM + Clean Architecture: data, domain, presentation, Hilt, Retrofit/Open-Meteo и Room. На момент анализа в ветке `origin/master` уже присутствовали поиск города, текущая погода, избранное и почасовой прогноз на 24 часа.

## Выполнено

- Добавлены 5 unit-тестов domain use case.
- Добавлены 3 интеграционных теста data → domain → presentation/ViewModel с контролируемыми fake-источниками данных.
- Добавлены 2 Compose UI-теста; тест прокрутки выполняется на Android-эмуляторе.
- Реализован `GetPrecipitationAlertUseCase`: выбирает первый из ближайших 24 часов с вероятностью осадков не ниже порога.
- Предупреждение подключено к `HomeViewModel` и главному экрану.
- Сохранена история TDD отдельными коммитами.

## Технологии тестирования

- JUnit 4.
- `kotlinx-coroutines-test` и `InstantTaskExecutorRule`.
- Compose UI Testing.
- Контролируемые fake API и fake DAO; реальные Open-Meteo HTTP-запросы в тестах не выполняются.

## Запуск

Из корня проекта с JDK 21:

```bash
./gradlew testDebugUnitTest --no-daemon
./gradlew connectedDebugAndroidTest --no-daemon
./gradlew assembleDebug --no-daemon
```

На Windows в этой среде использовался JDK `C:/Users/Max/.jdks/ms-21.0.13.0.2` и эмулятор `Medium_Phone_API_37.0`.

Фактические результаты приведены в `test-results.md`, описание TDD — в `tdd-process.md`. Видимая история работы с Hermes Agent зафиксирована в [`agent-chat-log.md`](agent-chat-log.md).
