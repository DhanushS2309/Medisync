package com.example.healthtracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class PatientDetailsActivity extends BaseActivity {

    private TextView patientNameTextView, patientAgeTextView, patientGenderTextView,
            patientHealthIssueTextView, patientAdmittedDateTextView, patientDeviceIdTextView,
            ecgTextView, oxygenTextView, pulseRateTextView, temperatureTextView,
            dbpTextView, sbpTextView, mapTextView, ppTextView, siTextView, rppTextView,
            coTextView, svvTextView, svrTextView, hrvTextView, rrTextView;

    private Button bpEntryButton;
    private DatabaseReference databaseReference;
    private String deviceId, patientName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        // Initialize TextViews
        patientNameTextView = findViewById(R.id.patientNameTextView);
        patientAgeTextView = findViewById(R.id.patientAgeTextView);
        patientGenderTextView = findViewById(R.id.patientGenderTextView);
        patientHealthIssueTextView = findViewById(R.id.patientHealthIssueTextView);
        patientAdmittedDateTextView = findViewById(R.id.patientAdmittedDateTextView);
        patientDeviceIdTextView = findViewById(R.id.patientDeviceIdTextView);

        ecgTextView = findViewById(R.id.ecg);
        oxygenTextView = findViewById(R.id.oxygen);
        pulseRateTextView = findViewById(R.id.pulserate);
        temperatureTextView = findViewById(R.id.temperature);
        dbpTextView = findViewById(R.id.Dbp);
        sbpTextView = findViewById(R.id.Sbp);

        // Initialize computed values
        mapTextView = findViewById(R.id.map);
        ppTextView = findViewById(R.id.pp);
        siTextView = findViewById(R.id.si);
        rppTextView = findViewById(R.id.rpp);
        coTextView = findViewById(R.id.co);
        svvTextView = findViewById(R.id.svv);
        svrTextView = findViewById(R.id.svr);
        hrvTextView = findViewById(R.id.hrv);
        rrTextView = findViewById(R.id.rr);

        // Initialize BP Entry Button
        bpEntryButton = findViewById(R.id.bpEntryButton);

        // Retrieve the patient object
        PatientModel patient = (PatientModel) getIntent().getSerializableExtra("patient");

        if (patient != null) {
            // Set TextViews
            patientName = patient.getName();
            deviceId = patient.getdeviceId();

            patientNameTextView.setText("Name: " + patientName);
            patientAgeTextView.setText("Age: " + patient.getAge());
            patientGenderTextView.setText("Gender: " + patient.getgender());
            patientHealthIssueTextView.setText("Health Issue: " + patient.gethealth_issue());
            patientAdmittedDateTextView.setText("Admitted Date: " + patient.getadmitteddate());
            patientDeviceIdTextView.setText("Device ID: " + deviceId);

            fetchDeviceData(deviceId);

            // Open BP Entry Fragment
            bpEntryButton.setOnClickListener(v -> openBpEntryFragment());

            // Start real-time monitoring service
            Intent serviceIntent = new Intent(this, HealthMonitoringService.class);
            serviceIntent.putExtra("deviceId", deviceId);
            serviceIntent.putExtra("patientName", patientName);
            startService(serviceIntent);
        } else {
            patientNameTextView.setText("No Patient Data Available");
        }
    }
    private void fetchDeviceData(String deviceId) {
        databaseReference = FirebaseDatabase.getInstance().getReference("Devices").child(deviceId);

        databaseReference.addValueEventListener(new ValueEventListener() {  // <-- Real-time listener
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Long ecg = dataSnapshot.child("ecg").getValue(Long.class);
                    Long oxygen = dataSnapshot.child("oxygen").getValue(Long.class);
                    Long pulseRate = dataSnapshot.child("pulserate").getValue(Long.class);
                    Long temperature = dataSnapshot.child("temperature").getValue(Long.class);
                    Long dbp = dataSnapshot.child("Dbp").getValue(Long.class);
                    Long sbp = dataSnapshot.child("Sbp").getValue(Long.class);

                    ecgTextView.setText("ECG: " + (ecg != null ? ecg : "N/A"));
                    oxygenTextView.setText("Oxygen: " + (oxygen != null ? oxygen : "N/A"));
                    pulseRateTextView.setText("Pulse Rate: " + (pulseRate != null ? pulseRate : "N/A"));
                    temperatureTextView.setText("Temperature: " + (temperature != null ? temperature : "N/A"));
                    dbpTextView.setText("DBP: " + (dbp != null ? dbp : "N/A"));
                    sbpTextView.setText("SBP: " + (sbp != null ? sbp : "N/A"));

                    if (dbp != null && sbp != null && pulseRate != null) {
                        double map = dbp + (1.0 / 3) * (sbp - dbp);
                        double pp = sbp - dbp;
                        double si = pp / dbp;
                        double rpp = sbp * pulseRate;
                        double co = pulseRate * si;
                        double svv = (pp / sbp) * 100;
                        double svr = (map / co) * 80;
                        double hrv = 60.0 / pulseRate;
                        double rr = pulseRate / 4.0;

                        mapTextView.setText("MAP: " + map);
                        ppTextView.setText("Pulse Pressure: " + pp);
                        siTextView.setText("Shock Index: " + si);
                        rppTextView.setText("Rate Pressure Product: " + rpp);
                        coTextView.setText("Cardiac Output: " + co);
                        svvTextView.setText("SVV: " + svv);
                        svrTextView.setText("SVR: " + svr);
                        hrvTextView.setText("HRV: " + hrv);
                        rrTextView.setText("Respiratory Rate: " + rr);
                    }
                } else {
                    displayNoDataFound();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FirebaseError", "Failed to fetch device data", databaseError.toException());
            }
        });
}


private void displayNoDataFound() {
        ecgTextView.setText("ECG: Data not found");
        oxygenTextView.setText("Oxygen: Data not found");
        pulseRateTextView.setText("Pulse Rate: Data not found");
        temperatureTextView.setText("Temperature: Data not found");
        dbpTextView.setText("DBP: Data not found");
        sbpTextView.setText("SBP: Data not found");
    }

    private void openBpEntryFragment() {
        Bundle args = new Bundle();
        args.putString("patientName", patientName);
        FragmentManager fragmentManager = getSupportFragmentManager();
        BpEntryFragment bpEntryFragment = new BpEntryFragment(deviceId);
        bpEntryFragment.setArguments(args);
        bpEntryFragment.show(fragmentManager, "bp_entry_fragment");
    }

}
