package com.magioli.recipesharing.Client.Impl;

import com.magioli.recipesharing.Client.WeatherClient;
import com.magioli.recipesharing.Client.entities.GeoAddress;
import com.magioli.recipesharing.Client.entities.WeatherStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class VisualCrossingClient implements WeatherClient {

    private GeoIp2Client geoIp2Client;
    private RestClient restClient;
    private final String WEATHER_API = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/";

    public VisualCrossingClient(GeoIp2Client geoIp2Client, RestClient.Builder builder) {
        this.geoIp2Client = geoIp2Client;
        this.restClient = builder
                .baseUrl(WEATHER_API)
                .defaultHeader("Accept", "application/json").build();
    }

    @Override
    public WeatherStatus getCurrentWeatherConditions(String ip) {
        String requestParams = "?unitGroup=metric&include=current&elements=temp";
        GeoAddress address = geoIp2Client.getAddress(ip);
        return restClient.get()
                .uri(address.getCity() + "," + address.getCountry() + requestParams)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        (_, _) -> new BadCredentialsException("There is weather data for current ip: " + ip) )
                .body(WeatherStatus.class);
    }
}
