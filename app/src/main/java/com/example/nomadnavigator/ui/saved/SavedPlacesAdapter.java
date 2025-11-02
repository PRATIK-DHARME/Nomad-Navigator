package com.example.nomadnavigator.ui.saved;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nomadnavigator.R;
import com.example.nomadnavigator.ui.home.PlaceUiModel;

class SavedPlacesAdapter extends ListAdapter<PlaceUiModel, SavedPlacesAdapter.SavedViewHolder> {

    interface Listener {
        void onPlaceSelected(@NonNull PlaceUiModel place);
    }

    private final Listener listener;

    SavedPlacesAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SavedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved_place, parent, false);
        return new SavedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedViewHolder holder, int position) {
        PlaceUiModel item = getItem(position);
        holder.bind(item, listener);
    }

    static final class SavedViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameView;
        private final TextView badgeView;
        private final TextView distanceView;
        private final TextView descriptionView;

        SavedViewHolder(@NonNull View itemView) {
            super(itemView);
            nameView = itemView.findViewById(R.id.saved_place_name);
            badgeView = itemView.findViewById(R.id.saved_place_badge);
            distanceView = itemView.findViewById(R.id.saved_place_distance);
            descriptionView = itemView.findViewById(R.id.saved_place_description);
        }

        void bind(@NonNull PlaceUiModel item, @NonNull Listener listener) {
            nameView.setText(item.getName());
            distanceView.setText(item.getDistanceText());

            if (item.getBadge() != null && !item.getBadge().trim().isEmpty()) {
                badgeView.setText(item.getBadge());
                badgeView.setVisibility(View.VISIBLE);
            } else {
                badgeView.setVisibility(View.GONE);
            }

            if (item.getDescription() != null && !item.getDescription().trim().isEmpty()) {
                descriptionView.setText(item.getDescription());
                descriptionView.setVisibility(View.VISIBLE);
            } else {
                descriptionView.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onPlaceSelected(item));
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
                && oldItem.getDistanceText().equals(newItem.getDistanceText())
                && equalsNullable(oldItem.getBadge(), newItem.getBadge())
                && equalsNullable(oldItem.getDescription(), newItem.getDescription());
        }

        private boolean equalsNullable(String a, String b) {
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
