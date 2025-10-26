package com.example.healthtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class Home extends BaseActivity implements PatientDataListener {

    private Button newPatientButton, viewPatientsButton, logoutButton, aboutAppButton;
    private TextView noPatientText;
    private List<PatientModel> patientList = new ArrayList<>();
    private FirebaseAuth auth;
    private SharedPreferences sharedPreferences;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        databaseReference = FirebaseDatabase.getInstance().getReference("Patients");

        newPatientButton = findViewById(R.id.newPatientButton);
        viewPatientsButton = findViewById(R.id.viewPatientsButton);
        logoutButton = findViewById(R.id.logoutButton);
        aboutAppButton = findViewById(R.id.aboutAppbtn);
        noPatientText = findViewById(R.id.noPatientText);

        newPatientButton.setOnClickListener(v -> openPatientFragment());
        viewPatientsButton.setOnClickListener(v -> openPatientListFragment());
        logoutButton.setOnClickListener(v -> logoutUser());
        aboutAppButton.setOnClickListener(v -> openAboutApp());

        loadPatientData();
        updateUI();
    }

    private void openPatientFragment() {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        PatientFragment patientFragment = new PatientFragment();
        patientFragment.setPatientDataListener(this);
        transaction.replace(R.id.fragmentContainer, patientFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void openPatientListFragment() {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        PatientListFragment patientListFragment = PatientListFragment.newInstance(new ArrayList<>(patientList));
        transaction.replace(R.id.fragmentContainer, patientListFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void openAboutApp() {
        Intent intent = new Intent(Home.this, AboutAppActivity.class);
        startActivity(intent);
    }

    @Override
    public void addPatient(PatientModel patient) {
        patientList.add(patient);
        savePatientData();
        updateUI();
    }

    private void savePatientData() {
        String userEmail = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : null;
        if (userEmail != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(userEmail, convertListToJson(patientList));
            editor.apply();
        }
    }

    private void loadPatientData() {
        String userEmail = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : null;
        if (userEmail != null) {
            String jsonString = sharedPreferences.getString(userEmail, null);
            if (jsonString != null) {
                patientList = convertJsonToList(jsonString);
            }
        }
    }

    public void deletePatient(String patientId) {
        databaseReference.child(patientId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    // Remove from local list
                    patientList.removeIf(patient -> patient.getPatientId().equals(patientId));

                    // Update SharedPreferences
                    savePatientData();

                    // Update UI
                    updateUI();
                })
                .addOnFailureListener(e -> e.printStackTrace());
    }

    private void logoutUser() {
        View rootView = findViewById(android.R.id.content); // Get the root view
        Animation slideFadeOut = AnimationUtils.loadAnimation(this, R.anim.slide_fade_out);

        slideFadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                // Optional: disable UI interaction
                rootView.setEnabled(false);
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // Clear user data and sign out
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.remove("isLoggedIn");
                editor.remove("userEmail");
                editor.apply();

                auth.signOut();

                // Navigate to login screen
                Intent intent = new Intent(Home.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });

        rootView.startAnimation(slideFadeOut);
    }


    private void updateUI() {
        if (patientList.isEmpty()) {
            noPatientText.setVisibility(View.VISIBLE);
        } else {
            noPatientText.setVisibility(View.GONE);
        }
    }

    private String convertListToJson(List<PatientModel> list) {
        JSONArray jsonArray = new JSONArray();
        try {
            for (PatientModel patient : list) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("patientId", patient.getPatientId());
                jsonObject.put("name", patient.getName());
                jsonObject.put("age", patient.getAge());
                jsonObject.put("gender", patient.getgender());
                jsonObject.put("health_issue", patient.gethealth_issue());
                jsonObject.put("admitteddate", patient.getadmitteddate());
                jsonObject.put("deviceId", patient.getdeviceId());
                jsonArray.put(jsonObject);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jsonArray.toString();
    }

    private List<PatientModel> convertJsonToList(String jsonString) {
        List<PatientModel> list = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String patientId = jsonObject.getString("patientId");
                String name = jsonObject.getString("name");
                String age = jsonObject.getString("age");
                String gender = jsonObject.getString("gender");
                String health_issue = jsonObject.getString("health_issue");
                String admitteddate = jsonObject.getString("admitteddate");
                String deviceId = jsonObject.getString("deviceId");

                list.add(new PatientModel(patientId, name, age, gender, health_issue, admitteddate, deviceId));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}