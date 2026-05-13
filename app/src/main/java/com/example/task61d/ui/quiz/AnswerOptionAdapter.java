package com.example.task61d.ui.quiz;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.AnswerOption;
import com.example.task61d.databinding.ItemAnswerOptionBinding;

import java.util.ArrayList;
import java.util.List;

public class AnswerOptionAdapter extends RecyclerView.Adapter<AnswerOptionAdapter.OptionViewHolder> {

    public interface OnOptionSelectedListener {
        void onOptionSelected(AnswerOption option);
    }

    private final List<AnswerOption> options = new ArrayList<>();
    private final OnOptionSelectedListener listener;
    private String selectedOptionId;

    public AnswerOptionAdapter(OnOptionSelectedListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AnswerOption> answerOptions, String selectedOptionId) {
        options.clear();
        options.addAll(answerOptions);
        this.selectedOptionId = selectedOptionId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAnswerOptionBinding binding = ItemAnswerOptionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new OptionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OptionViewHolder holder, int position) {
        holder.bind(options.get(position), position);
    }

    @Override
    public int getItemCount() {
        return options.size();
    }

    class OptionViewHolder extends RecyclerView.ViewHolder {

        private final ItemAnswerOptionBinding binding;

        OptionViewHolder(ItemAnswerOptionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(AnswerOption option, int position) {
            boolean isSelected = option.getId().equals(selectedOptionId);
            binding.optionLabelText.setText(String.valueOf((char) ('A' + position)));
            binding.optionBodyText.setText(option.getText());
            binding.optionCard.setCardBackgroundColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.surface_blue : R.color.white
            ));
            binding.optionCard.setStrokeColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.brand_primary : R.color.stroke_light
            ));
            binding.getRoot().setOnClickListener(view -> listener.onOptionSelected(option));
        }
    }
}
