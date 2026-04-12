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

import com.example.task61d.R;
import com.example.task61d.databinding.FragmentLoginBinding;
import com.example.task61d.ui.viewmodel.AuthViewModel;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ValidationUtils;

public class LoginFragment extends androidx.fragment.app.Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        authViewModel.resetState();

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.needAccountText.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_loginFragment_to_registrationFragment));

        authViewModel.getAuthState().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            boolean isLoading = resource.getStatus() == Resource.Status.LOADING;
            binding.loginProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.loginButton.setEnabled(!isLoading);

            if (resource.getStatus() == Resource.Status.ERROR) {
                Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_LONG).show();
            } else if (resource.getStatus() == Resource.Status.SUCCESS) {
                NavOptions navOptions = new NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build();
                NavHostFragment.findNavController(this).navigate(R.id.action_loginFragment_to_dashboardFragment, null, navOptions);
            }
        });
    }

    private void attemptLogin() {
        clearErrors();
        String username = getText(binding.usernameEditText.getText() != null ? binding.usernameEditText.getText().toString() : "");
        String password = getText(binding.passwordEditText.getText() != null ? binding.passwordEditText.getText().toString() : "");

        if (ValidationUtils.isBlank(username)) {
            binding.usernameLayout.setError("Username is required");
            binding.usernameEditText.requestFocus();
            return;
        }

        if (ValidationUtils.isBlank(password)) {
            binding.passwordLayout.setError("Password is required");
            binding.passwordEditText.requestFocus();
            return;
        }

        authViewModel.login(username, password);
    }

    private String getText(String value) {
        return value == null ? "" : value.trim();
    }

    private void clearErrors() {
        binding.usernameLayout.setError(null);
        binding.passwordLayout.setError(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
