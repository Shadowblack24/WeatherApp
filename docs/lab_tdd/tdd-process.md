# TDD RED → GREEN → REFACTOR

## RED

Созданы три теста `PrecipitationAlertUseCaseTest`: выбор первого часа от 60%, отсутствие предупреждения ниже порога и ограничение ближайшими 24 записями. Для получения компилируемого, но заведомо неполного контракта use case был добавлен минимальный skeleton, возвращавший `null`.

Команда:

```text
./gradlew testDebugUnitTest --tests com.example.weatherapp.PrecipitationAlertUseCaseTest --no-daemon
```

Фактический результат: `3 tests completed, 1 failed`; упал тест выбора первого qualifying часа с `AssertionError` в `PrecipitationAlertUseCaseTest.kt:21`. Лог сохранён в `red-result.txt`.

Коммит: `8b740c3f55a37ba41f3070374b460c22cd623627`.

## GREEN

Добавлена минимальная реализация `GetPrecipitationAlertUseCase`: анализируется только `take(24)`, выбирается первый элемент с `precipitationProbability >= threshold`, возвращается `PrecipitationAlert` или `null`.

Фактический результат: `BUILD SUCCESSFUL`; все 3 TDD-теста прошли. Лог сохранён в `green-result.txt`.

Коммит: `79ad01b4fce888faec01797874b8e522854d0367`.

## REFACTOR

Вынесены именованные методы `meetsThreshold` и `HourlyForecast.toAlert`, оставлены именованные константы порога и максимального количества часов. Поведение не изменилось.

Фактический результат: полный `testDebugUnitTest` завершился `BUILD SUCCESSFUL`. Лог сохранён в `refactor-result.txt`.

Коммит: `d60616e0df1599a7d34ab4d543870b0b231117e5`.
