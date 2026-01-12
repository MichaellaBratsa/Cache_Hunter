package com.mbrats01.cachehunter.cache;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mbrats01.cachehunter.R;
import com.squareup.picasso.Picasso;

public class CacheFragment extends Fragment {

    private ImageView imageCache;
    private TextView textCode, textName, textLocation, textType, textStatus, textDifficulty, textTerrain, textOwnerUsername, textDescription, textHint;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cache, container, false);

        imageCache = view.findViewById(R.id.imageCache);
        textCode = view.findViewById(R.id.textCacheCode);
        textName = view.findViewById(R.id.textCacheName);
        textLocation = view.findViewById(R.id.textCacheLocation);
        textType = view.findViewById(R.id.textCacheType);
        textStatus = view.findViewById(R.id.textCacheStatus);
        textDifficulty = view.findViewById(R.id.textCacheDifficulty);
        textTerrain = view.findViewById(R.id.textCacheTerrain);
        textOwnerUsername = view.findViewById(R.id.textCacheOwner);
        textDescription = view.findViewById(R.id.textCacheDescription);
        textHint = view.findViewById(R.id.textCacheHint);

        if (getArguments() != null)
        {
            String code = getArguments().getString("code");
            String name = getArguments().getString("name");
            String location = getArguments().getString("location");
            String type = getArguments().getString("type");
            String status = getArguments().getString("status");
            int difficulty = getArguments().getInt("difficulty");
            float terrain = getArguments().getFloat("terrain");
            String owner = getArguments().getString("ownerUsername");
            String description = getArguments().getString("description");
            String hint = getArguments().getString("hint");
            String imageUrl = getArguments().getString("imageUrl");

            textCode.setText("Code: " + code);
            textName.setText("Name: " + name);
            textLocation.setText("Location: " + location);
            textType.setText("Type: " + type);
            textStatus.setText("Status: " + status);
            textDifficulty.setText("Difficulty: " + difficulty);
            textTerrain.setText("Terrain: " + terrain);
            textOwnerUsername.setText("Owner Username: " + owner);
            textDescription.setText("Description: " + description);
            textHint.setText("Hint: " + hint);

            if (imageUrl != null && !imageUrl.isEmpty()) {
                Picasso.get()
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(imageCache);
            } else {
                imageCache.setImageResource(R.drawable.ic_launcher_background);
            }
        }

        return view;
    }
}
