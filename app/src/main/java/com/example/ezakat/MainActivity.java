package com.example.ezakat;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etWeight, etGoldPrice;
    private LinearLayout rgType, rbKeep, rbWear;
    private Button btnCalculate, btnReset;
    private TextView tvTotalValue, tvZakatPayable, tvTotalZakat, tvNotice, tvNotDue;
    private TextView tvKeepLabel, tvWearLabel, tvKeepNisab, tvWearNisab;
    private LinearLayout layoutResults, layoutZakatPayable;
    private ScrollView scrollView;

    private static final String APP_URL = "https://github.com/ikrammohami/ezakat.git";
    private static final double NISAB_KEEP = 85.0;
    private static final double NISAB_WEAR = 200.0;

    private boolean isKeepSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_name));
        }

        etWeight       = findViewById(R.id.etWeight);
        etGoldPrice    = findViewById(R.id.etGoldPrice);
        rgType         = findViewById(R.id.rgType);
        rbKeep         = findViewById(R.id.rbKeep);
        rbWear         = findViewById(R.id.rbWear);
        btnCalculate   = findViewById(R.id.btnCalculate);
        btnReset       = findViewById(R.id.btnReset);
        tvTotalValue   = findViewById(R.id.tvTotalValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat   = findViewById(R.id.tvTotalZakat);
        tvNotice       = findViewById(R.id.tvNotice);
        tvNotDue       = findViewById(R.id.tvNotDue);
        tvKeepLabel    = findViewById(R.id.tvKeepLabel);
        tvWearLabel    = findViewById(R.id.tvWearLabel);
        tvKeepNisab    = findViewById(R.id.tvKeepNisab);
        tvWearNisab    = findViewById(R.id.tvWearNisab);
        layoutResults  = findViewById(R.id.layoutResults);
        layoutZakatPayable = findViewById(R.id.layoutZakatPayable);
        scrollView     = findViewById(R.id.scrollView);

        layoutResults.setVisibility(View.GONE);

        rbKeep.setOnClickListener(v -> {
            isKeepSelected = true;
            updateTypeUI();
        });

        rbWear.setOnClickListener(v -> {
            isKeepSelected = false;
            updateTypeUI();
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());

        updateTypeUI();
    }

    private void updateTypeUI() {
        if (isKeepSelected) {
            rbKeep.setBackgroundResource(R.drawable.type_btn_active_bg);
            rbWear.setBackgroundResource(R.drawable.type_btn_inactive_bg);
            
            tvKeepLabel.setTextColor(ContextCompat.getColor(this, R.color.bluePrimary));
            tvKeepNisab.setTextColor(0xFF5A9FE6); // Visible medium blue
            
            tvWearLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            tvWearNisab.setTextColor(ContextCompat.getColor(this, R.color.textTertiary));
        } else {
            rbKeep.setBackgroundResource(R.drawable.type_btn_inactive_bg);
            rbWear.setBackgroundResource(R.drawable.type_btn_active_bg);
            
            tvKeepLabel.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            tvKeepNisab.setTextColor(ContextCompat.getColor(this, R.color.textTertiary));
            
            tvWearLabel.setTextColor(ContextCompat.getColor(this, R.color.bluePrimary));
            tvWearNisab.setTextColor(0xFF5A9FE6); // Visible medium blue
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            shareApp();
            return true;
        } else if (id == R.id.action_about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Zakat Gold Calculator App");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                "Check out this Zakat Gold Calculator app!\n" + APP_URL);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void calculate() {
        String weightStr = etWeight.getText().toString().trim();
        String priceStr  = etGoldPrice.getText().toString().trim();

        if (weightStr.isEmpty()) {
            etWeight.setError("⚠ Please enter the weight of your gold in grams.");
            etWeight.requestFocus();
            return;
        }
        if (priceStr.isEmpty()) {
            etGoldPrice.setError("⚠ Please enter the current gold price per gram (RM).");
            etGoldPrice.requestFocus();
            return;
        }

        double weight, price;
        try {
            weight = Double.parseDouble(weightStr);
            price  = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "⚠ Invalid input. Please enter numbers only.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (weight <= 0) {
            etWeight.setError("⚠ Gold weight must be greater than 0 grams.");
            etWeight.requestFocus();
            return;
        }
        if (weight > 10000) {
            etWeight.setError("⚠ Please enter a realistic gold weight (max 10,000g).");
            etWeight.requestFocus();
            return;
        }
        if (price <= 0) {
            etGoldPrice.setError("⚠ Gold price must be greater than RM 0.");
            etGoldPrice.requestFocus();
            return;
        }
        if (price > 100000) {
            etGoldPrice.setError("⚠ Please enter a realistic gold price per gram.");
            etGoldPrice.requestFocus();
            return;
        }

        double nisab           = isKeepSelected ? NISAB_KEEP : NISAB_WEAR;
        double totalGoldValue  = weight * price;
        double zakatableWeight = weight - nisab;
        
        if (zakatableWeight < 0) {
            zakatableWeight = 0;
        }

        double zakatableValue  = zakatableWeight * price;
        double totalZakat      = zakatableValue * 0.025;

        tvTotalValue.setText(formatCurrency(totalGoldValue));
        tvZakatPayable.setText(formatCurrency(zakatableValue));
        tvTotalZakat.setText(formatCurrency(totalZakat));

        if (zakatableValue == 0) {
            String goldType  = isKeepSelected ? "Keep (Simpan)" : "Wear (Pakai)";
            double threshold = isKeepSelected ? NISAB_KEEP : NISAB_WEAR;
            tvNotDue.setText("ℹ Your gold weight (" + weightStr + "g) is below the nisab "
                    + "threshold of " + (int) threshold + "g for " + goldType
                    + " gold. No zakat is required at this time.");
            tvNotDue.setVisibility(View.VISIBLE);
            layoutZakatPayable.setVisibility(View.GONE);
        } else {
            layoutZakatPayable.setVisibility(View.VISIBLE);
            tvNotDue.setVisibility(View.GONE);
        }

        if (layoutResults.getVisibility() == View.GONE) {
            layoutResults.setVisibility(View.VISIBLE);
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            layoutResults.startAnimation(fadeIn);
        }

        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void resetForm() {
        etWeight.setText("");
        etGoldPrice.setText("");
        etWeight.setError(null);
        etGoldPrice.setError(null);
        isKeepSelected = true;
        updateTypeUI();
        layoutResults.setVisibility(View.GONE);
        layoutZakatPayable.setVisibility(View.GONE);
        tvNotDue.setVisibility(View.GONE);
        tvNotice.setText("This is an estimate only. Consult your local Zakat authority for official calculations and payment.");
        etWeight.requestFocus();
        Toast.makeText(this, "Form has been reset.", Toast.LENGTH_SHORT).show();
    }

    private String formatCurrency(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(' ');
        DecimalFormat decimalFormat = new DecimalFormat("RM #,##0.00", symbols);
        return decimalFormat.format(amount);
    }
}
