package com.example.task61d.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.databinding.ItemLearningHistoryRecordBinding;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class LearningHistoryAdapter extends RecyclerView.Adapter<LearningHistoryAdapter.HistoryViewHolder> {

    private final List<HistoryItem> historyItems = new ArrayList<>();
    private final Set<String> expandedItemKeys = new HashSet<>();

    public void submitList(List<HistoryItem> items) {
        historyItems.clear();
        if (items != null) {
            historyItems.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLearningHistoryRecordBinding binding = ItemLearningHistoryRecordBinding.inflate(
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

    class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemLearningHistoryRecordBinding binding;

        HistoryViewHolder(ItemLearningHistoryRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HistoryItem item) {
            String itemKey = getItemKey(item);
            boolean expanded = expandedItemKeys.contains(itemKey);

            renderStatus(item);
            binding.categoryText.setText(hasText(item.getCategory()) ? item.getCategory() : item.getBadgeText());
            binding.questionText.setText(item.getTitle());
            binding.createdAtText.setText(itemView.getContext().getString(
                    R.string.history_created_at,
                    formatCreatedAt(item.getCreatedAt())
            ));
            binding.expandedContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
            setTextOrHide(binding.llmAnswerText, R.string.history_llm_answer, item.getLlmAnswer());
            setTextOrHide(binding.answerText, R.string.history_answer, item.getAnswer());
            setTextOrHide(binding.selectedAnswerText, R.string.history_selected_answer, item.getSelectedAnswer());
            setTextOrHide(binding.correctAnswerText, R.string.history_correct_answer, item.getCorrectAnswer());

            binding.getRoot().setOnClickListener(v -> {
                if (expandedItemKeys.contains(itemKey)) {
                    expandedItemKeys.remove(itemKey);
                } else {
                    expandedItemKeys.add(itemKey);
                }
                notifyItemChanged(getBindingAdapterPosition());
            });
        }

        private void renderStatus(HistoryItem item) {
            if (Boolean.TRUE.equals(item.getIsCorrect())) {
                binding.statusBadgeText.setText(R.string.history_status_correct);
                binding.statusBadgeText.setBackgroundResource(R.drawable.bg_status_correct);
                binding.statusBadgeText.setTextColor(itemView.getContext().getColor(R.color.white));
            } else if (Boolean.FALSE.equals(item.getIsCorrect())) {
                binding.statusBadgeText.setText(R.string.history_status_review);
                binding.statusBadgeText.setBackgroundResource(R.drawable.bg_status_error);
                binding.statusBadgeText.setTextColor(itemView.getContext().getColor(R.color.white));
            } else {
                binding.statusBadgeText.setText(R.string.history_status_general);
                binding.statusBadgeText.setBackgroundResource(R.drawable.bg_status_neutral);
                binding.statusBadgeText.setTextColor(itemView.getContext().getColor(R.color.brand_primary));
            }
        }

        private void setTextOrHide(android.widget.TextView textView, int labelResId, String value) {
            if (hasText(value)) {
                textView.setVisibility(View.VISIBLE);
                textView.setText(itemView.getContext().getString(labelResId, value));
            } else {
                textView.setVisibility(View.GONE);
            }
        }

        private String getItemKey(HistoryItem item) {
            if (hasText(item.getId())) {
                return item.getId();
            }
            return item.getTitle() + item.getCreatedAt();
        }
    }

    private String formatCreatedAt(String createdAt) {
        if (!hasText(createdAt)) {
            return "-";
        }

        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = parser.parse(createdAt);
            if (date == null) {
                return createdAt;
            }
            SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault());
            return formatter.format(date);
        } catch (ParseException ignored) {
            return createdAt;
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

