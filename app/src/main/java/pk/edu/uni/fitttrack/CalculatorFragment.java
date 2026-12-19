package pk.edu.uni.fitttrack;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class CalculatorFragment extends Fragment {

    private EditText etHeight, etWeight;
    private TextView tvRange, tvWater;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_calculator, container, false);
        etHeight = v.findViewById(R.id.etHeight);
        etWeight = v.findViewById(R.id.etWeight);
        tvRange = v.findViewById(R.id.tvRange);
        tvWater = v.findViewById(R.id.tvWater);
        View btnCalculate = v.findViewById(R.id.btnCalculate);
        if (btnCalculate != null) {
            btnCalculate.setOnClickListener(x -> calculate());
        }
        return v;
    }

    private void calculate() {
        if (etHeight == null || etWeight == null) return;

        String hs = etHeight.getText().toString().trim();
        String ws = etWeight.getText().toString().trim();

        if (hs.isEmpty()) {
            etHeight.setError("Enter height");
            return;
        }
        if (ws.isEmpty()) {
            etWeight.setError("Enter weight");
            return;
        }

        double h, w;
        try {
            h = Double.parseDouble(hs);
            w = Double.parseDouble(ws);
        } catch (NumberFormatException e) {
            Context ctx = getContext();
            if (ctx != null) {
                Toast.makeText(ctx, "Invalid number", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (h < 50 || h > 250) {
            etHeight.setError("Height must be 50 - 250 cm");
            return;
        }
        if (w < 10 || w > 300) {
            etWeight.setError("Weight must be 10 - 300 kg");
            return;
        }

        BmiResult r = new BmiResult(h, w);
        if (tvRange != null) {
            tvRange.setText(String.format(Locale.US,
                    "18.5 \u2013 24.9 : %.1f \u2013 %.1f kg", r.minWeight, r.maxWeight));
        }
        if (tvWater != null) {
            tvWater.setText(String.format(Locale.US, "\u2248 %.1f Liters", r.water));
        }

        Context ctx = getContext();
        if (ctx != null) {
            try {
                Intent i = new Intent(ctx, ResultActivity.class);
                i.putExtra("height", h);
                i.putExtra("weight", w);
                startActivity(i);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(ctx, "Error opening result: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void reset() {
        if (etHeight == null || etWeight == null) return;
        etHeight.setText("");
        etWeight.setText("");
        etHeight.setError(null);
        etWeight.setError(null);
        if (tvRange != null) tvRange.setText("18.5 \u2013 24.9 : -- kg");
        if (tvWater != null) tvWater.setText("\u2248 -- Liters");
    }
}
