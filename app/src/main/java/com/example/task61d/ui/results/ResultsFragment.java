package com.example.task61d.ui.results;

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
import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.databinding.FragmentResultsBinding;
import com.example.task61d.ui.quiz.QuizFragment;
import com.example.task61d.ui.viewmodel.ResultsViewModel;
import com.example.task61d.util.Resource;

public class ResultsFragment extends androidx.fragment.app.Fragment {

    private FragmentResultsBinding binding;
    private ResultsViewModel viewModel;
    private ResultsAnswerAdapter resultsAnswerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ResultsViewModel.class);

        resultsAnswerAdapter = new ResultsAnswerAdapter(result -> {
            binding.explanationIntroText.setText(getString(
                    R.string.explaining_question_label,
                    result.getQuestion().getPrompt()
            ));
            viewModel.explainResult(result);
        });
        binding.answersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.answersRecyclerView.setAdapter(resultsAnswerAdapter);

        QuizResult quizResult = null;
        if (getArguments() != null) {
            quizResult = (QuizResult) getArguments().getSerializable(QuizFragment.ARG_QUIZ_RESULT);
        }

        if (quizResult != null) {
            viewModel.setQuizResult(quizResult);
            binding.scoreText.setText(getString(R.string.score_summary, quizResult.getScore(), quizResult.getTotalQuestions()));
            resultsAnswerAdapter.submitList(quizResult.getQuestionResults());
            binding.explanationIntroText.setText(getString(R.string.results_explanation_instruction));
        }

        binding.llmPanel.retryButton.setOnClickListener(v -> viewModel.retryExplanation());
        binding.continueButton.setOnClickListener(v -> {
            boolean popped = NavHostFragment.findNavController(this).popBackStack(R.id.dashboardFragment, false);
            if (!popped) {
                NavHostFragment.findNavController(this).navigate(R.id.action_resultsFragment_to_dashboardFragment);
            }
        });

        viewModel.getExplanationState().observe(getViewLifecycleOwner(), this::renderExplanationState);
    }

    private void renderExplanationState(Resource<LlmResult> resource) {
        if (resource == null) {
            return;
        }
        binding.llmPanel.promptContainer.setVisibility(View.GONE);
        binding.llmPanel.responseContainer.setVisibility(View.GONE);
        binding.llmPanel.loadingContainer.setVisibility(View.GONE);
        binding.llmPanel.errorContainer.setVisibility(View.GONE);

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
}
