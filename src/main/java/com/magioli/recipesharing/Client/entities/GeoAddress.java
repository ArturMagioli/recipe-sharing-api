package com.magioli.recipesharing.Client.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class GeoAddress {
    private String ip;
    private String city;
    private String country;
}
