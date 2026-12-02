package com.magioli.recipesharing.constants;

import java.util.Collections;
import java.util.List;

public class ApplicationConstants {

    public ApplicationConstants() {
        throw new RuntimeException("You cannot instantiate this class.");
    }

    public static final String DEFAULT_JWT_SECRET = "XwDCtNcAEiCxDQQui-ASw582NZ3FSKvIsqulO7K_vkY";
    public static final String AUTHORIZATION_TOKEN_HEADER = "Authorization";

    public static final List<String> standardUnits = List.of("g", "kg", "ml", "l",
            "pc", "tsp", "tbsp", "dash");

    public static final String DEFAULT_MMDB_LOCATION = "C:\\Users\\artur\\DB\\geolite-database\\GeoLite2-City_20261201\\GeoLite2-City.mmdb";
}
