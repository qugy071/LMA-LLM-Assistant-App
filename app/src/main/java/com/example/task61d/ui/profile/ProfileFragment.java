package com.example.task61d.ui.profile;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.task61d.BuildConfig;
import com.example.task61d.R;
import com.example.task61d.data.model.ProfileStats;
import com.example.task61d.data.model.PublicProfileShareResponse;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.StudentRepository;
import com.example.task61d.databinding.BottomSheetShareProfileBinding;
import com.example.task61d.databinding.FragmentProfileBinding;
import com.example.task61d.ui.viewmodel.ProfileViewModel;
import com.example.task61d.util.QrCodeUtils;
import com.example.task61d.util.Resource;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ProfileFragment extends androidx.fragment.app.Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    private StudentProfile currentStudent;
    private BottomSheetDialog shareProfileDialog;
    private Bitmap latestQrBitmap;
    private String latestPublicProfileUrl;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        currentStudent = StudentRepository.getInstance().getCurrentStudent();

        setupActions();
        observeViewModel();
        loadProfile();
    }

    private void setupActions() {
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.profileRetryButton.setOnClickListener(v -> loadProfile());
        binding.shareProfileButton.setOnClickListener(v -> prepareShareProfile());
    }

    private void observeViewModel() {
        viewModel.getProfileState().observe(getViewLifecycleOwner(), this::renderProfileState);
        viewModel.getShareProfileState().observe(getViewLifecycleOwner(), this::renderShareState);
    }

    private void loadProfile() {
        if (currentStudent == null) {
            renderLocalError(getString(R.string.profile_empty_message));
            return;
        }
        viewModel.loadProfile(currentStudent.getUsername());
    }

    private void prepareShareProfile() {
        if (currentStudent == null) {
            renderShareMessage(getString(R.string.profile_empty_message), true);
            return;
        }
        viewModel.createOrGetShareProfile(currentStudent.getUsername(), currentStudent.getUsername());
    }

    private void renderProfileState(Resource<ProfileStats> resource) {
        if (resource == null) {
            return;
        }

        binding.profileProgress.setVisibility(View.GONE);
        binding.profileErrorContainer.setVisibility(View.GONE);
        binding.profileContentContainer.setVisibility(View.GONE);

        if (resource.getStatus() == Resource.Status.LOADING) {
            binding.profileProgress.setVisibility(View.VISIBLE);
            return;
        }

        if (resource.getStatus() == Resource.Status.ERROR) {
            renderLocalError(resource.getMessage());
            return;
        }

        if (resource.getStatus() == Resource.Status.SUCCESS) {
            renderProfile(resource.getData());
        }
    }

    private void renderProfile(ProfileStats profileStats) {
        if (profileStats == null) {
            renderLocalError(getString(R.string.profile_empty_message));
            return;
        }

        binding.profileContentContainer.setVisibility(View.VISIBLE);
        binding.profileUsernameText.setText(resolveUsername(profileStats));
        binding.profileEmailText.setText(resolveEmail(profileStats));
        binding.profilePlanText.setText(getString(R.string.profile_current_plan, profileStats.getCurrentPlan()));
        binding.totalQuestionsText.setText(String.valueOf(profileStats.getTotalQuestions()));
        binding.correctAnswersText.setText(String.valueOf(profileStats.getCorrectlyAnswered()));
        binding.incorrectAnswersText.setText(String.valueOf(profileStats.getIncorrectAnswers()));
        binding.streakText.setText(String.valueOf(profileStats.getStreak()));
        binding.progressValueText.setText(getString(R.string.profile_progress_value, profileStats.getLearningProgress()));
        binding.learningProgressBar.setProgress(profileStats.getLearningProgress());
        binding.shareProfileButton.setEnabled(true);
    }

    private void renderLocalError(String message) {
        binding.profileProgress.setVisibility(View.GONE);
        binding.profileContentContainer.setVisibility(View.GONE);
        binding.profileErrorContainer.setVisibility(View.VISIBLE);
        binding.profileErrorText.setText(hasText(message) ? message : getString(R.string.profile_error_title));
        binding.shareProfileButton.setEnabled(false);
    }

    private void renderShareState(Resource<PublicProfileShareResponse> resource) {
        if (resource == null) {
            return;
        }

        if (resource.getStatus() == Resource.Status.LOADING) {
            binding.shareProfileButton.setEnabled(false);
            binding.shareProfileButton.setText(R.string.share_profile_button_loading);
            renderShareMessage(getString(R.string.share_placeholder_loading), false);
            return;
        }

        binding.shareProfileButton.setEnabled(true);
        binding.shareProfileButton.setText(R.string.share_profile_button);
        if (resource.getStatus() == Resource.Status.SUCCESS) {
            showShareProfileSheet(resource.getData());
        } else if (resource.getStatus() == Resource.Status.ERROR) {
            renderShareMessage(getString(R.string.share_placeholder_error, resource.getMessage()), true);
        }
    }

    private void showShareProfileSheet(PublicProfileShareResponse response) {
        if (response == null || !hasText(response.getPublicProfileUrl())) {
            renderShareMessage(getString(R.string.share_missing_url_error), true);
            return;
        }

        latestPublicProfileUrl = response.getPublicProfileUrl();
        try {
            latestQrBitmap = QrCodeUtils.generateQrCode(latestPublicProfileUrl, 720);
        } catch (Exception exception) {
            latestQrBitmap = null;
            renderShareMessage(getString(R.string.share_qr_error), true);
            return;
        }

        renderShareMessage(getString(R.string.share_placeholder_ready), false);
        BottomSheetShareProfileBinding sheetBinding = BottomSheetShareProfileBinding.inflate(getLayoutInflater());
        sheetBinding.publicProfileUrlText.setText(latestPublicProfileUrl);
        sheetBinding.qrCodeImage.setImageBitmap(latestQrBitmap);
        sheetBinding.shareLinkButton.setOnClickListener(v -> sharePublicProfileLink(latestPublicProfileUrl));
        sheetBinding.shareQrButton.setOnClickListener(v -> shareQrCodeImage());
        sheetBinding.closeShareSheetButton.setOnClickListener(v -> {
            if (shareProfileDialog != null) {
                shareProfileDialog.dismiss();
            }
        });

        shareProfileDialog = new BottomSheetDialog(requireContext());
        shareProfileDialog.setContentView(sheetBinding.getRoot());
        shareProfileDialog.show();
    }

    private void sharePublicProfileLink(String publicProfileUrl) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_link_subject));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_link_text, publicProfileUrl));
        launchShareIntent(shareIntent, getString(R.string.share_link_chooser));
    }

    private void shareQrCodeImage() {
        if (latestQrBitmap == null || !hasText(latestPublicProfileUrl)) {
            Toast.makeText(requireContext(), R.string.share_qr_error, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri qrImageUri = saveQrBitmapToCache(latestQrBitmap);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, qrImageUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_link_text, latestPublicProfileUrl));
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.setClipData(ClipData.newUri(requireContext().getContentResolver(), "Public profile QR", qrImageUri));
            launchShareIntent(shareIntent, getString(R.string.share_qr_chooser));
        } catch (IOException exception) {
            Toast.makeText(requireContext(), R.string.share_qr_file_error, Toast.LENGTH_SHORT).show();
        }
    }

    private Uri saveQrBitmapToCache(Bitmap qrBitmap) throws IOException {
        File shareDirectory = new File(requireContext().getCacheDir(), "shared_qr");
        if (!shareDirectory.exists() && !shareDirectory.mkdirs()) {
            throw new IOException("Unable to create QR cache directory.");
        }

        File qrFile = new File(shareDirectory, "public_profile_qr.png");
        try (FileOutputStream outputStream = new FileOutputStream(qrFile)) {
            if (!qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                throw new IOException("Unable to compress QR bitmap.");
            }
        }

        return FileProvider.getUriForFile(
                requireContext(),
                BuildConfig.APPLICATION_ID + ".fileprovider",
                qrFile
        );
    }

    private void launchShareIntent(Intent shareIntent, String chooserTitle) {
        try {
            startActivity(Intent.createChooser(shareIntent, chooserTitle));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(requireContext(), R.string.share_no_app_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void renderShareMessage(String message, boolean error) {
        binding.shareStatusText.setVisibility(View.VISIBLE);
        binding.shareStatusText.setText(message);
        binding.shareStatusText.setTextColor(requireContext().getColor(error ? R.color.error_red : R.color.text_secondary));
    }

    private String resolveUsername(ProfileStats profileStats) {
        if (hasText(profileStats.getUsername())) {
            return profileStats.getUsername();
        }
        return currentStudent == null ? "Student" : currentStudent.getUsername();
    }

    private String resolveEmail(ProfileStats profileStats) {
        if (hasText(profileStats.getEmail())) {
            return profileStats.getEmail();
        }
        if (currentStudent != null && hasText(currentStudent.getEmail())) {
            return currentStudent.getEmail();
        }
        return getString(R.string.profile_email_fallback);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (shareProfileDialog != null) {
            shareProfileDialog.dismiss();
            shareProfileDialog = null;
        }
        latestQrBitmap = null;
        binding = null;
    }
}
