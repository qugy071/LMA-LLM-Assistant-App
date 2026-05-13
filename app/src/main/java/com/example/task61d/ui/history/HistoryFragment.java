package com.example.task61d.ui.history;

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
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.StudentRepository;
import com.example.task61d.databinding.FragmentHistoryPageBinding;
import com.example.task61d.ui.viewmodel.HistoryViewModel;
import com.example.task61d.util.Resource;

import java.util.List;

public class HistoryFragment extends androidx.fragment.app.Fragment {

    private FragmentHistoryPageBinding binding;
    private HistoryViewModel viewModel;
    private LearningHistoryAdapter historyAdapter;
    private StudentProfile currentStudent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        currentStudent = StudentRepository.getInstance().getCurrentStudent();
        setupList();
        setupActions();
        observeViewModel();
        loadHistory();
    }

    private void setupList() {
        historyAdapter = new LearningHistoryAdapter();
        binding.historyRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.historyRecyclerView.setAdapter(historyAdapter);
    }

    private void setupActions() {
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.historyRetryButton.setOnClickListener(v -> loadHistory());
    }

    private void observeViewModel() {
        viewModel.getHistoryState().observe(getViewLifecycleOwner(), this::renderHistoryState);
    }

    private void loadHistory() {
        if (currentStudent == null) {
            renderError(getString(R.string.profile_empty_message));
            return;
        }
        viewModel.loadHistory(currentStudent.getUsername());
    }

    private void renderHistoryState(Resource<List<HistoryItem>> resource) {
        if (resource == null) {
            return;
        }

        hideStateViews();

        if (resource.getStatus() == Resource.Status.LOADING) {
            binding.historyProgress.setVisibility(View.VISIBLE);
            return;
        }

        if (resource.getStatus() == Resource.Status.ERROR) {
            renderError(resource.getMessage());
            return;
        }

        if (resource.getStatus() == Resource.Status.SUCCESS) {
            List<HistoryItem> historyItems = resource.getData();
            if (historyItems == null || historyItems.isEmpty()) {
                binding.historyEmptyContainer.setVisibility(View.VISIBLE);
                return;
            }
            historyAdapter.submitList(historyItems);
            binding.historyRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void renderError(String message) {
        hideStateViews();
        binding.historyErrorContainer.setVisibility(View.VISIBLE);
        binding.historyErrorText.setText(message);
    }

    private void hideStateViews() {
        binding.historyProgress.setVisibility(View.GONE);
        binding.historyErrorContainer.setVisibility(View.GONE);
        binding.historyEmptyContainer.setVisibility(View.GONE);
        binding.historyRecyclerView.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

