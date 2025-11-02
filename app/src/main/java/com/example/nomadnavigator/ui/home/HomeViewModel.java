package com.example.nomadnavigator.ui.home;

import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.example.nomadnavigator.domain.model.CategoryType;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.usecase.GetNearbyPlacesUseCase;
import com.example.nomadnavigator.domain.usecase.GetPlaceDetailsUseCase;
import com.example.nomadnavigator.domain.usecase.ObserveSavedPlacesUseCase;
import com.example.nomadnavigator.domain.usecase.ToggleSavedPlaceUseCase;
import com.example.nomadnavigator.domain.util.Result;
import com.example.nomadnavigator.location.LocationTracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class HomeViewModel extends ViewModel {

    private final LocationTracker locationTracker;
    private final GetNearbyPlacesUseCase getNearbyPlacesUseCase;
    private final GetPlaceDetailsUseCase getPlaceDetailsUseCase;
    private final ToggleSavedPlaceUseCase toggleSavedPlaceUseCase;
    private final ObserveSavedPlacesUseCase observeSavedPlacesUseCase;

    private final MutableLiveData<HomeUiState> state = new MutableLiveData<>(HomeUiState.initial());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final LiveData<List<Place>> savedPlacesLiveData;
    private final Observer<List<Place>> savedPlacesObserver = this::handleSavedPlacesUpdate;

    private Coordinates currentCoordinates;
    private Future<?> loadPlacesFuture;
    private LoadRequest lastLoadRequest;

    @Inject
    public HomeViewModel(
        LocationTracker locationTracker,
        GetNearbyPlacesUseCase getNearbyPlacesUseCase,
        GetPlaceDetailsUseCase getPlaceDetailsUseCase,
        ToggleSavedPlaceUseCase toggleSavedPlaceUseCase,
        ObserveSavedPlacesUseCase observeSavedPlacesUseCase
    ) {
        this.locationTracker = locationTracker;
        this.getNearbyPlacesUseCase = getNearbyPlacesUseCase;
        this.getPlaceDetailsUseCase = getPlaceDetailsUseCase;
        this.toggleSavedPlaceUseCase = toggleSavedPlaceUseCase;
        this.observeSavedPlacesUseCase = observeSavedPlacesUseCase;
        this.savedPlacesLiveData = observeSavedPlacesUseCase.execute();
        this.savedPlacesLiveData.observeForever(savedPlacesObserver);
        refresh();
    }

    public LiveData<HomeUiState> getState() {
        return state;
    }

    public void refresh() {
        postState(builder -> builder
            .setIsLoading(true)
            .setErrorMessage(null)
            .setLocationServicesDisabled(false)
        );
        executor.execute(() -> {
            try {
                if (!locationTracker.isLocationEnabled()) {
                    postState(builder -> builder
                        .setIsLoading(false)
                        .setErrorMessage("Location is turned off. Enable it to discover nearby places.")
                        .setLocationServicesDisabled(true)
                        .setUserCoordinates(null)
                    );
                    return;
                }
                Coordinates coordinates = locationTracker.getCurrentLocation();
                if (coordinates == null) {
                    postState(builder -> builder
                        .setIsLoading(false)
                        .setErrorMessage("Couldn't determine your location.")
                        .setUserCoordinates(null)
                        .setLocationServicesDisabled(false)
                    );
                    return;
                }
                currentCoordinates = coordinates;
                postState(builder -> builder
                    .setUserCoordinates(coordinates)
                    .setLocationServicesDisabled(false)
                    .setHasLocationPermission(true)
                );
                HomeUiState current = getCurrentState();
                loadPlaces(current.currentCategory, current.radiusMeters);
            } catch (SecurityException e) {
                postState(builder -> builder
                    .setIsLoading(false)
                    .setErrorMessage("Location permission is required to show nearby places.")
                    .setHasLocationPermission(false)
                    .setUserCoordinates(null)
                );
            } catch (IllegalStateException apiKeyMissing) {
                postState(builder -> builder
                    .setIsLoading(false)
                    .setErrorMessage(apiKeyMissing.getMessage())
                    .setApiKeyMissing(true)
                    .setUserCoordinates(null)
                );
            } catch (Exception e) {
                postState(builder -> builder
                    .setIsLoading(false)
                    .setErrorMessage(e.getMessage() != null ? e.getMessage() : "Something went wrong")
                    .setUserCoordinates(null)
                );
            }
        });
    }

    public void selectCategory(CategoryType categoryType) {
        HomeUiState current = getCurrentState();
        if (current.currentCategory == categoryType) {
            return;
        }
        postState(builder -> builder.setCurrentCategory(categoryType));
        loadPlaces(categoryType, current.radiusMeters);
    }

    public void updateRadius(int radiusMeters) {
        HomeUiState current = getCurrentState();
        if (current.radiusMeters == radiusMeters) {
            return;
        }
        postState(builder -> builder.setRadiusMeters(radiusMeters));
        loadPlaces(current.currentCategory, radiusMeters);
    }

    public void toggleSaved(String xid) {
        if (xid == null) {
            return;
        }
        executor.execute(() -> {
            Result<PlaceDetails> detailsResult = getPlaceDetailsUseCase.execute(xid);
            if (detailsResult.isSuccess() && detailsResult.getData() != null) {
                toggleSavedPlaceUseCase.execute(detailsResult.getData());
            }
        });
    }

    public void updateSearchQuery(String query) {
        String normalized = query == null ? "" : query.trim();
        HomeUiState current = getCurrentState();
        List<PlaceUiModel> baseList = current.places;
        List<PlaceUiModel> filtered;
        boolean active = !normalized.isEmpty();
        if (!active) {
            filtered = baseList;
        } else {
            filtered = new ArrayList<>();
            for (PlaceUiModel item : baseList) {
                if (containsIgnoreCase(item.getName(), normalized)
                    || containsIgnoreCase(item.getBadge(), normalized)
                    || (item.getDescription() != null && containsIgnoreCase(item.getDescription(), normalized))) {
                    filtered.add(item);
                }
            }
        }
        final List<PlaceUiModel> finalFiltered = Collections.unmodifiableList(filtered);
        postState(builder -> builder
            .setSearchQuery(query)
            .setSearchActive(active)
            .setFilteredPlaces(finalFiltered)
            .setCurrentPage(1)
        );
    }

    public void clearSearch() {
        HomeUiState current = getCurrentState();
        postState(builder -> builder
            .setSearchQuery("")
            .setSearchActive(false)
            .setFilteredPlaces(current.places)
            .setCurrentPage(1)
        );
    }

    public void goToNextPage() {
        HomeUiState current = getCurrentState();
        int totalResults = current.searchActive ? current.filteredPlaces.size() : current.places.size();
        if (totalResults == 0) {
            return;
        }
        int totalPages = totalPages(totalResults, current.pageSize);
        int next = current.currentPage + 1;
        if (next <= totalPages) {
            postState(builder -> builder.setCurrentPage(next));
        }
    }

    public void goToPreviousPage() {
        HomeUiState current = getCurrentState();
        int prev = current.currentPage - 1;
        if (prev >= 1) {
            postState(builder -> builder.setCurrentPage(prev));
        }
    }

    public void goToPage(int page) {
        HomeUiState current = getCurrentState();
        int totalResults = current.searchActive ? current.filteredPlaces.size() : current.places.size();
        if (totalResults == 0) {
            return;
        }
        int totalPages = totalPages(totalResults, current.pageSize);
        int target = Math.max(1, Math.min(page, totalPages));
        if (target != current.currentPage) {
            postState(builder -> builder.setCurrentPage(target));
        }
    }

    public void dismissLocationServicesDisabledPrompt() {
        postState(builder -> builder.setLocationServicesDisabled(false));
    }

    private void loadPlaces(CategoryType categoryType, int radiusMeters) {
        if (currentCoordinates == null) {
            return;
        }
        LoadRequest request = new LoadRequest(categoryType, radiusMeters, currentCoordinates);
        if (loadPlacesFuture != null && !loadPlacesFuture.isDone()) {
            if (lastLoadRequest != null && lastLoadRequest.equals(request)) {
                return;
            }
            loadPlacesFuture.cancel(true);
        }
        lastLoadRequest = request;
        postState(builder -> builder.setIsLoading(true).setErrorMessage(null));
        loadPlacesFuture = executor.submit(() -> {
            Result<List<Place>> result = getNearbyPlacesUseCase.execute(
                request.coordinates,
                request.category,
                request.radius
            );
            if (result.isSuccess() && result.getData() != null) {
                List<PlaceUiModel> uiModels = new ArrayList<>();
                for (Place place : result.getData()) {
                    uiModels.add(PlaceUiModel.fromPlace(place));
                }
                final List<PlaceUiModel> finalList = Collections.unmodifiableList(uiModels);
                HomeUiState snapshot = getCurrentState();
                final boolean searchActive = snapshot.searchActive;
                final String searchQuery = snapshot.searchQuery;
                final List<PlaceUiModel> filteredList = searchActive ? filterExisting(finalList, searchQuery) : finalList;
                postState(builder -> builder
                    .setIsLoading(false)
                    .setPlaces(finalList)
                    .setFilteredPlaces(filteredList)
                    .setErrorMessage(finalList.isEmpty() ? buildNoPlacesMessage(request.radius) : null)
                    .setCurrentPage(1)
                );
            } else {
                Throwable error = result.getError();
                String message = "No places found";
                boolean apiKeyIssue = false;
                if (error != null) {
                    String errorMessage = error.getMessage();
                    if (errorMessage != null && !errorMessage.trim().isEmpty()) {
                        message = errorMessage;
                    }
                    if (error instanceof IllegalStateException && errorMessage != null) {
                        String normalized = errorMessage.toLowerCase(Locale.US);
                        apiKeyIssue = normalized.contains("geoapify") && normalized.contains("api key");
                    }
                }
                final String finalMessage = message;
                final boolean finalApiKeyIssue = apiKeyIssue;
                postState(builder -> builder
                    .setIsLoading(false)
                    .setErrorMessage(finalMessage)
                    .setApiKeyMissing(finalApiKeyIssue)
                );
            }
        });
    }

    private List<PlaceUiModel> filterExisting(List<PlaceUiModel> base, String query) {
        if (query == null || query.trim().isEmpty()) {
            return base;
        }
        String normalized = query.trim();
        List<PlaceUiModel> filtered = new ArrayList<>();
        for (PlaceUiModel item : base) {
            if (containsIgnoreCase(item.getName(), normalized)
                || containsIgnoreCase(item.getBadge(), normalized)
                || (item.getDescription() != null && containsIgnoreCase(item.getDescription(), normalized))) {
                filtered.add(item);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    private String buildNoPlacesMessage(int radius) {
        if (radius >= 1000) {
            double km = radius / 1000.0;
            return String.format("There are no places within %.1f km radius. Please increase the radius and check again.", km);
        }
        return "There are no places within " + radius + " m radius. Please increase the radius and check again.";
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase().contains(query.toLowerCase());
    }

    private HomeUiState getCurrentState() {
        HomeUiState value = state.getValue();
        return value != null ? value : HomeUiState.initial();
    }

    private void postState(StateUpdater updater) {
        HomeUiState current = getCurrentState();
        HomeUiState.Builder builder = HomeUiState.builder(current);
        updater.apply(builder);
        HomeUiState newState = builder.build();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            state.setValue(newState);
        } else {
            state.postValue(newState);
        }
    }

    private void handleSavedPlacesUpdate(List<Place> places) {
        if (places == null) {
            return;
        }
        Set<String> savedIds = new HashSet<>();
        for (Place place : places) {
            savedIds.add(place.getXid());
        }
        postState(builder -> builder.setSavedIds(Collections.unmodifiableSet(savedIds)));
    }

    private int totalPages(int totalResults, int pageSize) {
        return Math.max(1, (totalResults + pageSize - 1) / pageSize);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (savedPlacesLiveData != null) {
            savedPlacesLiveData.removeObserver(savedPlacesObserver);
        }
        if (loadPlacesFuture != null) {
            loadPlacesFuture.cancel(true);
        }
        executor.shutdownNow();
    }

    private interface StateUpdater {
        void apply(HomeUiState.Builder builder);
    }

    private static final class LoadRequest {
        final CategoryType category;
        final int radius;
        final Coordinates coordinates;

        LoadRequest(CategoryType category, int radius, Coordinates coordinates) {
            this.category = category;
            this.radius = radius;
            this.coordinates = coordinates;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof LoadRequest)) return false;
            LoadRequest that = (LoadRequest) o;
            return radius == that.radius
                && category == that.category
                && coordinates != null
                && that.coordinates != null
                && Double.compare(coordinates.getLatitude(), that.coordinates.getLatitude()) == 0
                && Double.compare(coordinates.getLongitude(), that.coordinates.getLongitude()) == 0;
        }

        @Override
        public int hashCode() {
            int result = category.hashCode();
            long temp = Double.doubleToLongBits(coordinates.getLatitude());
            result = 31 * result + (int) (temp ^ (temp >>> 32));
            temp = Double.doubleToLongBits(coordinates.getLongitude());
            result = 31 * result + (int) (temp ^ (temp >>> 32));
            result = 31 * result + radius;
            return result;
        }
    }
}
