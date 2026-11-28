# Тестирование coursework-ветки

## Фактически выполненные команды

| Команда | Результат |
|---|---|
| `./gradlew testDebugUnitTest assembleDebug --no-daemon` | PASS после добавления daily и cache |
| `./gradlew compileDebugAndroidTestKotlin --no-daemon` | PASS |
| `./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin --no-daemon` | PASS, последний запуск после геолокации |
| `./gradlew connectedDebugAndroidTest` | PASS, 4/4 на `Medium_Phone(AVD) - 17` |

JVM-проверки включают существующие 5 unit-тестов, 3 интеграционных теста и дополнительные проверки mapping дневного прогноза и offline cache fallback. Android UI-прогон после coursework выполнил 4 теста на эмуляторе; все прошли.

## Добавленные проверки

- `LayerIntegrationTest.hourlyForecastFlowsThroughRepositoryMappingAndHomeViewModel` проверяет преобразование daily DTO в domain.
- `LayerIntegrationTest.weatherRepositoryReturnsCachedForecastWhenNetworkFails` проверяет выдачу кэшированных данных с флагом `isFromCache` и временем обновления.
- `WeatherUiTest.dailyForecastDisplaysFiveDaySection` проверяет реальный Compose-компонент пятидневного прогноза.

## Ручная проверка

1. Собрать и установить `app-debug.apk` на эмулятор.
2. Выбрать город через поиск; убедиться, что показываются температура, описание, давление, 24 часа и 5 дней.
3. Открыть «Подробный прогноз», затем повернуть эмулятор — в landscape summary должен быть слева, дневной прогноз справа.
4. Добавить город в избранное, открыть его и удалить.
5. В настройках переключить °F и м/с, вернуться на главный экран, перезапустить приложение и проверить сохранение.
6. Нажать «Погода по моему местоположению», выдать разрешение. На эмуляторе должна быть задана последняя координата.
7. Для проверки offline сначала успешно загрузить город, затем отключить сеть и повторно открыть город. Карточка должна получить признак кэшированных данных.
8. Проверить осадочное предупреждение только на данных, где среди ближайших 24 часов есть вероятность не ниже 60%.

## Ограничения

- В окружении не удалось загрузить `play-services-location:21.3.0` из Google Maven из-за TLS handshake; реализовано чтение последней координаты через платформенный `LocationManager`, а не Fused Provider.
- Offline cache хранит сериализованную domain-модель JSON; формат следует проверять при будущих изменениях модели.
- Для ручной проверки геолокации эмулятор должен иметь заданную координату.
