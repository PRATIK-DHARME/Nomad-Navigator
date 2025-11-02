package com.example.nomadnavigator.ui.home;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.nomadnavigator.R;
import com.example.nomadnavigator.databinding.FragmentHomeBinding;
import com.example.nomadnavigator.domain.model.CategoryType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HomeFragment extends Fragment implements HomeAdapter.Listener {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private HomeAdapter adapter;
    private final Map<Integer, CategoryType> chipToCategory = new HashMap<>();
    private boolean updatingSearch;
    private boolean updatingSlider;
    @Nullable
    private Integer pendingSliderRadius;

    private final ActivityResultLauncher<String[]> permissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            boolean granted = Boolean.TRUE.equals(result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false))
                || Boolean.TRUE.equals(result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false));
            if (granted) {
                viewModel.refresh();
            }
        });

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentHomeBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        setupRecyclerView();
        setupSearch();
        setupCategories();
        setupSlider();
        setupSwipeRefresh();
        setupPagination();
        setupRetry();
        ensureLocationPermission();
        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding.placeRecyclerView.setAdapter(null);
        }
        binding = null;
    }

    private void setupRecyclerView() {
        adapter = new HomeAdapter(this);
        binding.placeRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.placeRecyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updatingSearch) {
                    return;
                }
                viewModel.updateSearchQuery(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupCategories() {
        binding.categoryGroup.removeAllViews();
        binding.categoryGroup.setSingleSelection(true);
        binding.categoryGroup.setSelectionRequired(true);
        for (CategoryType category : CategoryType.defaultCategories()) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
            chip.setCheckable(true);
            chip.setText(String.format(Locale.getDefault(), "%s %s", category.getIcon(), category.getDisplayName()));
            chip.setTag(category);
            int id = View.generateViewId();
            chip.setId(id);
            chipToCategory.put(id, category);
            binding.categoryGroup.addView(chip);
        }
        binding.categoryGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            Integer id = checkedIds.get(0);
            CategoryType category = chipToCategory.get(id);
            if (category != null) {
                viewModel.selectCategory(category);
            }
        });
    }

    private void setupSlider() {
        binding.radiusSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                int radius = Math.round(value);
                binding.radiusValue.setText(formatDistance(radius));
            }
        });
        binding.radiusSlider.addOnSliderTouchListener(new com.google.android.material.slider.Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull com.google.android.material.slider.Slider slider) {
                updatingSlider = true;
                pendingSliderRadius = null;
            }

            @Override
            public void onStopTrackingTouch(@NonNull com.google.android.material.slider.Slider slider) {
                int radius = Math.round(slider.getValue());
                pendingSliderRadius = radius;
                viewModel.updateRadius(radius);
                HomeUiState currentState = viewModel.getState().getValue();
                if (currentState != null && currentState.radiusMeters == radius) {
                    updatingSlider = false;
                    pendingSliderRadius = null;
                }
            }
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(viewModel::refresh);
    }

    private void setupPagination() {
        binding.prevPageButton.setOnClickListener(v -> viewModel.goToPreviousPage());
        binding.nextPageButton.setOnClickListener(v -> viewModel.goToNextPage());
    }

    private void setupRetry() {
        binding.retryButton.setOnClickListener(v -> viewModel.refresh());
    }

    private void renderState(@NonNull HomeUiState state) {
        if (binding == null) {
            return;
        }

        adapter.updateSavedIds(state.savedIds);

        List<PlaceUiModel> displayList = state.searchActive ? state.filteredPlaces : state.places;
        int pageSize = Math.max(1, state.pageSize);
        int totalResults = displayList != null ? displayList.size() : 0;
        int totalPages = Math.max(1, (totalResults + pageSize - 1) / pageSize);
        int currentPage = Math.min(Math.max(1, state.currentPage), totalPages);
        int startIndex = Math.min((currentPage - 1) * pageSize, Math.max(0, totalResults));
        int endIndex = Math.min(startIndex + pageSize, totalResults);
        List<PlaceUiModel> pageItems = new ArrayList<>();
        if (displayList != null && !displayList.isEmpty()) {
            pageItems.addAll(displayList.subList(startIndex, endIndex));
        }
        adapter.submitList(pageItems);

        if (state.isLoading && !pageItems.isEmpty()) {
            binding.swipeRefresh.setRefreshing(true);
        } else {
            binding.swipeRefresh.setRefreshing(false);
        }
        binding.progressBar.setVisibility(state.isLoading && pageItems.isEmpty() ? View.VISIBLE : View.GONE);

        String errorMessage = state.errorMessage;
        if (state.apiKeyMissing) {
            errorMessage = getString(R.string.home_api_key_missing);
        }
        boolean showError = errorMessage != null && !errorMessage.isEmpty();
        binding.errorGroup.setVisibility(showError ? View.VISIBLE : View.GONE);
        if (showError) {
            binding.errorMessage.setText(errorMessage);
        }

        boolean showEmpty = !state.isLoading && !showError && pageItems.isEmpty();
        binding.emptyMessage.setVisibility(showEmpty ? View.VISIBLE : View.GONE);

        binding.paginationGroup.setVisibility(totalPages > 1 ? View.VISIBLE : View.GONE);
        binding.pageIndicator.setText(getString(R.string.home_page_indicator, currentPage, totalPages));
        binding.prevPageButton.setEnabled(currentPage > 1);
        binding.nextPageButton.setEnabled(currentPage < totalPages);

        if (!updatingSearch) {
            updatingSearch = true;
            String query = state.searchQuery != null ? state.searchQuery : "";
            if (!query.equals(binding.searchInput.getText() != null ? binding.searchInput.getText().toString() : "")) {
                binding.searchInput.setText(query);
                binding.searchInput.setSelection(query.length());
            }
            updatingSearch = false;
        }

        for (Map.Entry<Integer, CategoryType> entry : chipToCategory.entrySet()) {
            if (entry.getValue() == state.currentCategory) {
                if (binding.categoryGroup.getCheckedChipId() != entry.getKey()) {
                    binding.categoryGroup.check(entry.getKey());
                }
                break;
            }
        }

        if (!updatingSlider && !binding.radiusSlider.isPressed()) {
            float sliderValue = binding.radiusSlider.getValue();
            if (Math.abs(sliderValue - state.radiusMeters) > 1f) {
                binding.radiusSlider.setValue(state.radiusMeters);
            }
        }
        binding.radiusValue.setText(formatDistance(state.radiusMeters));

        if (pendingSliderRadius != null && Math.abs(state.radiusMeters - pendingSliderRadius) <= 1) {
            updatingSlider = false;
            pendingSliderRadius = null;
        }

        updateLocationCard(state);
    }

    private void updateLocationCard(@NonNull HomeUiState state) {
        boolean needsPermission = !state.hasLocationPermission;
        boolean servicesDisabled = state.locationServicesDisabled;
        if (needsPermission) {
            binding.locationPermissionCard.setVisibility(View.VISIBLE);
            binding.locationPermissionMessage.setText(R.string.home_location_permission_missing);
            binding.requestPermissionButton.setText(R.string.home_request_permission);
            binding.requestPermissionButton.setOnClickListener(v -> permissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }));
        } else if (servicesDisabled) {
            binding.locationPermissionCard.setVisibility(View.VISIBLE);
            binding.locationPermissionMessage.setText(R.string.home_location_disabled);
            binding.requestPermissionButton.setText(R.string.home_open_settings);
            binding.requestPermissionButton.setOnClickListener(v -> {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
            });
        } else {
            binding.locationPermissionCard.setVisibility(View.GONE);
        }
    }

    private String formatDistance(int meters) {
        if (meters >= 1000) {
            return String.format(Locale.getDefault(), "%.1f km", meters / 1000f);
        }
        return String.format(Locale.getDefault(), "%d m", meters);
    }

    @Override
    public void onPlaceClicked(@NonNull PlaceUiModel place) {
        if (place.getXid() == null || place.getXid().isEmpty()) {
            return;
        }
        Bundle args = new Bundle();
        args.putString("place_xid", place.getXid());
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_homeFragment_to_placeDetailsFragment, args);
    }

    @Override
    public void onToggleSaved(@NonNull PlaceUiModel place) {
        if (place.getXid() != null) {
            viewModel.toggleSaved(place.getXid());
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void ensureLocationPermission() {
        if (!hasLocationPermission()) {
            permissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }
}
