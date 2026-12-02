package com.magioli.recipesharing.Client;

import com.magioli.recipesharing.Client.entities.WeatherStatus;

public interface WeatherClient {

    WeatherStatus getCurrentWeatherConditions(String ip);
}
