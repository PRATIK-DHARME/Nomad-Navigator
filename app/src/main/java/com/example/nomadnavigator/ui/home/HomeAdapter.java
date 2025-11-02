package com.example.nomadnavigator.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nomadnavigator.R;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

class HomeAdapter extends ListAdapter<PlaceUiModel, HomeAdapter.PlaceViewHolder> {

    interface Listener {
        void onPlaceClicked(@NonNull PlaceUiModel place);
        void onToggleSaved(@NonNull PlaceUiModel place);
    }

    private final Listener listener;
    private Set<String> savedIds = Collections.emptySet();

    HomeAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    void updateSavedIds(@Nullable Set<String> savedIds) {
        if (savedIds == null) {
            this.savedIds = Collections.emptySet();
        } else {
            this.savedIds = new HashSet<>(savedIds);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        PlaceUiModel item = getItem(position);
        holder.bind(item, savedIds.contains(item.getXid()), listener);
    }

    static final class PlaceViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameView;
        private final TextView badgeView;
        private final TextView distanceView;
        private final TextView descriptionView;
        private final ImageButton saveButton;

        PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            nameView = itemView.findViewById(R.id.place_name);
            badgeView = itemView.findViewById(R.id.place_badge);
            distanceView = itemView.findViewById(R.id.place_distance);
            descriptionView = itemView.findViewById(R.id.place_description);
            saveButton = itemView.findViewById(R.id.save_button);
        }

        void bind(@NonNull PlaceUiModel item, boolean isSaved, @NonNull Listener listener) {
            nameView.setText(item.getName());

            if (item.getBadge() != null && !item.getBadge().trim().isEmpty()) {
                badgeView.setText(item.getBadge());
                badgeView.setVisibility(View.VISIBLE);
            } else {
                badgeView.setVisibility(View.GONE);
            }

            distanceView.setText(item.getDistanceText());

            if (item.getDescription() != null && !item.getDescription().trim().isEmpty()) {
                descriptionView.setText(item.getDescription());
                descriptionView.setVisibility(View.VISIBLE);
            } else {
                descriptionView.setVisibility(View.GONE);
            }

            saveButton.setImageResource(isSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            saveButton.setContentDescription(saveButton.getContext().getString(isSaved
                ? R.string.home_saved_content_description
                : R.string.home_save_content_description));

            itemView.setOnClickListener(v -> listener.onPlaceClicked(item));
            saveButton.setOnClickListener(v -> listener.onToggleSaved(item));
        }
    }

    private static final DiffUtil.ItemCallback<PlaceUiModel> DIFF_CALLBACK = new DiffUtil.ItemCallback<PlaceUiModel>() {
        @Override
        public boolean areItemsTheSame(@NonNull PlaceUiModel oldItem, @NonNull PlaceUiModel newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull PlaceUiModel oldItem, @NonNull PlaceUiModel newItem) {
            return oldItem.getName().equals(newItem.getName())
                && equalsNullable(oldItem.getDescription(), newItem.getDescription())
                && oldItem.getDistanceText().equals(newItem.getDistanceText())
                && equalsNullable(oldItem.getBadge(), newItem.getBadge());
        }

        private boolean equalsNullable(@Nullable String a, @Nullable String b) {
            if (a == b) {
                return true;
            }
            if (a == null || b == null) {
                return false;
            }
            return a.equals(b);
        }
    };
}
