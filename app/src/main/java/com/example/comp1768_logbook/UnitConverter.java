package com.example.comp1768_logbook;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class UnitConverter extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_unit_converter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.listview), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }//Nam Phan
    public void onConvertClick(View v){
        Spinner sp1 = (Spinner)findViewById(R.id.inputSpinner);
        String choice1 = sp1.getSelectedItem().toString();
        Spinner sp2 = (Spinner)findViewById(R.id.resultSpinner);
        String choice2 = sp2.getSelectedItem().toString();

        EditText ed1 = (EditText)findViewById(R.id.inputValue_text);
        String inputText = ed1.getText().toString().trim();

        if (inputText.isEmpty()) {
            ed1.setError("Input is required");
            return;
        } else if (!inputText.matches("[-+]?[0-9]*\\.?[0-9]+")) {
            ed1.setError("Please enter a valid number");
            return;
        }

        double value1 = Double.parseDouble(inputText);
        double value2 = 0;

        switch (choice1) {
            case "Meter":
                switch (choice2) {
                    case "Meter": value2 = value1; break;
                    case "Millimeter": value2 = value1 * 1000; break;
                    case "Mile": value2 = value1 * 0.000621371192; break;
                    case "Foot": value2 = value1 * 3.2808399; break;
                }
                break;

            case "Millimeter":
                switch (choice2) {
                    case "Meter": value2 = value1 / 1000; break;
                    case "Millimeter": value2 = value1; break;
                    case "Mile": value2 = value1 * 0.000000621371192; break;
                    case "Foot": value2 = value1 * 0.0032808399; break;
                }
                break;

            case "Mile":
                switch (choice2) {
                    case "Meter": value2 = value1 / 0.000621371192; break;
                    case "Millimeter": value2 = value1 / 0.000000621371192; break;
                    case "Mile": value2 = value1; break;
                    case "Foot": value2 = value1 * 5280; break;
                }
                break;

            case "Foot":
                switch (choice2) {
                    case "Meter": value2 = value1 / 3.2808399; break;
                    case "Millimeter": value2 = value1 / 0.0032808399; break;
                    case "Mile": value2 = value1 / 5280; break;
                    case "Foot": value2 = value1; break;
                }
                break;
        }

        EditText ed2 = (EditText)findViewById(R.id.resultValue_text);
        ed2.setText(String.format(Locale.US, "%.2f", value2));
    }


}
