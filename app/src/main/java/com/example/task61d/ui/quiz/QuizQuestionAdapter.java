package com.example.task61d.ui.quiz;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.databinding.ItemQuizQuestionBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizQuestionAdapter extends RecyclerView.Adapter<QuizQuestionAdapter.QuestionViewHolder> {

    public interface OnAnswerSelectedListener {
        void onAnswerSelected(String questionId, String answerId);

        void onQuestionSelected(String questionId);
    }

    private final List<QuizQuestion> questions = new ArrayList<>();
    private final Map<String, String> selectedAnswers = new HashMap<>();
    private final OnAnswerSelectedListener listener;
    private String activeQuestionId;

    public QuizQuestionAdapter(OnAnswerSelectedListener listener) {
        this.listener = listener;
    }

    public void submitList(List<QuizQuestion> items) {
        questions.clear();
        questions.addAll(items);
        notifyDataSetChanged();
    }

    public void setActiveQuestion(String questionId) {
        activeQuestionId = questionId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizQuestionBinding binding = ItemQuizQuestionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new QuestionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        holder.bind(questions.get(position), position);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    class QuestionViewHolder extends RecyclerView.ViewHolder {

        private final ItemQuizQuestionBinding binding;
        private final AnswerOptionAdapter answerOptionAdapter;

        QuestionViewHolder(ItemQuizQuestionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            answerOptionAdapter = new AnswerOptionAdapter(option -> {
                QuizQuestion question = questions.get(getBindingAdapterPosition());
                selectedAnswers.put(question.getId(), option.getId());
                listener.onAnswerSelected(question.getId(), option.getId());
                notifyItemChanged(getBindingAdapterPosition());
            });
            binding.optionsRecyclerView.setLayoutManager(new LinearLayoutManager(binding.getRoot().getContext()));
            binding.optionsRecyclerView.setAdapter(answerOptionAdapter);
        }

        void bind(QuizQuestion question, int position) {
            binding.questionNumberText.setText("Question " + (position + 1));
            binding.questionTopicText.setText(question.getTopic());
            binding.questionPromptText.setText(question.getPrompt());
            boolean isActive = question.getId().equals(activeQuestionId);
            binding.questionCard.setStrokeColor(binding.getRoot().getContext().getColor(
                    isActive ? com.example.task61d.R.color.brand_primary : com.example.task61d.R.color.stroke_light
            ));
            binding.questionContainer.setBackgroundColor(binding.getRoot().getContext().getColor(
                    isActive ? com.example.task61d.R.color.surface_blue : com.example.task61d.R.color.white
            ));
            answerOptionAdapter.submitList(question.getOptions(), selectedAnswers.get(question.getId()));
            binding.getRoot().setOnClickListener(view -> listener.onQuestionSelected(question.getId()));
        }
    }
}
