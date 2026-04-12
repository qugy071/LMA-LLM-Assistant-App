package com.example.task61d.ui.quiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.task61d.R;
import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.databinding.FragmentQuizBinding;
import com.example.task61d.ui.viewmodel.QuizViewModel;
import com.example.task61d.util.Resource;

public class QuizFragment extends androidx.fragment.app.Fragment {

    public static final String ARG_QUIZ_RESULT = "arg_quiz_result";

    private FragmentQuizBinding binding;
    private QuizViewModel viewModel;
    private QuizQuestionAdapter quizQuestionAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        quizQuestionAdapter = new QuizQuestionAdapter(new QuizQuestionAdapter.OnAnswerSelectedListener() {
            @Override
            public void onAnswerSelected(String questionId, String answerId) {
                viewModel.updateSelectedAnswer(questionId, answerId);
            }

            @Override
            public void onQuestionSelected(String questionId) {
                viewModel.setActiveQuestion(questionId);
            }
        });
        binding.questionsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.questionsRecyclerView.setAdapter(quizQuestionAdapter);

        viewModel.getQuestions().observe(getViewLifecycleOwner(), questions -> {
            quizQuestionAdapter.submitList(questions);
            binding.questionsRecyclerView.post(this::expandQuestionsRecyclerView);
        });
        viewModel.getActiveQuestion().observe(getViewLifecycleOwner(), question -> {
            if (question != null) {
                quizQuestionAdapter.setActiveQuestion(question.getId());
                binding.questionsRecyclerView.post(this::expandQuestionsRecyclerView);
                binding.generateHintButton.setText(getString(R.string.generate_hint_for_topic, question.getTopic()));
            }
        });
        viewModel.getValidationMessage().observe(getViewLifecycleOwner(),
                message -> Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show());
        viewModel.getHintState().observe(getViewLifecycleOwner(), this::renderHintState);

        binding.generateHintButton.setOnClickListener(v -> viewModel.requestHintForActiveQuestion());
        binding.llmPanel.retryButton.setOnClickListener(v -> viewModel.retryHint());
        binding.submitQuizButton.setOnClickListener(v -> {
            QuizResult result = viewModel.submitQuiz();
            if (result != null) {
                Bundle bundle = new Bundle();
                bundle.putSerializable(ARG_QUIZ_RESULT, result);
                NavHostFragment.findNavController(this).navigate(R.id.action_quizFragment_to_resultsFragment, bundle);
            }
        });

        viewModel.loadQuestions();
    }

    private void expandQuestionsRecyclerView() {
        RecyclerView.Adapter adapter = binding.questionsRecyclerView.getAdapter();
        if (adapter == null) {
            return;
        }

        int recyclerWidth = binding.questionsRecyclerView.getMeasuredWidth();
        if (recyclerWidth <= 0) {
            recyclerWidth = requireView().getMeasuredWidth()
                    - binding.questionsRecyclerView.getPaddingLeft()
                    - binding.questionsRecyclerView.getPaddingRight();
        }

        int totalHeight = binding.questionsRecyclerView.getPaddingTop() + binding.questionsRecyclerView.getPaddingBottom();
        for (int i = 0; i < adapter.getItemCount(); i++) {
            RecyclerView.ViewHolder holder = adapter.createViewHolder(
                    binding.questionsRecyclerView,
                    adapter.getItemViewType(i)
            );
            adapter.onBindViewHolder(holder, i);
            holder.itemView.measure(
                    View.MeasureSpec.makeMeasureSpec(recyclerWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            totalHeight += holder.itemView.getMeasuredHeight();
        }

        ViewGroup.LayoutParams layoutParams = binding.questionsRecyclerView.getLayoutParams();
        layoutParams.height = totalHeight;
        binding.questionsRecyclerView.setLayoutParams(layoutParams);
    }

    private void renderHintState(Resource<LlmResult> resource) {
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
