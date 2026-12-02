package com.magioli.recipesharing.Client;

import com.magioli.recipesharing.Client.entities.GeoAddress;

public interface AddressClient {

    GeoAddress getAddress(String ip);
}
