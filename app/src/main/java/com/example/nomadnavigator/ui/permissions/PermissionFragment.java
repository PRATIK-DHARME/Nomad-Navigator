package com.example.nomadnavigator.ui.permissions;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.nomadnavigator.R;
import com.example.nomadnavigator.databinding.FragmentPermissionBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PermissionFragment extends Fragment {

    private static final String[] LOCATION_PERMISSIONS = new String[]{
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private FragmentPermissionBinding binding;
    private ActivityResultLauncher<String[]> permissionLauncher;

    public PermissionFragment() {
        super(R.layout.fragment_permission);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentPermissionBinding.bind(view);
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean granted = false;
                for (String permission : LOCATION_PERMISSIONS) {
                    Boolean value = result.get(permission);
                    if (Boolean.TRUE.equals(value)) {
                        granted = true;
                        break;
                    }
                }
                if (granted) {
                    navigateToHome();
                }
            }
        );

        binding.permissionButton.setOnClickListener(v -> {
            if (hasLocationPermission()) {
                navigateToHome();
            } else {
                permissionLauncher.launch(LOCATION_PERMISSIONS);
            }
        });

        if (hasLocationPermission()) {
            // Short circuit if permission already granted.
            binding.permissionButton.post(this::navigateToHome);
        }
    }

    private boolean hasLocationPermission() {
        if (getContext() == null) {
            return false;
        }
        for (String permission : LOCATION_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    private void navigateToHome() {
        if (!isAdded()) {
            return;
        }
        NavController navController = NavHostFragment.findNavController(this);
        if (navController.getCurrentDestination() != null
            && navController.getCurrentDestination().getId() == R.id.permissionFragment) {
            navController.navigate(R.id.action_permissionFragment_to_homeFragment);
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
