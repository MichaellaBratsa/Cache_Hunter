package com.mbrats01.cachehunter.settings;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mbrats01.cachehunter.databinding.FragmentSettingsBinding;
import com.mbrats01.cachehunter.ui.home.Caches;

import org.chromium.net.CronetEngine;
import org.chromium.net.CronetException;
import org.chromium.net.UrlRequest;
import org.chromium.net.UrlResponseInfo;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SettingsFragment extends Fragment {

    private static final String TAG = "SettingsFragment";
    private static final String CONSUMER_KEY = "r7GhkjmaFecNJ5a53qAy";

    private FragmentSettingsBinding binding;

    private FusedLocationProviderClient fusedLocationClient;
    private double lat, lon;

    private CronetEngine cronetEngine;
    private Executor executor;

    private FirebaseFirestore db;
    private CollectionReference cacheCollection;

    // Location permission
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            start();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Location permission not granted",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Firestore
        db = FirebaseFirestore.getInstance();
        cacheCollection = db.collection("caches");

        // FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // Cronet
        CronetEngine.Builder builder = new CronetEngine.Builder(requireContext());
        cronetEngine = builder.build();
        executor = Executors.newSingleThreadExecutor();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentSettingsBinding.inflate(inflater, container, false);

        binding.buttonDownload.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {

                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            } else {
                start();
            }
        });

        binding.buttonDelete.setOnClickListener(v -> deleteAllCaches());

        return binding.getRoot();
    }

    private void start() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        lat = location.getLatitude();
                        lon = location.getLongitude();
                        Log.i(TAG, "Location: " + lat + ", " + lon);

                        fetchNearestCaches();
                    } else {
                        Toast.makeText(requireContext(),
                                "Could not get location",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting location", e);
                    Toast.makeText(requireContext(),
                            "Error getting location",
                            Toast.LENGTH_LONG).show();
                });
    }

    private void fetchNearestCaches() {
        String url = "https://www.opencaching.de/okapi/services/caches/search/nearest"
                + "?center=" + lat + "|" + lon
                + "&limit=15"
                + "&consumer_key=" + CONSUMER_KEY;

        Log.i(TAG, "Nearest URL: " + url);

        UrlRequest.Builder requestBuilder = cronetEngine.newUrlRequestBuilder(
                url,
                new NearestCachesCallback(),
                executor
        );

        requestBuilder.build().start();
    }

    private void fetchGeocacheDetails(String cacheCode) {
        String fields = "code|name|location|type|status|difficulty|terrain|owner|short_description|hint|images";

        String url = "https://www.opencaching.de/okapi/services/caches/geocache"
                + "?cache_code=" + cacheCode
                + "&fields=" + fields
                + "&consumer_key=" + CONSUMER_KEY;

        Log.i(TAG, "Geocache URL: " + url);

        UrlRequest.Builder requestBuilder = cronetEngine.newUrlRequestBuilder(
                url,
                new GeocacheDetailsCallback(cacheCode),
                executor
        );

        requestBuilder.build().start();
    }

    private void saveCacheToFirestore(JSONObject cacheJson) throws JSONException {
        String code = cacheJson.getString("code");
        String name = cacheJson.optString("name", "");
        String location = cacheJson.optString("location", "");
        String type = cacheJson.optString("type", "");
        String status = cacheJson.optString("status", "");
        double difficulty = cacheJson.optDouble("difficulty", 0.0);
        double terrain = cacheJson.optDouble("terrain", 0.0);
        String shortDescription = cacheJson.optString("short_description", "");
        String hint = cacheJson.optString("hint", "");

        String ownerUsername = "";
        JSONObject ownerObj = cacheJson.optJSONObject("owner");
        if (ownerObj != null) {
            ownerUsername = ownerObj.optString("username", "");
        }

        String imageUrl = null;
        JSONArray imagesArray = cacheJson.optJSONArray("images");
        if (imagesArray != null && imagesArray.length() > 0) {
            JSONObject firstImage = imagesArray.getJSONObject(0);
            imageUrl = firstImage.optString("url", null);
        }

        if (imageUrl == null) {
            imageUrl = "";
        }

        Caches cache = new Caches(
                code,
                name,
                location,
                type,
                status,
                (int) difficulty,
                (float) terrain,
                ownerUsername,
                shortDescription,
                hint,
                imageUrl
        );

        cacheCollection.document(code)
                .set(cache)
                .addOnSuccessListener(aVoid -> Log.i(TAG, "Saved cache " + code))
                .addOnFailureListener(e -> Log.e(TAG, "Error saving cache " + code, e));

    }


    private void deleteAllCaches() {
        cacheCollection.get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot) {
                        doc.getReference().delete();
                    }
                    Toast.makeText(requireContext(),
                            "All caches deleted",
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting caches", e);
                    Toast.makeText(requireContext(),
                            "Error deleting caches",
                            Toast.LENGTH_LONG).show();
                });
    }

    private class NearestCachesCallback extends UrlRequest.Callback {

        private final StringBuilder responseBuilder = new StringBuilder();

        @Override
        public void onResponseStarted(UrlRequest request, UrlResponseInfo info) {
            Log.i(TAG, "onResponseStarted method called.");
            // You should call the request.read() method before the request can be
            // further processed. The following instruction provides a ByteBuffer object
            // with a capacity of 102400 bytes for the read() method. The same buffer
            // with data is passed to the onReadCompleted() method.
            request.read(ByteBuffer.allocateDirect(102400));
        }

        @Override
        public void onReadCompleted(UrlRequest request, UrlResponseInfo info, ByteBuffer byteBuffer) {
            byteBuffer.flip();
            byte[] bytes = new byte[byteBuffer.remaining()];
            byteBuffer.get(bytes);
            String chunk = new String(bytes, StandardCharsets.UTF_8);
            responseBuilder.append(chunk);

            byteBuffer.clear();
            request.read(byteBuffer);
        }

        @Override
        public void onSucceeded(UrlRequest request, UrlResponseInfo info) {
            String response = responseBuilder.toString();
            Log.i(TAG, "Nearest response: " + response);

            try {
                JSONObject json = new JSONObject(response);
                JSONArray resultsArray = json.getJSONArray("results"); // list of cache codes

                for (int i = 0; i < resultsArray.length(); i++) {
                    String code = resultsArray.getString(i);
                    fetchGeocacheDetails(code);
                }

                runOnUiThreadSafe(() ->
                        Toast.makeText(requireContext(),
                                "Downloading details for " + resultsArray.length() + " caches",
                                Toast.LENGTH_LONG).show()
                );

            } catch (JSONException e) {
                Log.e(TAG, "Error parsing nearest response", e);
            }
        }

        @Override
        public void onFailed(UrlRequest request, UrlResponseInfo info, CronetException error) {
            Log.e(TAG, "Nearest request failed", error);
            runOnUiThreadSafe(() ->
                    Toast.makeText(requireContext(),
                            "Nearest API failed",
                            Toast.LENGTH_LONG).show()
            );
        }

        @Override
        public void onRedirectReceived(UrlRequest request,
                                       UrlResponseInfo info,
                                       String newLocationUrl) throws Exception {
            request.followRedirect();
        }

    }

    private class GeocacheDetailsCallback extends UrlRequest.Callback {

        private final String cacheCode;
        private final StringBuilder responseBuilder = new StringBuilder();

        GeocacheDetailsCallback(String cacheCode) {
            this.cacheCode = cacheCode;
        }

        @Override
        public void onResponseStarted(UrlRequest request, UrlResponseInfo info) {
            request.read(ByteBuffer.allocateDirect(10240));
        }

        @Override
        public void onReadCompleted(UrlRequest request, UrlResponseInfo info, ByteBuffer byteBuffer) {
            byteBuffer.flip();
            byte[] bytes = new byte[byteBuffer.remaining()];
            byteBuffer.get(bytes);
            String chunk = new String(bytes, StandardCharsets.UTF_8);
            responseBuilder.append(chunk);

            byteBuffer.clear();
            request.read(byteBuffer);
        }

        @Override
        public void onSucceeded(UrlRequest request, UrlResponseInfo info) {
            String response = responseBuilder.toString();
            Log.i(TAG, "Geocache " + cacheCode + " response: " + response);

            try {
                JSONObject json = new JSONObject(response);
                saveCacheToFirestore(json);
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing geocache " + cacheCode, e);
            }
        }

        @Override
        public void onFailed(UrlRequest request, UrlResponseInfo info, CronetException error) {
            Log.e(TAG, "Geocache request failed for " + cacheCode, error);
        }

        @Override
        public void onRedirectReceived(UrlRequest request,
                                       UrlResponseInfo info,
                                       String newLocationUrl) throws Exception {
            request.followRedirect();
        }

    }

    private void runOnUiThreadSafe(Runnable r) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(r);
        }
    }


}
