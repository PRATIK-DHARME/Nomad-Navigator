package com.example.nomadnavigator.location;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Looper;

import com.example.nomadnavigator.domain.model.Coordinates;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.Tasks;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

public class DefaultLocationTracker implements LocationTracker {

    private static final long REQUEST_TIMEOUT_SECONDS = 5L;

    private final FusedLocationProviderClient client;
    private final LocationManager locationManager;

    public DefaultLocationTracker(Application application) {
        this.client = LocationServices.getFusedLocationProviderClient(application);
        this.locationManager = (LocationManager) application.getSystemService(Context.LOCATION_SERVICE);
    }

    @SuppressLint("MissingPermission")
    @Override
    public Coordinates getCurrentLocation() throws Exception {
        if (!isLocationEnabled()) {
            return null;
        }
        try {
            Location last = Tasks.await(client.getLastLocation(), REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (last != null) {
                return toCoordinates(last);
            }
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof SecurityException) {
                throw (SecurityException) cause;
            }
            // ignore other failures and fall back to a fresh update
        } catch (TimeoutException e) {
            // timed out waiting for cached location; request a fresh update below
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }

        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<Location> locationRef = new AtomicReference<>();

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 10_000L)
            .setWaitForAccurateLocation(false)
            .setMaxUpdates(1)
            .build();

        LocationCallback callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    locationRef.set(location);
                }
                latch.countDown();
                client.removeLocationUpdates(this);
            }
        };

        client.requestLocationUpdates(request, callback, Looper.getMainLooper());

        if (!latch.await(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            client.removeLocationUpdates(callback);
            return null;
        }

        Location location = locationRef.get();
        return location != null ? toCoordinates(location) : null;
    }

    @Override
    public boolean isLocationEnabled() {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private Coordinates toCoordinates(Location location) {
        return new Coordinates(location.getLatitude(), location.getLongitude());
    }
}
