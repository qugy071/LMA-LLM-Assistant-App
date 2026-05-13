package com.example.task61d.ui.dashboard;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.LessonTopic;
import com.example.task61d.databinding.ItemLessonCardBinding;

import java.util.ArrayList;
import java.util.List;

public class LessonCardAdapter extends RecyclerView.Adapter<LessonCardAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonSelected(LessonTopic lessonTopic);

        void onLessonSummaryRequested(LessonTopic lessonTopic);
    }

    private final List<LessonTopic> lessonTopics = new ArrayList<>();
    private final OnLessonClickListener listener;
    private String selectedLessonId;

    public LessonCardAdapter(OnLessonClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<LessonTopic> items) {
        lessonTopics.clear();
        lessonTopics.addAll(items);
        notifyDataSetChanged();
    }

    public LessonTopic getFirstLesson() {
        return lessonTopics.isEmpty() ? null : lessonTopics.get(0);
    }

    public void setSelectedLesson(String lessonId) {
        selectedLessonId = lessonId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLessonCardBinding binding = ItemLessonCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new LessonViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        holder.bind(lessonTopics.get(position));
    }

    @Override
    public int getItemCount() {
        return lessonTopics.size();
    }

    class LessonViewHolder extends RecyclerView.ViewHolder {

        private final ItemLessonCardBinding binding;

        LessonViewHolder(ItemLessonCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LessonTopic lessonTopic) {
            binding.lessonTitleText.setText(lessonTopic.getTitle());
            binding.lessonDescriptionText.setText(lessonTopic.getDescription());
            binding.lessonMetaText.setText(binding.getRoot().getContext().getString(
                    com.example.task61d.R.string.lesson_meta,
                    lessonTopic.getDifficulty(),
                    lessonTopic.getEstimatedMinutes()
            ));

            boolean isSelected = lessonTopic.getId().equals(selectedLessonId);
            binding.lessonCard.setStrokeColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.brand_primary : R.color.stroke_light
            ));
            binding.lessonCard.setCardBackgroundColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.surface_blue : R.color.white
            ));
            binding.lessonContentContainer.setBackgroundColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.surface_blue : R.color.white
            ));
            binding.selectionText.setText(isSelected
                    ? binding.getRoot().getContext().getString(R.string.selected_lesson_badge)
                    : binding.getRoot().getContext().getString(R.string.tap_to_select_badge));
            binding.selectionText.setBackgroundResource(isSelected
                    ? R.drawable.bg_status_selected
                    : R.drawable.bg_status_neutral);
            binding.selectionText.setTextColor(ContextCompat.getColor(
                    binding.getRoot().getContext(),
                    isSelected ? R.color.white : R.color.brand_primary
            ));

            binding.getRoot().setOnClickListener(view -> listener.onLessonSelected(lessonTopic));
            binding.summaryActionButton.setOnClickListener(view -> listener.onLessonSummaryRequested(lessonTopic));
        }
    }
}
