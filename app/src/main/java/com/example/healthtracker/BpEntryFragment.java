package com.example.healthtracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class BpEntryFragment extends DialogFragment {

    private EditText bp1EditText, bp2EditText, bp3EditText, bp4EditText;
    private Button submitButton;
    private String deviceId;

    public BpEntryFragment(String deviceId) {
        this.deviceId = deviceId;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bp_entry, container, false);

        bp1EditText = view.findViewById(R.id.Bp1);
        bp2EditText = view.findViewById(R.id.Bp2);
        bp3EditText = view.findViewById(R.id.Bp3);
        bp4EditText = view.findViewById(R.id.Bp4);
        submitButton = view.findViewById(R.id.button);

        submitButton.setOnClickListener(v -> storeBpValues());

        return view;
    }

    private void storeBpValues() {
        String bp1 = bp1EditText.getText().toString();
        String bp2 = bp2EditText.getText().toString();
        String bp3 = bp3EditText.getText().toString();
        String bp4 = bp4EditText.getText().toString();

        if (TextUtils.isEmpty(bp1) || TextUtils.isEmpty(bp2) || TextUtils.isEmpty(bp3) || TextUtils.isEmpty(bp4)) {
            Toast.makeText(getContext(), "Please enter all BP values", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference bpValuesRef = FirebaseDatabase.getInstance().getReference("BPV").child(deviceId);
        Map<String, Object> bpValues = new HashMap<>();
        bpValues.put("bp1", bp1);
        bpValues.put("bp2", bp2);
        bpValues.put("bp3", bp3);
        bpValues.put("bp4", bp4);

        bpValuesRef.setValue(bpValues).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(getContext(), "BP values stored successfully", Toast.LENGTH_SHORT).show();
                startReminderService();
                dismiss();
            } else {
                Toast.makeText(getContext(), "Failed to store BP values", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startReminderService() {
        Intent serviceIntent = new Intent(getContext(), ReminderService.class);
        serviceIntent.putExtra("patientName", getArguments().getString("patientName"));
        getContext().startService(serviceIntent);
    }
}
