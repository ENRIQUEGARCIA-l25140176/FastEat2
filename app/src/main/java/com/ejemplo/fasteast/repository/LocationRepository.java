package com.ejemplo.fasteast.repository;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

public class LocationRepository {
    // Coordenadas de ejemplo (ajustar a la ubicación real del local)
    private static final double STORE_LAT =20.593738;
    private static final double STORE_LNG =-100.404386;
    private static final float MAX_RADIUS_METERS = 3000f; // 3 km

    private final FusedLocationProviderClient fusedLocationClient;

    public LocationRepository(Context context) {
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context.getApplicationContext());
    }

    @SuppressLint("MissingPermission")
    public void checkUserWithinRadius(GeofenceCallback callback) {
        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        callback.onError("No se pudo obtener la ubicación actual.");
                        return;
                    }
                    float[] results = new float[1];
                    Location.distanceBetween(
                            location.getLatitude(),
                            location.getLongitude(),
                            STORE_LAT,
                            STORE_LNG,
                            results
                    );
                    float distanceMeters = results[0];
                    boolean withinRadius = distanceMeters <= MAX_RADIUS_METERS;
                    callback.onResult(withinRadius, distanceMeters);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface GeofenceCallback {
        void onResult(boolean withinRadius, float distanceMeters);
        void onError(String errorMessage);
    }
}