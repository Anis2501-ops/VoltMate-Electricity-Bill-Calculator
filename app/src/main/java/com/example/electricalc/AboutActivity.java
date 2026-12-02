
package com.example.electricalc;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private static final String GITHUB_URL =
            "https://github.com/Anis2501-ops/VoltMate-Electricity-Bill-Calculator";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_about);

        // Connect UI components
        TextView tvGithub = findViewById(R.id.tvGithub);
        Button btnAboutBack = findViewById(R.id.btnAboutBack);

        // Open GitHub repository
        tvGithub.setText("View VoltMate Source Code on GitHub");

        tvGithub.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(GITHUB_URL)
            );

            startActivity(intent);
        });

        // Back to Home
        btnAboutBack.setOnClickListener(v -> finish());
    }
}
