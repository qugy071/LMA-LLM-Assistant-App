package com.example.task61d.ui.common;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.databinding.ItemHistoryCardBinding;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final List<HistoryItem> historyItems = new ArrayList<>();

    public void submitList(List<HistoryItem> items) {
        historyItems.clear();
        historyItems.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryCardBinding binding = ItemHistoryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(historyItems.get(position));
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemHistoryCardBinding binding;

        HistoryViewHolder(ItemHistoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HistoryItem item) {
            binding.historyTitleText.setText(item.getTitle());
            binding.historyDetailText.setText(item.getDetail());
            binding.historyBadgeText.setText(item.getBadgeText());
        }
    }
}
