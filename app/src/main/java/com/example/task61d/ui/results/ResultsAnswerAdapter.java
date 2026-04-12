package com.example.task61d.ui.results;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.AnswerOption;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.databinding.ItemResultAnswerBinding;

import java.util.ArrayList;
import java.util.List;

public class ResultsAnswerAdapter extends RecyclerView.Adapter<ResultsAnswerAdapter.ResultViewHolder> {

    public interface OnExplainClickListener {
        void onExplainClicked(QuestionResult result);
    }

    private final List<QuestionResult> results = new ArrayList<>();
    private final OnExplainClickListener listener;

    public ResultsAnswerAdapter(OnExplainClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<QuestionResult> items) {
        results.clear();
        results.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemResultAnswerBinding binding = ItemResultAnswerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ResultViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        holder.bind(results.get(position), position);
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    class ResultViewHolder extends RecyclerView.ViewHolder {

        private final ItemResultAnswerBinding binding;

        ResultViewHolder(ItemResultAnswerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(QuestionResult result, int position) {
            binding.resultQuestionNumberText.setText("Question " + (position + 1));
            binding.resultPromptText.setText(result.getQuestion().getPrompt());
            binding.resultStatusText.setText(result.isCorrect()
                    ? binding.getRoot().getContext().getString(R.string.correct_label)
                    : binding.getRoot().getContext().getString(R.string.incorrect_label));
            binding.resultStatusText.setBackgroundResource(result.isCorrect()
                    ? R.drawable.bg_status_correct
                    : R.drawable.bg_status_error);

            binding.selectedAnswerText.setText(binding.getRoot().getContext().getString(
                    R.string.selected_answer_label, resolveAnswerText(result.getQuestion().getOptions(), result.getSelectedOptionId())
            ));
            binding.correctAnswerText.setText(binding.getRoot().getContext().getString(
                    R.string.correct_answer_label, resolveAnswerText(result.getQuestion().getOptions(), result.getQuestion().getCorrectOptionId())
            ));
            binding.resultCard.setStrokeColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    result.isCorrect() ? R.color.success_green : R.color.error_red
            ));
            binding.explainButton.setVisibility(result.isCorrect() ? android.view.View.GONE : android.view.View.VISIBLE);
            binding.explainButton.setOnClickListener(view -> listener.onExplainClicked(result));
        }

        private String resolveAnswerText(List<AnswerOption> options, String answerId) {
            if (answerId == null) {
                return "No answer selected";
            }
            for (AnswerOption option : options) {
                if (option.getId().equals(answerId)) {
                    return option.getText();
                }
            }
            return "No answer selected";
        }
    }
}
