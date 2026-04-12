package com.example.task61d.ui.common;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.InterestItem;
import com.example.task61d.databinding.ItemInterestBinding;

import java.util.ArrayList;
import java.util.List;

public class InterestAdapter extends RecyclerView.Adapter<InterestAdapter.InterestViewHolder> {

    public interface OnInterestClickListener {
        void onInterestClicked(int position);
    }

    private final List<InterestItem> items = new ArrayList<>();
    private final OnInterestClickListener listener;

    public InterestAdapter(OnInterestClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<InterestItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InterestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInterestBinding binding = ItemInterestBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new InterestViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InterestViewHolder holder, int position) {
        holder.bind(items.get(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class InterestViewHolder extends RecyclerView.ViewHolder {

        private final ItemInterestBinding binding;

        InterestViewHolder(ItemInterestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(InterestItem item, int position) {
            binding.interestText.setText(item.getTitle());
            binding.interestCard.setCardBackgroundColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    item.isSelected() ? R.color.surface_blue : R.color.white
            ));
            binding.interestCard.setStrokeColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    item.isSelected() ? R.color.brand_primary : R.color.stroke_light
            ));
            binding.getRoot().setOnClickListener(view -> listener.onInterestClicked(position));
        }
    }
}
