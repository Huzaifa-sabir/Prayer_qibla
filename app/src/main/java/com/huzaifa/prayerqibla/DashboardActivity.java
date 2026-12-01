package com.huzaifa.prayerqibla;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.huzaifa.prayerqibla.adapter.DuaTabPagerAdapter;
import com.huzaifa.prayerqibla.db.PrayerDbHelper;
import com.huzaifa.prayerqibla.model.Dua;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private DuaTabPagerAdapter tabAdapter;
    private AuthManager authManager;
    private PrayerDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        authManager = AuthManager.getInstance(this);
        dbHelper = PrayerDbHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        TextView tvNavUserName = headerView.findViewById(R.id.tv_nav_user_name);
        TextView tvNavUserEmail = headerView.findViewById(R.id.tv_nav_user_email);

        String userName = authManager.getLoggedInName();
        String userEmail = authManager.getLoggedInEmail();

        tvNavUserName.setText(userName);
        tvNavUserEmail.setText(userEmail);

        TextView tvUserNameHeader = findViewById(R.id.tv_user_name_header);
        ImageView ivProfileShortcut = findViewById(R.id.iv_profile_shortcut);
        if (tvUserNameHeader != null) {
            tvUserNameHeader.setText(userName);
        }
        if (ivProfileShortcut != null) {
            ivProfileShortcut.setOnClickListener(v -> openProfile());
        }

        setupModuleCards();
        setupTabNavigation();
    }

    private void setupModuleCards() {
        MaterialCardView cardPrayerTimes = findViewById(R.id.card_prayer_times);
        MaterialCardView cardQibla = findViewById(R.id.card_qibla);
        MaterialCardView cardQuran = findViewById(R.id.card_quran);
        MaterialCardView cardCalendar = findViewById(R.id.card_calendar);

        if (cardPrayerTimes != null) {
            cardPrayerTimes.setOnClickListener(v -> showModuleDialog(
                    getString(R.string.module_prayer_times),
                    "Fajr: 05:15 AM\nDhuhr: 12:30 PM\nAsr: 03:45 PM\nMaghrib: 06:15 PM\nIsha: 07:45 PM"
            ));
        }

        if (cardQibla != null) {
            cardQibla.setOnClickListener(v -> showModuleDialog(
                    getString(R.string.module_qibla),
                    "Qibla direction: 254.5° WSW from your location (Makkah al-Mukarramah)."
            ));
        }

        if (cardQuran != null) {
            cardQuran.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, QuranActivity.class);
                startActivity(intent);
            });
        }

        if (cardCalendar != null) {
            cardCalendar.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, CalendarActivity.class);
                startActivity(intent);
            });
        }
    }

    private void setupTabNavigation() {
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);

        tabAdapter = new DuaTabPagerAdapter(this);
        viewPager.setAdapter(tabAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.tab_all);
                    break;
                case 1:
                    tab.setText(R.string.tab_morning);
                    break;
                case 2:
                    tab.setText(R.string.tab_prayer);
                    break;
                case 3:
                    tab.setText(R.string.tab_favorites);
                    break;
                default:
                    tab.setText(DuaTabPagerAdapter.getCategoryName(position));
                    break;
            }
        }).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_add_dua) {
            showAddDuaDialog();
            return true;
        } else if (itemId == R.id.action_refresh) {
            Toast.makeText(this, "Refreshing Duas data...", Toast.LENGTH_SHORT).show();
            viewPager.setAdapter(tabAdapter);
            return true;
        } else if (itemId == R.id.action_profile) {
            openProfile();
            return true;
        } else if (itemId == R.id.action_logout) {
            handleLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_duas) {
            View section = findViewById(R.id.tv_duas_section);
            if (section != null) {
                section.requestFocus();
            }
        } else if (id == R.id.nav_prayer_times) {
            showModuleDialog(getString(R.string.module_prayer_times), "Fajr: 05:15 AM\nDhuhr: 12:30 PM\nAsr: 03:45 PM\nMaghrib: 06:15 PM\nIsha: 07:45 PM");
        } else if (id == R.id.nav_qibla) {
            showModuleDialog(getString(R.string.module_qibla), "Qibla direction: 254.5° WSW from your location.");
        } else if (id == R.id.nav_profile) {
            openProfile();
        } else if (id == R.id.nav_logout) {
            handleLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showAddDuaDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Custom Dua");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_dua, null);
        EditText etTitle = view.findViewById(R.id.et_dialog_title);
        EditText etArabic = view.findViewById(R.id.et_dialog_arabic);
        EditText etTranslation = view.findViewById(R.id.et_dialog_translation);
        Spinner spinnerCategory = view.findViewById(R.id.spinner_category);

        String[] categories = {"Morning & Evening", "Prayer & Worship", "General"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(spinnerAdapter);

        builder.setView(view);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String arabic = etArabic.getText().toString().trim();
            String translation = etTranslation.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

            if (title.isEmpty() || arabic.isEmpty()) {
                Toast.makeText(this, "Title and Arabic text are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            Dua newDua = new Dua(title, arabic, translation, category, false);
            dbHelper.insertDua(newDua);
            Toast.makeText(this, "Dua added to database!", Toast.LENGTH_SHORT).show();
            viewPager.setAdapter(tabAdapter);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void openProfile() {
        Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
        startActivity(intent);
    }

    private void handleLogout() {
        authManager.logout();
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showModuleDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}