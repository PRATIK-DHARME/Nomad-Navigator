package com.example.nomadnavigator.ui.details;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.nomadnavigator.R;
import com.example.nomadnavigator.databinding.FragmentPlaceDetailsBinding;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.PlaceDetails;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PlaceDetailsFragment extends Fragment {

    public static final String ARG_PLACE_XID = "place_xid";

    private FragmentPlaceDetailsBinding binding;
    private PlaceDetailsViewModel viewModel;
    private PlaceDetailsImageAdapter galleryAdapter;
    private MapViewController mapViewController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlaceDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PlaceDetailsViewModel.class);
        setupToolbar();
        setupGallery();
        mapViewController = new MapViewController(requireContext(), binding.mapView);
        binding.openInMaps.setVisibility(View.GONE);

        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);

        Bundle args = getArguments();
        if (args != null) {
            String xid = args.getString(ARG_PLACE_XID);
            if (xid != null && !xid.isEmpty()) {
                viewModel.load(xid);
            } else {
                binding.progressBar.setVisibility(View.GONE);
                binding.errorGroup.setVisibility(View.VISIBLE);
                binding.errorMessage.setText(R.string.place_details_missing_id);
            }
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.errorGroup.setVisibility(View.VISIBLE);
            binding.errorMessage.setText(R.string.place_details_missing_id);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapViewController != null) {
            mapViewController.onResume();
        }
    }

    @Override
    public void onPause() {
        if (mapViewController != null) {
            mapViewController.onPause();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (mapViewController != null) {
            mapViewController.onDestroy();
            mapViewController = null;
        }
        binding = null;
        super.onDestroyView();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationIcon(R.drawable.ic_back);
        binding.toolbar.setNavigationOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        binding.toolbar.inflateMenu(R.menu.menu_place_details);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_toggle_saved) {
                viewModel.toggleSaved();
                return true;
            }
            return false;
        });
        binding.toolbar.getMenu().findItem(R.id.action_toggle_saved).setEnabled(false);
    }

    private void setupGallery() {
        galleryAdapter = new PlaceDetailsImageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false);
        binding.galleryRecyclerView.setLayoutManager(layoutManager);
        binding.galleryRecyclerView.setAdapter(galleryAdapter);
    }

    private void renderState(@NonNull PlaceDetailsUiState state) {
        if (binding == null) {
            return;
        }
        binding.progressBar.setVisibility(state.isLoading ? View.VISIBLE : View.GONE);
        boolean hasError = state.errorMessage != null;
        binding.errorGroup.setVisibility(hasError ? View.VISIBLE : View.GONE);
        if (hasError) {
            binding.errorMessage.setText(state.errorMessage);
        }
        boolean showContent = state.place != null && !state.isLoading;
        binding.contentScroll.setVisibility(showContent && !hasError ? View.VISIBLE : View.GONE);

        MenuItem toggleItem = binding.toolbar.getMenu().findItem(R.id.action_toggle_saved);
        if (toggleItem != null) {
            toggleItem.setIcon(state.isSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            toggleItem.setEnabled(state.place != null);
        }

        if (state.place == null) {
            binding.toolbar.setTitle(getString(R.string.place_details_title));
            binding.openInMaps.setVisibility(View.GONE);
            binding.mapLegend.setVisibility(View.GONE);
            binding.locationPrompt.setVisibility(View.GONE);
            binding.galleryRecyclerView.setVisibility(View.GONE);
            if (mapViewController != null) {
                mapViewController.clear();
            }
            return;
        }

        PlaceDetails place = state.place;
        binding.toolbar.setTitle(place.getName());
        binding.placeName.setText(place.getName());

        String address = place.getAddress();
        if (address != null && !address.trim().isEmpty()) {
            binding.placeAddress.setText(address);
            binding.placeAddress.setVisibility(View.VISIBLE);
        } else {
            binding.placeAddress.setVisibility(View.GONE);
        }

        String description = place.getSummary();
        if (description == null || description.trim().isEmpty()) {
            description = place.getDescription();
        }
        if (description != null && !description.trim().isEmpty()) {
            binding.placeDescription.setText(description);
            binding.placeDescription.setVisibility(View.VISIBLE);
        } else {
            binding.placeDescription.setVisibility(View.GONE);
        }

        Double distanceMeters = state.distanceMeters;
        if (distanceMeters != null) {
            binding.distanceText.setText(getString(R.string.place_details_distance, formatDistance(distanceMeters)));
            binding.distanceText.setVisibility(View.VISIBLE);
        } else {
            binding.distanceText.setVisibility(View.GONE);
        }

        List<String> galleryItems = buildGallery(place);
        if (galleryItems.isEmpty()) {
            galleryAdapter.submitList(new ArrayList<>());
            binding.galleryRecyclerView.setVisibility(View.GONE);
        } else {
            binding.galleryRecyclerView.setVisibility(View.VISIBLE);
            galleryAdapter.submitList(galleryItems);
        }

        if (mapViewController != null) {
            mapViewController.render(place, state.userCoordinates);
        }
        binding.mapLegend.setVisibility(View.VISIBLE);
        binding.userLegend.setVisibility(state.userCoordinates != null ? View.VISIBLE : View.GONE);
        binding.locationPrompt.setVisibility(state.userCoordinates == null ? View.VISIBLE : View.GONE);

        binding.openInMaps.setVisibility(View.VISIBLE);
        binding.openInMaps.setOnClickListener(v -> openInMaps(place));
    }

    private List<String> buildGallery(PlaceDetails place) {
        List<String> urls = place.getImageUrls();
        if (urls != null && !urls.isEmpty()) {
            return new ArrayList<>(urls);
        }
        if (place.getPhotoUrl() != null && !place.getPhotoUrl().trim().isEmpty()) {
            return new ArrayList<>(Arrays.asList(place.getPhotoUrl()));
        }
        return new ArrayList<>();
    }

    private void openInMaps(@NonNull PlaceDetails place) {
        Coordinates coordinates = place.getCoordinates();
        if (coordinates == null) {
            return;
        }
        String uri = String.format(Locale.US, "https://www.google.com/maps/dir/?api=1&destination=%f,%f", coordinates.getLatitude(), coordinates.getLongitude());
        Intent mapsIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapsIntent.setPackage("com.google.android.apps.maps");
        Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        Context context = requireContext();
        try {
            if (mapsIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(mapsIntent);
            } else {
                context.startActivity(fallbackIntent);
            }
        } catch (Exception e) {
            Toast.makeText(context, R.string.place_details_open_in_maps_error, Toast.LENGTH_SHORT).show();
        }
    }

    private String formatDistance(double distanceMeters) {
        if (distanceMeters >= 1000d) {
            return String.format(Locale.getDefault(), "%.1f km", distanceMeters / 1000d);
        }
        return String.format(Locale.getDefault(), "%.0f m", distanceMeters);
    }

    private static class MapViewController {

        private static final int MAP_PADDING = 100;

        private final MapView mapView;
        private final Drawable destinationIcon;
        private final Drawable userIcon;
        private MapRenderState lastRenderState;
        private final float pathWidthPx;
        private final int pathColor;
        @Nullable
        private Runnable pendingRender;

        MapViewController(@NonNull Context context, @NonNull MapView mapView) {
            this.mapView = mapView;
            Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
            Configuration.getInstance().setUserAgentValue(context.getPackageName());
            mapView.setTileSource(TileSourceFactory.MAPNIK);
            mapView.setMultiTouchControls(true);
            pathColor = ContextCompat.getColor(context, R.color.destination_marker);
            float density = context.getResources().getDisplayMetrics().density;
            pathWidthPx = 6f * density;
            destinationIcon = createMarkerDrawable(context, ContextCompat.getColor(context, R.color.destination_marker));
            userIcon = createMarkerDrawable(context, ContextCompat.getColor(context, R.color.user_marker));
        }

        void render(@NonNull PlaceDetails place, @Nullable Coordinates userCoordinates) {
            Coordinates placeCoords = place.getCoordinates();
            if (placeCoords == null) {
                return;
            }
            MapRenderState newState = new MapRenderState(placeCoords, userCoordinates);
            if (newState.equals(lastRenderState)) {
                return;
            }
            lastRenderState = newState;
            cancelPendingRender();

            Runnable renderTask = new Runnable() {
                @Override
                public void run() {
                    if (lastRenderState != newState) {
                        return;
                    }

                    GeoPoint placePoint = new GeoPoint(newState.place.getLatitude(), newState.place.getLongitude());
                    mapView.getOverlays().clear();

                    Marker placeMarker = new Marker(mapView);
                    placeMarker.setPosition(placePoint);
                    placeMarker.setTitle(place.getName());
                    placeMarker.setSubDescription("destination");
                    placeMarker.setIcon(destinationIcon);
                    placeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    mapView.getOverlays().add(placeMarker);

                    Coordinates userCoords = newState.user;
                    if (userCoords != null) {
                        GeoPoint userPoint = new GeoPoint(userCoords.getLatitude(), userCoords.getLongitude());
                        Marker userMarker = new Marker(mapView);
                        userMarker.setPosition(userPoint);
                        userMarker.setTitle("You");
                        userMarker.setSubDescription("You");
                        userMarker.setIcon(userIcon);
                        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                        mapView.getOverlays().add(userMarker);

                        Polyline path = new Polyline();
                        path.setPoints(Arrays.asList(userPoint, placePoint));
                        path.getOutlinePaint().setColor(pathColor);
                        path.getOutlinePaint().setStrokeWidth(pathWidthPx);
                        mapView.getOverlays().add(path);

                        BoundingBox boundingBox = BoundingBox.fromGeoPoints(Arrays.asList(userPoint, placePoint));
                        mapView.zoomToBoundingBox(boundingBox, true, MAP_PADDING);
                    } else {
                        mapView.getController().setCenter(placePoint);
                        mapView.getController().setZoom(15.0);
                    }

                    mapView.invalidate();
                    if (pendingRender == this) {
                        pendingRender = null;
                    }
                }
            };
            pendingRender = renderTask;
            mapView.post(renderTask);
        }

        void clear() {
            cancelPendingRender();
            mapView.getOverlays().clear();
            mapView.invalidate();
            lastRenderState = null;
        }

        void onResume() {
            mapView.onResume();
        }

        void onPause() {
            mapView.onPause();
        }

        void onDestroy() {
            cancelPendingRender();
            mapView.onDetach();
        }

        private void cancelPendingRender() {
            if (pendingRender != null) {
                mapView.removeCallbacks(pendingRender);
                pendingRender = null;
            }
        }
    }

    private static class MapRenderState {
        private final Coordinates place;
        private final Coordinates user;

        MapRenderState(Coordinates place, @Nullable Coordinates user) {
            this.place = place;
            this.user = user;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof MapRenderState)) {
                return false;
            }
            MapRenderState other = (MapRenderState) obj;
            return doubleEquals(place.getLatitude(), other.place.getLatitude())
                && doubleEquals(place.getLongitude(), other.place.getLongitude())
                && coordinatesEquals(user, other.user);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(place.getLatitude(), place.getLongitude());
            if (user != null) {
                result = 31 * result + Objects.hash(user.getLatitude(), user.getLongitude());
            }
            return result;
        }

        private boolean coordinatesEquals(@Nullable Coordinates a, @Nullable Coordinates b) {
            if (a == b) {
                return true;
            }
            if (a == null || b == null) {
                return false;
            }
            return doubleEquals(a.getLatitude(), b.getLatitude())
                && doubleEquals(a.getLongitude(), b.getLongitude());
        }

        private boolean doubleEquals(double a, double b) {
            return Math.abs(a - b) < 1e-6;
        }
    }

    private static Drawable createMarkerDrawable(@NonNull Context context, @ColorInt int color) {
        float density = context.getResources().getDisplayMetrics().density;
        int widthPx = (int) (24 * density);
        int heightPx = (int) (32 * density);
        Bitmap bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);

        float circleRadius = 8f * density;
        float circleCx = widthPx / 2f;
        float circleCy = circleRadius + 2f * density;
        canvas.drawCircle(circleCx, circleCy, circleRadius, paint);

        Path path = new Path();
        path.moveTo(circleCx, circleCy + circleRadius);
        path.lineTo(circleCx - circleRadius, heightPx);
        path.lineTo(circleCx + circleRadius, heightPx);
        path.close();
        canvas.drawPath(path, paint);

        return new BitmapDrawable(context.getResources(), bitmap);
    }
}
