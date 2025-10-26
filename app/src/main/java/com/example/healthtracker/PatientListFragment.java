package com.example.healthtracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.app.AlertDialog;
import java.util.List;

public class PatientListFragment extends Fragment {

    private ListView patientListView;
    private List<PatientModel> patientList;
    private ArrayAdapter<String> adapter;
    private Home homeActivity;

    public static PatientListFragment newInstance(List<PatientModel> patientList) {
        PatientListFragment fragment = new PatientListFragment();
        fragment.patientList = patientList;
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_patient_list, container, false);

        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        rootView.startAnimation(fadeIn);
        patientListView = rootView.findViewById(R.id.patientListView);
        homeActivity = (Home) getActivity();

        loadPatientList();

        // ✅ Add click listener for opening PatientDetailsActivity
        patientListView.setOnItemClickListener((parent, view, position, id) -> {
            // Ensure that the clicked patient exists in the list (not deleted)
            if (patientList != null && patientList.size() > position && patientList.get(position) != null) {
                PatientModel selectedPatient = patientList.get(position);

                // Open PatientDetailsActivity and pass the patient object
                Intent intent = new Intent(getActivity(), PatientDetailsActivity.class);
                intent.putExtra("patient", selectedPatient);  // Pass patient object as Serializable
                startActivity(intent);
            } else {
                // Show a toast when the patient doesn't exist (after deletion)
                Toast.makeText(getActivity(), "Patient does not exist", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Add long-click listener with confirmation dialog
        patientListView.setOnItemLongClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            if (patientList != null && patientList.size() > position) {
                PatientModel selectedPatient = patientList.get(position);
                String patientId = selectedPatient.getPatientId();
                String patientName = selectedPatient.getName();

                // Show confirmation dialog
                showDeleteConfirmationDialog(patientId, patientName, position);
            }
            return true;
        });

        return rootView;
    }

    private void loadPatientList() {
        if (getActivity() != null) {
            if (patientList != null && !patientList.isEmpty()) {
                String[] patientNames = new String[patientList.size()];
                for (int i = 0; i < patientList.size(); i++) {
                    patientNames[i] = patientList.get(i).getName();
                }

                adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, patientNames);
                patientListView.setAdapter(adapter);
            }
        }
    }

    private void showDeleteConfirmationDialog(String patientId, String patientName, int position) {
        new AlertDialog.Builder(getActivity())
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete " + patientName + "?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    if (homeActivity != null) {
                        homeActivity.deletePatient(patientId);

                        // Remove the deleted patient from the list and update the list view
                        patientList.remove(position);
                        adapter.notifyDataSetChanged();  // Notify the adapter that data has changed

                        Toast.makeText(getActivity(), "Patient Deleted Successfully! \n Refresh page to see results ", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .create().show();
    }
}