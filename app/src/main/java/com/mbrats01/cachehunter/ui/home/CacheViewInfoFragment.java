package com.mbrats01.cachehunter.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;
import com.mbrats01.cachehunter.databinding.FragmentCacheViewInfoBinding;

public class CacheViewInfoFragment extends Fragment {

    private String documentReferenceId;
    private FragmentCacheViewInfoBinding binding;

    private TextView textName, textDifficulty;
    private FirebaseFirestore db;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Get Firestore ID
        if (getArguments() != null) {
            documentReferenceId = getArguments().getString("documentReferenceId");
        }

        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentCacheViewInfoBinding.inflate(inflater, container, false);

        // Get references to UI
        textName = binding.textName;
        textDifficulty = binding.textDifficulty;

        // Load cache document
        DocumentReference docRef = db.collection("caches").document(documentReferenceId);

        docRef.get(Source.DEFAULT).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot doc = task.getResult();
                if (doc.exists()) {
                    setCacheInfo(doc);
                } else {
                    Toast.makeText(requireContext(), "Cache does not exist", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(requireContext(), "Failed to retrieve cache", Toast.LENGTH_LONG).show();
            }
        });

        return binding.getRoot();
    }

    private void setCacheInfo(DocumentSnapshot doc) {
        String name = doc.getString("name");
        int difficulty = doc.getLong("difficulty").intValue();

        textName.setText(name);
        textDifficulty.setText(String.valueOf(difficulty));
    }
}
