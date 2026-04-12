package com.example.task61d.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.task61d.R;
import com.example.task61d.databinding.FragmentInterestsBinding;
import com.example.task61d.ui.common.InterestAdapter;
import com.example.task61d.ui.viewmodel.InterestsViewModel;

public class InterestsFragment extends androidx.fragment.app.Fragment {

    public static final String ARG_REFRESH_DASHBOARD = "arg_refresh_dashboard";

    private FragmentInterestsBinding binding;
    private InterestsViewModel viewModel;
    private InterestAdapter interestAdapter;
    private boolean refreshDashboardOnContinue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentInterestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InterestsViewModel.class);
        refreshDashboardOnContinue = getArguments() != null
                && getArguments().getBoolean(ARG_REFRESH_DASHBOARD, false);

        interestAdapter = new InterestAdapter(position -> viewModel.toggleInterest(position));
        binding.interestsRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.interestsRecyclerView.setAdapter(interestAdapter);

        viewModel.getInterests().observe(getViewLifecycleOwner(), interestAdapter::submitList);
        viewModel.loadInterests();
        binding.nextButton.setText(refreshDashboardOnContinue
                ? getString(R.string.refresh_dashboard_button)
                : getString(R.string.next_button));

        binding.nextButton.setOnClickListener(v -> {
            if (viewModel.getSelectedInterestTitles().isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.validation_interest_required), Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.saveSelectedInterests();
            if (refreshDashboardOnContinue) {
                NavHostFragment.findNavController(this).navigateUp();
            } else {
                NavOptions navOptions = new NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build();
                NavHostFragment.findNavController(this).navigate(R.id.action_interestsFragment_to_dashboardFragment, null, navOptions);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
