package com.example.task61d.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.task61d.R;
import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.LessonTopic;
import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.databinding.FragmentDashboardBinding;
import com.example.task61d.ui.auth.InterestsFragment;
import com.example.task61d.ui.common.HistoryAdapter;
import com.example.task61d.ui.viewmodel.DashboardViewModel;
import com.example.task61d.util.Resource;

import java.util.List;

public class DashboardFragment extends androidx.fragment.app.Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private LessonCardAdapter lessonCardAdapter;
    private HistoryAdapter historyAdapter;
    private LessonTopic selectedLesson;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        setupLists();
        setupActions();
        observeViewModel();
        viewModel.loadDashboard();
    }

    private void setupLists() {
        lessonCardAdapter = new LessonCardAdapter(new LessonCardAdapter.OnLessonClickListener() {
            @Override
            public void onLessonSelected(LessonTopic lessonTopic) {
                selectedLesson = lessonTopic;
                lessonCardAdapter.setSelectedLesson(lessonTopic.getId());
                binding.selectedLessonText.setText(getString(R.string.current_selected_lesson, lessonTopic.getTitle()));
            }

            @Override
            public void onLessonSummaryRequested(LessonTopic lessonTopic) {
                selectedLesson = lessonTopic;
                lessonCardAdapter.setSelectedLesson(lessonTopic.getId());
                binding.selectedLessonText.setText(getString(R.string.current_selected_lesson, lessonTopic.getTitle()));
                viewModel.summarizeLesson(lessonTopic);
            }
        });
        binding.lessonsRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.lessonsRecyclerView.setAdapter(lessonCardAdapter);

        historyAdapter = new HistoryAdapter();
        binding.historyRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.historyRecyclerView.setAdapter(historyAdapter);
    }

    private void setupActions() {
        binding.startQuizButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_dashboardFragment_to_quizFragment));

        binding.summarizeLessonButton.setOnClickListener(v -> {
            LessonTopic lesson = selectedLesson != null ? selectedLesson : lessonCardAdapter.getFirstLesson();
            if (lesson != null) {
                viewModel.summarizeLesson(lesson);
            }
        });

        binding.studyPlanButton.setOnClickListener(v -> viewModel.generateStudyPlan());
        binding.editInterestsButton.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putBoolean(InterestsFragment.ARG_REFRESH_DASHBOARD, true);
            NavHostFragment.findNavController(this).navigate(R.id.action_dashboardFragment_to_interestsFragment, bundle);
        });
        binding.profileButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_dashboardFragment_to_profileFragment));
        binding.historyPageButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_dashboardFragment_to_historyFragment));
        binding.upgradeButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_dashboardFragment_to_upgradeFragment));
        binding.llmPanel.retryButton.setOnClickListener(v -> viewModel.retryLastRequest());
    }

    private void observeViewModel() {
        viewModel.getStudent().observe(getViewLifecycleOwner(), this::renderStudent);
        viewModel.getLessons().observe(getViewLifecycleOwner(), lessons -> {
            lessonCardAdapter.submitList(lessons);
            if (!lessons.isEmpty()) {
                selectedLesson = lessons.get(0);
                lessonCardAdapter.setSelectedLesson(selectedLesson.getId());
                binding.selectedLessonText.setText(getString(R.string.current_selected_lesson, selectedLesson.getTitle()));
            }
        });
        viewModel.getHistoryItems().observe(getViewLifecycleOwner(), historyAdapter::submitList);
        viewModel.getLlmState().observe(getViewLifecycleOwner(), this::renderLlmState);
    }

    private void renderStudent(StudentProfile studentProfile) {
        if (studentProfile == null) {
            return;
        }
        binding.greetingText.setText("Hi, " + studentProfile.getUsername() + "!");
        binding.selectedInterestsText.setText(studentProfile.getSelectedInterests().isEmpty()
                ? "No interests selected yet"
                : joinItems(studentProfile.getSelectedInterests()));
    }

    private String joinItems(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            builder.append(items.get(i));
            if (i < items.size() - 1) {
                builder.append(", ");
            }
        }
        return builder.toString();
    }

    private void renderLlmState(Resource<LlmResult> resource) {
        if (resource == null) {
            return;
        }
        binding.llmPanel.promptContainer.setVisibility(View.GONE);
        binding.llmPanel.responseContainer.setVisibility(View.GONE);
        binding.llmPanel.errorContainer.setVisibility(View.GONE);
        binding.llmPanel.loadingContainer.setVisibility(View.GONE);

        if (resource.getStatus() == Resource.Status.LOADING) {
            binding.llmPanel.loadingContainer.setVisibility(View.VISIBLE);
            return;
        }

        if (resource.getStatus() == Resource.Status.ERROR) {
            binding.llmPanel.errorContainer.setVisibility(View.VISIBLE);
            binding.llmPanel.errorText.setText(resource.getMessage());
            return;
        }

        if (resource.getStatus() == Resource.Status.SUCCESS && resource.getData() != null) {
            binding.llmPanel.promptContainer.setVisibility(View.VISIBLE);
            binding.llmPanel.responseContainer.setVisibility(View.VISIBLE);
            binding.llmPanel.promptText.setText(resource.getData().getPrompt());
            binding.llmPanel.responseText.setText(resource.getData().getResponse());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadDashboard();
        }
    }
}
