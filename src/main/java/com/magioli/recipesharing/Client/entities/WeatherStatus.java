package com.magioli.recipesharing.Client.entities;

public record WeatherStatus (
        String address,
        String timezone,
        CurrentConditions currentConditions
) {
}
