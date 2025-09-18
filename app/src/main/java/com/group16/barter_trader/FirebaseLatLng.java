package com.group16.barter_trader;

import com.google.android.gms.maps.model.LatLng;

import java.io.Serializable;

public class FirebaseLatLng implements Serializable {
    public double latitude;
    public double longitude;

    // No-argument constructor is needed by Firebase
    public FirebaseLatLng() {
    }

    public FirebaseLatLng(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Convert to LatLng
    public LatLng toLatLng() {
        return new LatLng(latitude, longitude);
    }


    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
