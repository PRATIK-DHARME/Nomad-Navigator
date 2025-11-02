package com.example.nomadnavigator.ui.details;

import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.usecase.GetPlaceDetailsUseCase;
import com.example.nomadnavigator.domain.usecase.IsPlaceSavedUseCase;
import com.example.nomadnavigator.domain.usecase.ToggleSavedPlaceUseCase;
import com.example.nomadnavigator.domain.util.GeoUtils;
import com.example.nomadnavigator.domain.util.Result;
import com.example.nomadnavigator.location.LocationTracker;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class PlaceDetailsViewModel extends ViewModel {

    private final GetPlaceDetailsUseCase getPlaceDetailsUseCase;
    private final ToggleSavedPlaceUseCase toggleSavedPlaceUseCase;
    private final IsPlaceSavedUseCase isPlaceSavedUseCase;
    private final LocationTracker locationTracker;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<PlaceDetailsUiState> state = new MutableLiveData<>(PlaceDetailsUiState.initial());

    private Future<?> currentLoadFuture;
    private String currentXid;

    @Inject
    public PlaceDetailsViewModel(
        GetPlaceDetailsUseCase getPlaceDetailsUseCase,
        ToggleSavedPlaceUseCase toggleSavedPlaceUseCase,
        IsPlaceSavedUseCase isPlaceSavedUseCase,
        LocationTracker locationTracker
    ) {
        this.getPlaceDetailsUseCase = getPlaceDetailsUseCase;
        this.toggleSavedPlaceUseCase = toggleSavedPlaceUseCase;
        this.isPlaceSavedUseCase = isPlaceSavedUseCase;
        this.locationTracker = locationTracker;
    }

    public LiveData<PlaceDetailsUiState> getState() {
        return state;
    }

    public void load(@NonNull String xid) {
        if (xid.isEmpty()) {
            return;
        }
        PlaceDetailsUiState currentState = getCurrentState();
        if (xid.equals(currentXid) && currentState.place != null && !currentState.isLoading) {
            return;
        }
        currentXid = xid;
        if (currentLoadFuture != null && !currentLoadFuture.isDone()) {
            currentLoadFuture.cancel(true);
        }
        state.setValue(PlaceDetailsUiState.builder(currentState)
            .setIsLoading(true)
            .setErrorMessage(null)
            .setPlace(null)
            .build());
        currentLoadFuture = executor.submit(() -> performLoad(xid));
    }

    public void toggleSaved() {
        PlaceDetailsUiState current = getCurrentState();
        PlaceDetails place = current.place;
        if (place == null) {
            return;
        }
        executor.execute(() -> {
            Result<Boolean> result = toggleSavedPlaceUseCase.execute(place);
            if (result.isSuccess() && result.getData() != null) {
                boolean saved = result.getData();
                postState(builder -> builder.setIsSaved(saved));
            }
        });
    }

    private void performLoad(String xid) {
        Coordinates userCoordinates = null;
        try {
            userCoordinates = locationTracker.getCurrentLocation();
        } catch (Exception ignored) {
            userCoordinates = null;
        }
        final Coordinates finalUserCoordinates = userCoordinates;
        postState(builder -> builder.setUserCoordinates(finalUserCoordinates));

        boolean isSaved = false;
        try {
            isSaved = isPlaceSavedUseCase.execute(xid);
        } catch (Exception ignored) {
            isSaved = false;
        }
        final boolean savedStatus = isSaved;
        postState(builder -> builder.setIsSaved(savedStatus));

        Result<PlaceDetails> result = getPlaceDetailsUseCase.execute(xid);
        if (result.isSuccess() && result.getData() != null) {
            PlaceDetails details = result.getData();
            Double distance = null;
            if (finalUserCoordinates != null && details.getCoordinates() != null) {
                distance = GeoUtils.distanceMeters(finalUserCoordinates, details.getCoordinates());
            }
            final Double finalDistance = distance;
            postState(builder -> builder
                .setIsLoading(false)
                .setErrorMessage(null)
                .setPlace(details)
                .setIsSaved(savedStatus)
                .setUserCoordinates(finalUserCoordinates)
                .setDistanceMeters(finalDistance)
            );
        } else {
            Throwable error = result.getError();
            String message = error != null && error.getMessage() != null
                ? error.getMessage()
                : "Unable to load details";
            postState(builder -> builder
                .setIsLoading(false)
                .setErrorMessage(message)
                .setPlace(null)
                .setDistanceMeters(null)
            );
        }
    }

    private void postState(StateUpdater updater) {
        PlaceDetailsUiState current = getCurrentState();
        PlaceDetailsUiState.Builder builder = PlaceDetailsUiState.builder(current);
        updater.apply(builder);
        PlaceDetailsUiState newState = builder.build();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            state.setValue(newState);
        } else {
            state.postValue(newState);
        }
    }

    private PlaceDetailsUiState getCurrentState() {
        PlaceDetailsUiState value = state.getValue();
        return value != null ? value : PlaceDetailsUiState.initial();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (currentLoadFuture != null) {
            currentLoadFuture.cancel(true);
        }
        executor.shutdownNow();
    }

    private interface StateUpdater {
        void apply(PlaceDetailsUiState.Builder builder);
    }
}
