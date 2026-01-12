package com.mbrats01.cachehunter.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.mbrats01.cachehunter.R;
import com.mbrats01.cachehunter.databinding.FragmentHomeBinding;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    private FirebaseFirestore db;
    private CollectionReference cacheCollection;

    private ArrayList<Caches> items;
    private cacheBlockAdapter adapter;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();
        cacheCollection = db.collection("caches");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);

        items = new ArrayList<>();
        adapter = new cacheBlockAdapter(requireContext(), items);

        binding.listViewCaches.setAdapter(adapter);
        loadCaches();

        binding.listViewCaches.setOnItemClickListener((parent, view, position, id) -> {
            Caches selected = items.get(position);

            Bundle bundle = new Bundle();
            bundle.putString("code", selected.code);
            bundle.putString("name", selected.name);
            bundle.putString("location", selected.location);
            bundle.putString("type", selected.type);
            bundle.putString("status", selected.status);
            bundle.putInt("difficulty", selected.difficulty);
            bundle.putFloat("terrain", (float) selected.terrain);
            bundle.putString("ownerUsername", selected.ownerUsername);
            bundle.putString("description", selected.description);
            bundle.putString("hint", selected.hint);
            bundle.putString("imageUrl", selected.imageUrl);

            NavHostFragment.findNavController(HomeFragment.this)
                    .navigate(R.id.action_nav_home_to_cacheViewInfoFragment, bundle);
        });


        return binding.getRoot();
    }


    private void loadCaches() {
        cacheCollection.get()
                .addOnSuccessListener(query -> {
                    items.clear();

                    for (DocumentSnapshot doc : query) {
                        String code = doc.getString("code");
                        String name = doc.getString("name");
                        String location = doc.getString("location");
                        String type = doc.getString("type");
                        String status = doc.getString("status");

                        Double difficultyValue = doc.getDouble("difficulty");
                        Double terrainValue = doc.getDouble("terrain");

                        int difficulty = difficultyValue != null ? difficultyValue.intValue() : 0;
                        float terrain = (float) (terrainValue != null ? terrainValue : 0.0);

                        String ownerUsername = doc.getString("ownerUsername");
                        String description = doc.getString("description");
                        String hint = doc.getString("hint");
                        String imageUrl = doc.getString("url");

                        if (imageUrl == null) {
                            imageUrl = "";
                        }

                        Caches c = new Caches(
                                code,
                                name,
                                location,
                                type,
                                status,
                                difficulty,
                                terrain,
                                ownerUsername,
                                description,
                                hint,
                                imageUrl);

                        items.add(c);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Failed to retrieve data", Toast.LENGTH_LONG).show()
                );
    }


}
