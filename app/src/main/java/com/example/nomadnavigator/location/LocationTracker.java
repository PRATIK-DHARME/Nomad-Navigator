package com.example.nomadnavigator.location;

import com.example.nomadnavigator.domain.model.Coordinates;

public interface LocationTracker {
    Coordinates getCurrentLocation() throws Exception;
    boolean isLocationEnabled();
}
