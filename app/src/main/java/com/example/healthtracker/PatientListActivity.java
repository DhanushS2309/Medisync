package com.example.healthtracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import androidx.appcompat.app.AlertDialog;

public class PatientListActivity extends BaseActivity {

    private LinearLayout patientListContainer;
    private List<PatientModel> patientList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        patientListContainer = findViewById(R.id.patientListContainer);

        // Assuming patientList is passed via Intent
        patientList = (List<PatientModel>) getIntent().getSerializableExtra("patient_list");

        if (patientList != null) {
            displayPatients();
        }
    }

    private void displayPatients() {
        for (PatientModel patient : patientList) {
            TextView patientView = new TextView(this);
            patientView.setText("ID: " + patient.getPatientId() + "\n" +
                    "Name: " + patient.getName() + "\n" +
                    "Age: " + patient.getAge() + "\n" +
                    "Gender: " + patient.getgender() + "\n" +
                    "Health Issue: " + patient.gethealth_issue() + "\n" +
                    "Admitted Date: " + patient.getadmitteddate() + "\n" +
                    "Device ID: " + patient.getdeviceId());
            patientView.setTextSize(16);
            patientView.setPadding(10, 10, 10, 30);
            patientListContainer.addView(patientView);
        }
    }
}
