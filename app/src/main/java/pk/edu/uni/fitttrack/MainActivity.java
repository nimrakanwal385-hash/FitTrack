package pk.edu.uni.fitttrack;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(R.drawable.ic_menu);
            toolbar.setNavigationOnClickListener(v -> showMenuDialog());
            toolbar.inflateMenu(R.menu.menu_toolbar);
            toolbar.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_home) {
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_calculator);
                    }
                    return true;
                } else if (id == R.id.action_share) {
                    shareApp();
                    return true;
                }
                return false;
            });
        }

        bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                Fragment f;
                if (id == R.id.nav_tips) {
                    f = new TipsFragment();
                } else if (id == R.id.nav_about) {
                    f = new AboutFragment();
                } else {
                    f = new CalculatorFragment();
                }
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, f).commit();
                return true;
            });
        }

        if (savedInstanceState == null && bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_calculator);
        }
    }

    private void shareApp() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "FitTrack App");
        i.putExtra(Intent.EXTRA_TEXT, "Check out FitTrack - track your BMI and stay healthy!");
        startActivity(Intent.createChooser(i, "Share App"));
    }

    // ---------- Menu dialog ----------
    private void showMenuDialog() {
        View v = getLayoutInflater().inflate(R.layout.dialog_menu, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(v).create();

        v.findViewById(R.id.menu_reset).setOnClickListener(x -> {
            dialog.dismiss();
            resetCalculator();
        });
        v.findViewById(R.id.menu_water).setOnClickListener(x -> {
            dialog.dismiss();
            startWaterReminder();
        });
        v.findViewById(R.id.menu_about).setOnClickListener(x -> {
            dialog.dismiss();
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_about);
            }
        });
        v.findViewById(R.id.menu_cancel).setOnClickListener(x -> dialog.dismiss());

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void resetCalculator() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, new CalculatorFragment()).commit();
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_calculator);
        }
        Toast.makeText(this, "Calculator reset", Toast.LENGTH_SHORT).show();
    }

    // ---------- Water reminder ----------
    private void startWaterReminder() {
        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            Toast.makeText(this, "Allow notifications, then tap Water Reminder again",
                    Toast.LENGTH_LONG).show();
            return;
        }

        NotificationHelper.show(this);

        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            PendingIntent pi = PendingIntent.getBroadcast(this, 0,
                    new Intent(this, ReminderReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            long interval = AlarmManager.INTERVAL_HOUR * 2;
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis() + interval, interval, pi);
        }

        Toast.makeText(this, "Water reminder set (every 2 hours)", Toast.LENGTH_SHORT).show();
    }
}
