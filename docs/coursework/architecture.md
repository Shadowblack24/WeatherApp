# Архитектура WeatherApp после доработки

## Слои

- `data.remote`: Retrofit-клиенты Open-Meteo и DTO текущей, почасовой и дневной погоды.
- `data.local`: Room database, избранные города и кэш последнего прогноза.
- `data.repository`: преобразует DTO в domain-модели, сохраняет успешный ответ и возвращает кэш при ошибке сети.
- `domain.model`: `WeatherInfo`, `HourlyForecast`, `DailyForecast`, описание WMO-кодов.
- `domain.usecase`: получение погоды, предупреждение об осадках, операции избранного.
- `presentation`: Compose-экраны, ViewModel и Navigation Compose.

## Поток данных

```mermaid
flowchart LR
    API[Open-Meteo Retrofit] --> R[WeatherRepositoryImpl]
    R --> W[WeatherInfo / Forecast models]
    R --> C[(Room weather_cache)]
    C --> R
    W --> VM[HomeViewModel]
    VM --> H[HomeScreen]
    VM --> D[DetailedWeatherScreen]
```

Поиск города сначала получает координаты через geocoding API. Затем одним weather-запросом загружаются `current`, `hourly` на 24 часа и `daily` на 5 дней.

## База данных

Версия Room повышена с 1 до 2. Таблица избранных городов сохранена. Добавлена `weather_cache` с ключом города, JSON-представлением `WeatherInfo` и временем обновления. Используется явная миграция `1 → 2`, destructive migration не применяется.

## Экраны

- Главный экран: текущая погода, предупреждение об осадках, 24 часа и 5 дней.
- Подробный экран: те же данные в вертикальной портретной компоновке или в двух колонках при landscape.
- Поиск и избранное сохранены.
- Настройки: единицы температуры и скорости ветра, экран «О приложении».

## Решения и ограничения

Основная бизнес-логика осталась в repository/domain, Compose отвечает только за отображение. Геолокация использует runtime-разрешения и последнюю координату Android `LocationManager`; подключение Fused Location Provider отложено, потому что зависимость не загрузилась в текущем сетевом окружении Gradle.
