package com.example.healthtracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;

public class PatientFragment extends Fragment {

    private EditText patientIdEditText, patientNameEditText, ageEditText,
            healthIssueEditText, admittedDateEditText, deviceIdEditText;
    private Spinner genderSpinner; // 🔄 Changed from EditText to Spinner
    private Button saveButton;
    private PatientDataListener patientDataListener;

    private DatabaseReference databaseReference;

    public void setPatientDataListener(PatientDataListener listener) {
        this.patientDataListener = listener;
    }

    public PatientFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_patient, container, false);

        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        rootView.startAnimation(fadeIn);

        patientIdEditText = rootView.findViewById(R.id.patientIdEditText);
        patientNameEditText = rootView.findViewById(R.id.patientNameEditText);
        ageEditText = rootView.findViewById(R.id.patientAgeEditText);
        genderSpinner = rootView.findViewById(R.id.genderSpinner); // 🔄
        healthIssueEditText = rootView.findViewById(R.id.Health_Issue);
        admittedDateEditText = rootView.findViewById(R.id.dateTimEditText);
        deviceIdEditText = rootView.findViewById(R.id.deviceIdEditText);
        saveButton = rootView.findViewById(R.id.saveButton);

        databaseReference = FirebaseDatabase.getInstance().getReference("Patients");

        // 🔹 Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                getContext(), R.array.gender_options, R.layout.spinner_item); // custom item layout
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); // dropdown remains default
        genderSpinner.setAdapter(adapter);


        // 🔹 Setup Date Picker
        admittedDateEditText.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(getContext(), (view, year1, monthOfYear, dayOfMonth) -> {
                String date = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                admittedDateEditText.setText(date);
            }, year, month, day);

            dialog.show();
        });

        saveButton.setOnClickListener(v -> {
            String patientId = patientIdEditText.getText().toString();
            String patientName = patientNameEditText.getText().toString();
            String age = ageEditText.getText().toString();
            String gender = genderSpinner.getSelectedItem().toString(); // 🔄
            String healthIssue = healthIssueEditText.getText().toString();
            String admittedDate = admittedDateEditText.getText().toString();
            String deviceId = deviceIdEditText.getText().toString();

            if (patientId.isEmpty() || patientName.isEmpty() || age.isEmpty() || gender.equals("Select Gender") ||
                    healthIssue.isEmpty() || admittedDate.isEmpty() || deviceId.isEmpty()) {

                Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                PatientModel newPatient = new PatientModel(patientId, patientName, age, gender, healthIssue, admittedDate, deviceId);

                databaseReference.child(patientId).setValue(newPatient)
                        .addOnSuccessListener(aVoid -> {
                            if (getActivity() != null) {
                                Toast.makeText(getActivity(), "Data added successfully", Toast.LENGTH_SHORT).show();
                                clearForm();
                                if (patientDataListener != null) {
                                    patientDataListener.addPatient(newPatient);
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            if (getActivity() != null) {
                                Toast.makeText(getActivity(), "Failed to add data", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        return rootView;
    }

    // 🔹 Method to clear form fields
    private void clearForm() {
        patientIdEditText.setText("");
        patientNameEditText.setText("");
        ageEditText.setText("");
        genderSpinner.setSelection(0);
        healthIssueEditText.setText("");
        admittedDateEditText.setText("");
        deviceIdEditText.setText("");
    }
}