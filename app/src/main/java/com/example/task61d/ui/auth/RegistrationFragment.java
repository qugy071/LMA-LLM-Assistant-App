package com.example.task61d.ui.auth;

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
import com.example.task61d.databinding.FragmentRegistrationBinding;
import com.example.task61d.ui.viewmodel.AuthViewModel;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ValidationUtils;

public class RegistrationFragment extends androidx.fragment.app.Fragment {

    private FragmentRegistrationBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistrationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        authViewModel.resetState();

        binding.createAccountButton.setOnClickListener(v -> attemptRegistration());

        authViewModel.getAuthState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            boolean isLoading = resource.getStatus() == Resource.Status.LOADING;
            binding.registrationProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.createAccountButton.setEnabled(!isLoading);

            if (resource.getStatus() == Resource.Status.ERROR) {
                Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_LONG).show();
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                NavHostFragment.findNavController(this).navigate(R.id.action_registrationFragment_to_interestsFragment);
            }
        });
    }

    private void attemptRegistration() {
        clearErrors();

        String username = getFieldText(binding.usernameEditText.getText() != null ? binding.usernameEditText.getText().toString() : "");
        String email = getFieldText(binding.emailEditText.getText() != null ? binding.emailEditText.getText().toString() : "");
        String confirmEmail = getFieldText(binding.confirmEmailEditText.getText() != null ? binding.confirmEmailEditText.getText().toString() : "");
        String password = getFieldText(binding.passwordEditText.getText() != null ? binding.passwordEditText.getText().toString() : "");
        String confirmPassword = getFieldText(binding.confirmPasswordEditText.getText() != null ? binding.confirmPasswordEditText.getText().toString() : "");
        String phone = getFieldText(binding.phoneEditText.getText() != null ? binding.phoneEditText.getText().toString() : "");

        if (ValidationUtils.isBlank(username)) {
            binding.usernameLayout.setError("Username is required");
            binding.usernameEditText.requestFocus();
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            binding.emailLayout.setError("Enter a valid email address");
            binding.emailEditText.requestFocus();
            return;
        }

        if (!ValidationUtils.doValuesMatch(email, confirmEmail)) {
            binding.confirmEmailLayout.setError("Email addresses do not match");
            binding.confirmEmailEditText.requestFocus();
            return;
        }

        if (ValidationUtils.isBlank(password)) {
            binding.passwordLayout.setError("Password is required");
            binding.passwordEditText.requestFocus();
            return;
        }

        if (!ValidationUtils.doValuesMatch(password, confirmPassword)) {
            binding.confirmPasswordLayout.setError("Passwords do not match");
            binding.confirmPasswordEditText.requestFocus();
            return;
        }

        if (ValidationUtils.isBlank(phone)) {
            binding.phoneLayout.setError("Phone number is required");
            binding.phoneEditText.requestFocus();
            return;
        }

        authViewModel.register(username, email, phone, password);
    }

    private String getFieldText(String value) {
        return value == null ? "" : value.trim();
    }

    private void clearErrors() {
        binding.usernameLayout.setError(null);
        binding.emailLayout.setError(null);
        binding.confirmEmailLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.confirmPasswordLayout.setError(null);
        binding.phoneLayout.setError(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
