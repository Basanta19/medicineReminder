package com.example.medicinereminder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.Locale;

public class SettingFragment extends Fragment {

    private ImageView languageDropdown;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting, container, false);

        sharedPreferences = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);

        LinearLayout introductionItem = view.findViewById(R.id.introduction_item);
        LinearLayout rulesItem = view.findViewById(R.id.terms_item);
        LinearLayout facilitiesItem = view.findViewById(R.id.facilities_item);
        LinearLayout loginItem = view.findViewById(R.id.login_item);
        languageDropdown = view.findViewById(R.id.languageDropdown);
        LinearLayout languageItem = view.findViewById(R.id.lang);

        introductionItem.setOnClickListener(v -> navigateToActivity(IntroductionActivity.class));
        rulesItem.setOnClickListener(v -> navigateToActivity(TermsActivity.class));
        facilitiesItem.setOnClickListener(v -> navigateToActivity(PrivacyActivity.class));
        loginItem.setOnClickListener(v -> showLogoutConfirmation());

        languageItem.setOnClickListener(v -> showLanguageDialog());
        languageDropdown.setOnClickListener(v -> showLanguageDialog());

        return view;
    }

    private void showLanguageDialog() {
        String currentLanguage = sharedPreferences.getString("app_language", "en");
        int checkedItem = currentLanguage.equals("ne") ? 1 : 0;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Select Language")
                .setSingleChoiceItems(new String[]{"English", "नेपाली"}, checkedItem, (dialog, which) -> {
                    String langCode = which == 0 ? "en" : "ne";
                    setAppLanguage(langCode);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setAppLanguage(String langCode) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("app_language", langCode);
        editor.apply();

        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());

        requireActivity().recreate();
    }

    private void navigateToActivity(Class<?> activityClass) {
        startActivity(new Intent(getActivity(), activityClass));
    }

    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences sharedPreferences = requireActivity()
                            .getSharedPreferences("user_prefs", requireContext().MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("user_email");
                    editor.apply();
                    requireActivity().finish();
                    startActivity(new Intent(getActivity(), LoginActivity.class));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}