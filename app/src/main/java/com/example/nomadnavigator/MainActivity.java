package com.example.nomadnavigator;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.PopupMenu;
import androidx.navigation.NavDestination;

import com.example.nomadnavigator.databinding.ActivityMainBinding;
import com.example.nomadnavigator.ui.theme.AppTheme;
import com.example.nomadnavigator.ui.theme.ThemePreferences;
import com.example.nomadnavigator.ui.theme.ThemeUtils;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppBarConfiguration appBarConfiguration;
    private NavController navController;
    private Menu toolbarMenu;
    private ThemePreferences themePreferences;
    private AppTheme currentTheme;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        themePreferences = new ThemePreferences(this);
        currentTheme = themePreferences.getAppTheme();
        ThemeUtils.applyTheme(currentTheme);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupNavigation();
    }

    private void setupNavigation() {
        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(binding.navHostFragment.getId());
        if (navHostFragment == null) {
            throw new IllegalStateException("NavHostFragment not found");
        }
        navController = navHostFragment.getNavController();
        appBarConfiguration = new AppBarConfiguration.Builder(R.id.homeFragment, R.id.permissionFragment).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            boolean showToolbar = shouldShowToolbar(destination);
            binding.toolbar.setVisibility(showToolbar ? View.VISIBLE : View.GONE);
            updateToolbarTitle(destination);
            updateMenuForDestination(destination);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(binding.navHostFragment.getId());
        NavController navController = navHostFragment != null ? navHostFragment.getNavController() : null;
        return navController != null && NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
        toolbarMenu = menu;
        setupThemeMenu(menu);
        updateMenuForDestination(navController != null ? navController.getCurrentDestination() : null);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_saved) {
            if (navController != null && navController.getCurrentDestination() != null
                && navController.getCurrentDestination().getId() == R.id.homeFragment) {
                navController.navigate(R.id.action_homeFragment_to_savedPlacesFragment);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean shouldShowToolbar(@NonNull NavDestination destination) {
        int id = destination.getId();
        return id == R.id.homeFragment || id == R.id.savedPlacesFragment;
    }

    private void setupThemeMenu(@NonNull Menu menu) {
        MenuItem themeItem = menu.findItem(R.id.action_theme);
        if (themeItem == null) {
            return;
        }
        View actionView = themeItem.getActionView();
        if (actionView instanceof ImageButton) {
            ImageButton button = (ImageButton) actionView;
            button.setOnClickListener(this::showThemeMenu);
            updateThemeButtonState(button);
        } else if (actionView != null) {
            actionView.setOnClickListener(this::showThemeMenu);
        }
    }

    private void showThemeMenu(@NonNull View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenu().add(0, AppTheme.SYSTEM.ordinal(), 0, getString(R.string.theme_system));
        popupMenu.getMenu().add(0, AppTheme.LIGHT.ordinal(), 1, getString(R.string.theme_light));
        popupMenu.getMenu().add(0, AppTheme.DARK.ordinal(), 2, getString(R.string.theme_dark));
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            AppTheme selected;
            try {
                selected = AppTheme.values()[menuItem.getItemId()];
            } catch (ArrayIndexOutOfBoundsException ex) {
                return false;
            }
            if (selected != currentTheme) {
                currentTheme = selected;
                themePreferences.setAppTheme(selected);
                ThemeUtils.applyTheme(selected);
                updateThemeButtonState(findThemeButton());
            }
            return true;
        });
        popupMenu.show();
    }

    private void updateToolbarTitle(@Nullable NavDestination destination) {
        if (destination == null) {
            return;
        }
        int destinationId = destination.getId();
        if (destinationId == R.id.homeFragment) {
            binding.toolbar.setTitle(R.string.app_name);
        } else if (destinationId == R.id.savedPlacesFragment) {
            binding.toolbar.setTitle(R.string.saved_title);
        } else if (destinationId == R.id.permissionFragment) {
            binding.toolbar.setTitle(R.string.app_name);
        }
    }

    private void updateMenuForDestination(@Nullable NavDestination destination) {
        if (toolbarMenu == null) {
            return;
        }
        boolean showHomeActions = destination != null && destination.getId() == R.id.homeFragment;
        MenuItem savedItem = toolbarMenu.findItem(R.id.action_saved);
        MenuItem themeItem = toolbarMenu.findItem(R.id.action_theme);
        if (savedItem != null) {
            savedItem.setVisible(showHomeActions);
        }
        if (themeItem != null) {
            themeItem.setVisible(showHomeActions);
            if (showHomeActions) {
                updateThemeButtonState(findThemeButton());
            }
        }
    }

    @Nullable
    private ImageButton findThemeButton() {
        if (toolbarMenu == null) {
            return null;
        }
        MenuItem themeItem = toolbarMenu.findItem(R.id.action_theme);
        if (themeItem == null) {
            return null;
        }
        View actionView = themeItem.getActionView();
        if (actionView instanceof ImageButton) {
            return (ImageButton) actionView;
        }
        return null;
    }

    private void updateThemeButtonState(@Nullable ImageButton button) {
        if (button == null) {
            return;
        }
        button.setContentDescription(getString(R.string.menu_theme) + ": " + currentTheme.getLabel());
    }
}
