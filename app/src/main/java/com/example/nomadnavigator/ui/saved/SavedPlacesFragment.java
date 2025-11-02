package com.example.nomadnavigator.ui.saved;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.nomadnavigator.R;
import com.example.nomadnavigator.databinding.FragmentSavedPlacesBinding;
import com.example.nomadnavigator.ui.home.PlaceUiModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SavedPlacesFragment extends Fragment implements SavedPlacesAdapter.Listener {

    private FragmentSavedPlacesBinding binding;
    private SavedPlacesViewModel viewModel;
    private SavedPlacesAdapter adapter;

    public SavedPlacesFragment() {
        super(R.layout.fragment_saved_places);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentSavedPlacesBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(SavedPlacesViewModel.class);
        adapter = new SavedPlacesAdapter(this);
        binding.savedRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.savedRecyclerView.setAdapter(adapter);
        render(viewModel.getState().getValue());
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(@Nullable SavedPlacesUiState state) {
        if (binding == null) {
            return;
        }
        SavedPlacesUiState current = state != null ? state : SavedPlacesUiState.initial();
        binding.savedProgress.setVisibility(current.isLoading ? View.VISIBLE : View.GONE);
        boolean isEmpty = !current.isLoading && (current.places == null || current.places.isEmpty());
        binding.savedEmptyMessage.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.savedRecyclerView.setVisibility(isEmpty || current.isLoading ? View.GONE : View.VISIBLE);
        if (!current.isLoading) {
            adapter.submitList(current.places);
        }
    }

    @Override
    public void onPlaceSelected(@NonNull PlaceUiModel place) {
        if (place.getXid() == null || place.getXid().isEmpty()) {
            return;
        }
        Bundle args = new Bundle();
        args.putString("place_xid", place.getXid());
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_savedPlacesFragment_to_placeDetailsFragment, args);
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.savedRecyclerView.setAdapter(null);
        }
        binding = null;
        super.onDestroyView();
    }
}
