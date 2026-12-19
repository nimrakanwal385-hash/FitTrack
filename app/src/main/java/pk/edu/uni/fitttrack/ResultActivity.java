package pk.edu.uni.fitttrack;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    private String shareText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        try {
            Intent intent = getIntent();
            double h = intent != null ? intent.getDoubleExtra("height", 170) : 170;
            double w = intent != null ? intent.getDoubleExtra("weight", 65) : 65;
            BmiResult r = new BmiResult(h, w);

            int color, light, icon;
            String tip;
            switch (r.type) {
                case BmiResult.UNDER:
                    color = 0xFFF59E0B; light = 0xFFFEF3C7; icon = R.drawable.ic_warning;
                    tip = "Health Tip:\nEat nutrient-rich foods and increase your calorie intake.";
                    break;
                case BmiResult.NORMAL:
                    color = 0xFF16A34A; light = 0xFFDCFCE7; icon = R.drawable.ic_check_circle;
                    tip = "Health Tip:\nKeep up your good habits! Eat balanced meals and exercise regularly.";
                    break;
                case BmiResult.OVER:
                    color = 0xFFEA580C; light = 0xFFFEE2E2; icon = R.drawable.ic_warning;
                    tip = "Health Tip:\nExercise more and reduce unhealthy foods.";
                    break;
                default:
                    color = 0xFFB91C1C; light = 0xFFEDE9FE; icon = R.drawable.ic_warning;
                    tip = "Health Tip:\nConsult a doctor and follow a structured weight loss plan.";
                    break;
            }

            // Toolbar
            Toolbar tb = findViewById(R.id.toolbar);
            if (tb != null) {
                tb.setBackgroundColor(color);
                tb.setNavigationIcon(R.drawable.ic_back);
                tb.setNavigationOnClickListener(v -> finish());
                tb.inflateMenu(R.menu.menu_result);
                tb.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == R.id.action_share) {
                        share();
                        return true;
                    }
                    return false;
                });
            }

            if (getWindow() != null) {
                getWindow().setStatusBarColor(color);
            }

            // Gauge + category pill
            GaugeView gauge = findViewById(R.id.gauge);
            if (gauge != null) {
                gauge.setBmi((float) r.bmi);
            }

            TextView tvCategory = findViewById(R.id.tvCategory);
            if (tvCategory != null) {
                tvCategory.setText(r.category);
                tvCategory.setBackground(round(color, 22));
            }

            // Cards
            TextView tvRange = findViewById(R.id.tvRange);
            if (tvRange != null) {
                tvRange.setText(String.format(Locale.US,
                        "%.1f \u2013 %.1f kg", r.minWeight, r.maxWeight));
            }
            TextView tvWater = findViewById(R.id.tvWater);
            if (tvWater != null) {
                tvWater.setText(String.format(Locale.US,
                        "\u2248 %.1f Liters", r.water));
            }

            View cardTip = findViewById(R.id.cardTip);
            if (cardTip != null) {
                cardTip.setBackground(round(light, 16));
            }
            ImageView ivTip = findViewById(R.id.ivTip);
            if (ivTip != null) {
                ivTip.setImageResource(icon);
                ivTip.setColorFilter(color);
            }
            TextView tvTip = findViewById(R.id.tvTip);
            if (tvTip != null) {
                tvTip.setText(tip);
            }

            shareText = String.format(Locale.US,
                    "My BMI is %.1f (%s).\nHealthy weight range: %.1f \u2013 %.1f kg\n"
                            + "Daily water intake: %.1f L\n\u2014 FitTrack",
                    r.bmi, r.category, r.minWeight, r.maxWeight, r.water);

            View btnShare = findViewById(R.id.btnShare);
            if (btnShare != null) {
                btnShare.setOnClickListener(v -> share());
            }
            View btnOk = findViewById(R.id.btnOk);
            if (btnOk != null) {
                btnOk.setOnClickListener(v -> finish());
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void share() {
        if (shareText == null || shareText.isEmpty()) return;
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "My BMI Result");
        i.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(i, "Share Result"));
    }

    private GradientDrawable round(int color, float dp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp * getResources().getDisplayMetrics().density);
        return g;
    }
}
