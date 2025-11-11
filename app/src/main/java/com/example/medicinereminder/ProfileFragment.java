package com.example.medicinereminder;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvUserEmail;
    private TextInputEditText etName, etAddress, etEmail, etGender;
    private DatabaseHelper dbHelper;
    private String currentUserEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserEmail = view.findViewById(R.id.tv_user_email);
        Button btnSaveProfile = view.findViewById(R.id.btn_save_profile);
        Button btnChangePassword = view.findViewById(R.id.btn_change_password);
        Button btnLogout = view.findViewById(R.id.btn_logout);
        etName = view.findViewById(R.id.et_name);
        etAddress = view.findViewById(R.id.et_Address_id);
        etEmail = view.findViewById(R.id.et_email);
        etGender = view.findViewById(R.id.et_gender);

        dbHelper = DatabaseHelper.getInstance(requireContext());

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentUserEmail = sharedPreferences.getString("user_email", null);

        if (currentUserEmail == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
            return view;
        }

        btnSaveProfile.setOnClickListener(v -> updateProfile());
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        loadUserData();

        return view;
    }

    private void loadUserData() {
        User currentUser = dbHelper.getUser(currentUserEmail);

        if (currentUser != null) {
            tvUserName.setText(currentUser.getName());
            tvUserEmail.setText(currentUser.getEmail());

            etName.setText(currentUser.getName());
            etAddress.setText(currentUser.getAddress());
            etEmail.setText(currentUser.getEmail());
            etGender.setText(currentUser.getGender());
        } else {
            Toast.makeText(getContext(), "User data not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateProfile() {
        String newName = etName.getText().toString().trim();
        String newAddress = etAddress.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();
        String newGender = etGender.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(getContext(), "Name and Email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        User currentUser = dbHelper.getUser(currentUserEmail);
        if (currentUser != null) {
            currentUser.setName(newName);
            currentUser.setAddress(newAddress);
            currentUser.setEmail(newEmail);
            currentUser.setGender(newGender);

            if (dbHelper.updateUser(currentUser) > 0) {
                tvUserName.setText(newName);
                tvUserEmail.setText(newEmail);

                if (!newEmail.equals(currentUserEmail)) {
                    SharedPreferences.Editor editor = requireActivity()
                            .getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                            .edit();
                    editor.putString("user_email", newEmail);
                    editor.apply();
                    currentUserEmail = newEmail;
                }
                Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_change_password, null);

        TextInputEditText etCurrentPassword = dialogView.findViewById(R.id.et_current_password);
        TextInputEditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextInputEditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Change Password")
                .setView(dialogView)
                .setPositiveButton("Change", (dialog, which) -> {
                    String currentPassword = etCurrentPassword.getText().toString().trim();
                    String newPassword = etNewPassword.getText().toString().trim();
                    String confirmPassword = etConfirmPassword.getText().toString().trim();

                    if (validatePasswordInput(currentPassword, newPassword, confirmPassword)) {
                        changePassword(currentPassword, newPassword);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private boolean validatePasswordInput(String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword.isEmpty()) {
            Toast.makeText(getContext(), "Current password is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(getContext(), "New password is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (newPassword.length() < 6) {
            Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(getContext(), "New passwords don't match", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void changePassword(String currentPassword, String newPassword) {
        if (!dbHelper.checkUser(currentUserEmail, currentPassword)) {
            Toast.makeText(getContext(), "Current password is incorrect", Toast.LENGTH_SHORT).show();
            return;
        }

        User currentUser = dbHelper.getUser(currentUserEmail);
        if (currentUser != null) {
            currentUser.setPassword(newPassword);

            if (dbHelper.updateUser(currentUser) > 0) {
                Toast.makeText(getContext(), "Password changed successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Failed to change password", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        SharedPreferences.Editor editor = requireActivity()
                .getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .edit();
        editor.remove("user_email");
        editor.apply();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}