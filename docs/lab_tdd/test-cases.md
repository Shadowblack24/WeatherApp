# Тест-кейсы

| ID | Тип | Название | Компонент | Входные данные | Ожидаемый результат | Фактический результат | Статус | Файл |
|---|---|---|---|---|---|---|---|---|
| UT-01 | Unit | getWeatherReturnsRepositoryWeatherForAnExistingCity | GetWeatherUseCase | WeatherInfo для Москвы | Возвращается та же модель | Совпало | PASS | `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` |
| UT-02 | Unit | getWeatherPropagatesRepositoryFailure | GetWeatherUseCase | Result.failure | Ошибка доступна вызывающему коду | Совпало | PASS | `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` |
| UT-03 | Unit | addFavoriteCityReturnsRepositoryResult | AddFavoriteCityUseCase | Результаты fake repository true/false | Результат передаётся без искажения | Совпало | PASS | `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` |
| UT-04 | Unit | deleteFavoriteCityCallsRepositoryWithTheSelectedEntity | DeleteFavoriteCityUseCase | FavoriteCityEntity | В repository передан выбранный город | Совпало | PASS | `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` |
| UT-05 | Unit | getFavoriteCitiesReturnsRepositoryCities | GetFavoriteCitiesUseCase | Список fake repository | Возвращается ожидаемый список | Совпало | PASS | `app/src/test/java/com/example/weatherapp/DomainUseCaseTest.kt` |
| IT-01 | Integration | currentWeatherFlowsFromRemoteDataThroughUseCaseToHomeViewModel | WeatherApi → WeatherRepositoryImpl → GetWeatherUseCase → HomeViewModel | Fake DTO текущей погоды и fake geocoding | В ViewModel публикуются город, температура, влажность | Совпало | PASS | `app/src/test/java/com/example/weatherapp/LayerIntegrationTest.kt` |
| IT-02 | Integration | hourlyForecastFlowsThroughRepositoryMappingAndHomeViewModel | Hourly DTO → repository mapping → ViewModel | Два почасовых элемента с probability | Список HourlyForecast содержит преобразованные значения | Совпало | PASS | `app/src/test/java/com/example/weatherapp/LayerIntegrationTest.kt` |
| IT-03 | Integration | favoriteCityFlowsFromLocalDataThroughRepositoryUseCasesToFavoritesViewModel | Fake DAO → FavoriteRepositoryImpl → use cases → FavoritesViewModel | Город Воронеж | Город появляется в state ViewModel | Совпало | PASS | `app/src/test/java/com/example/weatherapp/LayerIntegrationTest.kt` |
| UI-01 | UI | weatherSummaryDisplaysCityTemperatureAndFavoriteAction | WeatherSummaryCard | Калуга, 16.5 °C | Видны город, температура и кнопка избранного | Выполнено на эмуляторе | PASS | `app/src/androidTest/java/com/example/weatherapp/WeatherUiTest.kt` |
| UI-02 | UI | hourlyForecastScrollRevealsLaterForecastCards | HourlyForecastSection/LazyRow | 8 карточек, свайп влево | После свайпа доступен поздний элемент 23:00/+17° | Выполнено на эмуляторе | PASS | `app/src/androidTest/java/com/example/weatherapp/WeatherUiTest.kt` |

Отдельно от обязательных десяти тестов: 3 TDD-теста `PrecipitationAlertUseCaseTest` проверяют новую функцию.
