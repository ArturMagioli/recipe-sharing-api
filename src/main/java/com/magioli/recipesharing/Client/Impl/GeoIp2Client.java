package com.magioli.recipesharing.Client.Impl;

import com.magioli.recipesharing.Client.AddressClient;
import com.magioli.recipesharing.Client.entities.GeoAddress;
import com.magioli.recipesharing.constants.ApplicationConstants;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.CityResponse;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;

@Component
public class GeoIp2Client implements AddressClient {

    private DatabaseReader dbReader;

    public GeoIp2Client(Environment env) throws IOException {
        File database = new File(env.getProperty("MMDB_LOCATION"), ApplicationConstants.DEFAULT_MMDB_LOCATION);
        this.dbReader = new DatabaseReader.Builder(database).build();
    }

    @Override
    public GeoAddress getAddress(String ip) {
        try {
            InetAddress ipAddress = InetAddress.getByName(ip);
            CityResponse response = dbReader.city(ipAddress);
            String cityName = response.city().name();
            String countryName = response.country().name();
            return new GeoAddress(ip, cityName, countryName);
        } catch (IOException e) {
            System.out.println("error! -> " + e);
        } catch (GeoIp2Exception e) {
            System.out.println("error! -> " + e);
        }
        return null;
    }
}
