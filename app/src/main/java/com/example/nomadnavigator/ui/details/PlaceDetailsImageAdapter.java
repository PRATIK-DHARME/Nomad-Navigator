package com.example.nomadnavigator.ui.details;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.nomadnavigator.R;

import java.util.ArrayList;
import java.util.List;

class PlaceDetailsImageAdapter extends RecyclerView.Adapter<PlaceDetailsImageAdapter.ImageViewHolder> {

    private final List<String> items = new ArrayList<>();

    void submitList(@Nullable List<String> urls) {
        items.clear();
        if (urls != null && !urls.isEmpty()) {
            items.addAll(urls);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_place_details_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ImageViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;

        ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            this.imageView = itemView.findViewById(R.id.image_view);
        }

        void bind(String url) {
            Glide.with(imageView.getContext())
                .load(url)
                .centerCrop()
                .into(imageView);
        }
    }
}
