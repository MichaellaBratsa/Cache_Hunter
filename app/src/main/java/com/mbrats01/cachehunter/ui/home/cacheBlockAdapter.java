package com.mbrats01.cachehunter.ui.home;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.mbrats01.cachehunter.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class cacheBlockAdapter extends ArrayAdapter<Caches> {

    private final Context context;
    private final ArrayList<Caches> items;

    public cacheBlockAdapter(@NonNull Context context, ArrayList<Caches> items) {
        super(context, 0, items);
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.cache_blocks, parent, false);
        }

        Caches item = items.get(position);

        ImageView image = convertView.findViewById(R.id.imageCache);
        TextView name = convertView.findViewById(R.id.textCacheName);
        TextView difficulty = convertView.findViewById(R.id.textDifficulty);

        Log.e("IMAGE_TEST", "URL = " + item.getURL() + " " + item.getDifficulty());

        if (item.getURL() != null && !item.getURL().isEmpty()) {
            Picasso.get()
                    .load(item.getURL())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .fit()
                    .centerCrop()
                    .into(image);
        } else {
            image.setImageResource(R.drawable.ic_launcher_background);
        }

        name.setText(item.name);
        difficulty.setText("Difficulty: " + item.difficulty);

        return convertView;
    }
}
