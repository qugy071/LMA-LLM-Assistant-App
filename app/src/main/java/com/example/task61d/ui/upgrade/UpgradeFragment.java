package com.example.task61d.ui.upgrade;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.task61d.R;
import com.example.task61d.data.model.PlanStatus;
import com.example.task61d.data.model.ProfileStats;
import com.example.task61d.data.model.PurchaseResponse;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.StudentRepository;
import com.example.task61d.databinding.FragmentUpgradeBinding;
import com.example.task61d.ui.viewmodel.UpgradeViewModel;
import com.example.task61d.util.Resource;

public class UpgradeFragment extends androidx.fragment.app.Fragment {

    private static final String PLAN_STARTER = "Starter";
    private static final String PLAN_INTERMEDIATE = "Intermediate";
    private static final String PLAN_ADVANCED = "Advanced";

    private FragmentUpgradeBinding binding;
    private UpgradeViewModel viewModel;
    private StudentProfile currentStudent;
    private String currentPlan = PLAN_STARTER;
    private boolean purchaseInProgress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentUpgradeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(UpgradeViewModel.class);
        currentStudent = StudentRepository.getInstance().getCurrentStudent();

        setupActions();
        observeViewModel();
        renderCurrentPlan(currentPlan);
        loadCurrentPlan();
    }

    private void setupActions() {
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.starterPurchaseButton.setOnClickListener(v -> purchasePlan(PLAN_STARTER));
        binding.intermediatePurchaseButton.setOnClickListener(v -> purchasePlan(PLAN_INTERMEDIATE));
        binding.advancedPurchaseButton.setOnClickListener(v -> purchasePlan(PLAN_ADVANCED));
    }

    private void observeViewModel() {
        viewModel.getProfileState().observe(getViewLifecycleOwner(), this::renderProfileState);
        viewModel.getPurchaseState().observe(getViewLifecycleOwner(), this::renderPurchaseState);
    }

    private void loadCurrentPlan() {
        if (currentStudent == null) {
            renderStatus(getString(R.string.profile_empty_message), true);
            setButtonsEnabled(false);
            return;
        }
        viewModel.loadProfile(currentStudent.getUsername());
    }

    private void purchasePlan(String planName) {
        if (currentStudent == null) {
            renderStatus(getString(R.string.profile_empty_message), true);
            return;
        }

        purchaseInProgress = true;
        viewModel.purchasePlan(
                currentStudent.getUsername(),
                planName,
                currentStudent.getUsername(),
                currentStudent.getEmail()
        );
    }

    private void renderProfileState(Resource<ProfileStats> resource) {
        if (resource == null) {
            return;
        }

        if (resource.getStatus() == Resource.Status.LOADING && !purchaseInProgress) {
            binding.upgradeProgress.setVisibility(View.VISIBLE);
            renderStatus(getString(R.string.upgrade_loading_profile), false);
            return;
        }

        if (resource.getStatus() == Resource.Status.ERROR && !purchaseInProgress) {
            binding.upgradeProgress.setVisibility(View.GONE);
            renderStatus(resource.getMessage(), true);
            renderCurrentPlan(currentPlan);
            return;
        }

        if (resource.getStatus() == Resource.Status.SUCCESS && resource.getData() != null) {
            binding.upgradeProgress.setVisibility(View.GONE);
            currentPlan = resource.getData().getCurrentPlan();
            renderCurrentPlan(currentPlan);
            renderStatus(getString(R.string.upgrade_status_ready), false);
        }
    }

    private void renderPurchaseState(Resource<PurchaseResponse> resource) {
        if (resource == null) {
            return;
        }

        if (resource.getStatus() == Resource.Status.LOADING) {
            purchaseInProgress = true;
            binding.upgradeProgress.setVisibility(View.VISIBLE);
            setButtonsEnabled(false);
            renderStatus(getString(R.string.upgrade_purchasing), false);
            return;
        }

        purchaseInProgress = false;
        binding.upgradeProgress.setVisibility(View.GONE);

        if (resource.getStatus() == Resource.Status.ERROR) {
            renderStatus(resource.getMessage(), true);
            updatePlanButtons();
            return;
        }

        if (resource.getStatus() == Resource.Status.SUCCESS) {
            PlanStatus planStatus = resource.getData() == null ? null : resource.getData().getPlanStatus();
            if (planStatus == null) {
                renderStatus(getString(R.string.upgrade_error_title), true);
                updatePlanButtons();
                return;
            }

            currentPlan = planStatus.getCurrentPlan();
            renderCurrentPlan(currentPlan);
            String successMessage = getString(R.string.upgrade_success_message, currentPlan);
            renderStatus(successMessage, false);
            Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show();
        }
    }

    private void renderCurrentPlan(String planName) {
        currentPlan = normalizePlan(planName);
        binding.currentPlanText.setText(getString(R.string.upgrade_current_plan, currentPlan));
        updatePlanButtons();
    }

    private void updatePlanButtons() {
        binding.starterPurchaseButton.setText(isCurrentPlan(PLAN_STARTER)
                ? R.string.upgrade_current_plan_button
                : R.string.upgrade_purchase_button);
        binding.intermediatePurchaseButton.setText(isCurrentPlan(PLAN_INTERMEDIATE)
                ? R.string.upgrade_current_plan_button
                : R.string.upgrade_purchase_button);
        binding.advancedPurchaseButton.setText(isCurrentPlan(PLAN_ADVANCED)
                ? R.string.upgrade_current_plan_button
                : R.string.upgrade_purchase_button);

        binding.starterPurchaseButton.setEnabled(!purchaseInProgress && !isCurrentPlan(PLAN_STARTER));
        binding.intermediatePurchaseButton.setEnabled(!purchaseInProgress && !isCurrentPlan(PLAN_INTERMEDIATE));
        binding.advancedPurchaseButton.setEnabled(!purchaseInProgress && !isCurrentPlan(PLAN_ADVANCED));
    }

    private void setButtonsEnabled(boolean enabled) {
        binding.starterPurchaseButton.setEnabled(enabled);
        binding.intermediatePurchaseButton.setEnabled(enabled);
        binding.advancedPurchaseButton.setEnabled(enabled);
    }

    private void renderStatus(String message, boolean error) {
        binding.upgradeStatusText.setText(hasText(message) ? message : getString(R.string.upgrade_error_title));
        binding.upgradeStatusText.setTextColor(requireContext().getColor(error ? R.color.error_red : R.color.text_primary));
    }

    private boolean isCurrentPlan(String planName) {
        return normalizePlan(currentPlan).equals(normalizePlan(planName));
    }

    private String normalizePlan(String planName) {
        if (!hasText(planName)) {
            return PLAN_STARTER;
        }

        if (PLAN_INTERMEDIATE.equalsIgnoreCase(planName.trim())) {
            return PLAN_INTERMEDIATE;
        }

        if (PLAN_ADVANCED.equalsIgnoreCase(planName.trim())) {
            return PLAN_ADVANCED;
        }

        return PLAN_STARTER;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

