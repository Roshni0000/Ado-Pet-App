package com.example.petadoption.activities;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import com.example.petadoption.R;

public class MapActivity extends AppCompatActivity {

    private static final String TAG = "MapActivity";
    private static final double SEARCH_RADIUS_METERS = 20000; // 20 km
    private MapView map;
    private GeoPoint cityPoint;
    private String cityName;
    private OkHttpClient client = new OkHttpClient();
    private InfoWindow openInfoWindow; // Track open info window

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(), getPreferences(MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getApplicationContext().getPackageName());

        setContentView(R.layout.activity_map);

        Toolbar toolbar = findViewById(R.id.map_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        cityName = getIntent().getStringExtra("city");
        if (cityName == null || cityName.equalsIgnoreCase("Panvel")) cityName = "Mumbai";

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Pet Centers in " + cityName);
        }

        map = findViewById(R.id.mapView);
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);
        map.setTileSource(new XYTileSource(
                "Carto Voyager",
                0, 20, 256, ".png",
                new String[]{"https://basemaps.cartocdn.com/rastertiles/voyager/"},
                "© OpenStreetMap contributors © CARTO"
        ));

        cityPoint = getCityCoordinates(cityName);
        map.getController().setCenter(cityPoint);
        map.getController().setZoom(12.0);

        fetchPetCenters(cityPoint);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Added Pune and Hyderabad here
    private GeoPoint getCityCoordinates(String cityName) {
        switch (cityName.trim().toLowerCase()) {
            case "mumbai": return new GeoPoint(19.0760, 72.8777);
            case "delhi": return new GeoPoint(28.6139, 77.2090);
            case "bangalore": return new GeoPoint(12.9716, 77.5946);
            case "chennai": return new GeoPoint(13.0827, 80.2707);
            case "kolkata": return new GeoPoint(22.5726, 88.3639);
            case "pune": return new GeoPoint(18.5204, 73.8567);
            case "hyderabad": return new GeoPoint(17.3850, 78.4867);
            default: return new GeoPoint(19.0760, 72.8777); // fallback to Mumbai
        }
    }

    private void fetchPetCenters(GeoPoint centerPoint) {
        String query = "[out:json][timeout:25];" 
                + "("
                + "node[\"shop\"=\"pet\"](around:" + SEARCH_RADIUS_METERS + "," + centerPoint.getLatitude() + "," + centerPoint.getLongitude() + ");"
                + "node[\"amenity\"=\"animal_shelter\"](around:" + SEARCH_RADIUS_METERS + "," + centerPoint.getLatitude() + "," + centerPoint.getLongitude() + ");"
                + "way[\"shop\"=\"pet\"](around:" + SEARCH_RADIUS_METERS + "," + centerPoint.getLatitude() + "," + centerPoint.getLongitude() + ");"
                + "way[\"amenity\"=\"animal_shelter\"](around:" + SEARCH_RADIUS_METERS + "," + centerPoint.getLatitude() + "," + centerPoint.getLongitude() + ");"
                + ");out center;";

        String url = "https://overpass-api.de/api/interpreter?data=" + query;

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", getApplicationContext().getPackageName())
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "Overpass API failed: " + e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) return;

                try {
                    JSONObject json = new JSONObject(response.body().string());
                    JSONArray elements = json.getJSONArray("elements");

                    List<GeoPoint> points = new ArrayList<>();
                    points.add(cityPoint);

                    Drawable pawIcon = getScaledPawIcon();

                    for (int i = 0; i < elements.length(); i++) {
                        JSONObject obj = elements.getJSONObject(i);
                        double lat, lon;

                        if (obj.has("lat") && obj.has("lon")) {
                            lat = obj.getDouble("lat");
                            lon = obj.getDouble("lon");
                        } else if (obj.has("center")) {
                            JSONObject c = obj.getJSONObject("center");
                            lat = c.getDouble("lat");
                            lon = c.getDouble("lon");
                        } else continue;

                        JSONObject tags = obj.optJSONObject("tags");
                        if (tags == null || !tags.has("name")) continue; // Skip unnamed nodes

                        String name = tags.getString("name");
                        String shop = tags.optString("shop", "");
                        String amenity = tags.optString("amenity", "");

                        if (!("pet".equals(shop) || "animal_shelter".equals(amenity))) continue;

                        String lname = name.toLowerCase();
                        if (lname.contains("hospital") || lname.contains("clinic") || lname.contains("chemist") ||
                                lname.contains("drugist") || lname.contains("gaushala") || lname.contains("cow shelter") ||
                                lname.contains("veterinary") || lname.contains("vet")) continue;

                        GeoPoint point = new GeoPoint(lat, lon);
                        points.add(point);

                        final GeoPoint finalPoint = point;
                        final String finalName = name;
                        final Drawable finalIcon = pawIcon;

                        runOnUiThread(() -> {
                            Marker marker = new Marker(map);
                            marker.setPosition(finalPoint);
                            marker.setTitle(finalName);
                            if (finalIcon != null) {
                                marker.setIcon(finalIcon);
                                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                            }
                            marker.setOnMarkerClickListener((m, mapView) -> {
                                if (openInfoWindow != null) openInfoWindow.close();
                                openInfoWindow = m.getInfoWindow();
                                m.showInfoWindow();
                                return true;
                            });
                            marker.setInfoWindow(new CustomInfoWindow(map, finalName, "Pet Center"));
                            map.getOverlays().add(marker);
                        });
                    }

                    runOnUiThread(() -> zoomToAllMarkers(points));

                } catch (Exception e) {
                    Log.e(TAG, "Parse error: " + e.getMessage());
                }
            }
        });
    }

    private Drawable getScaledPawIcon() {
        try {
            Drawable drawable = ContextCompat.getDrawable(this, R.drawable.ic_paw_location);
            if (drawable == null) return null;

            Bitmap bitmap;
            if (drawable instanceof BitmapDrawable) {
                bitmap = ((BitmapDrawable) drawable).getBitmap();
            } else {
                int size = (int) (40 * getResources().getDisplayMetrics().density);
                bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                drawable.draw(canvas);
            }

            int iconSize = (int) (40 * getResources().getDisplayMetrics().density);
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, iconSize, iconSize, true);
            return new BitmapDrawable(getResources(), scaled);
        } catch (Exception e) {
            Log.e(TAG, "Failed to load paw icon", e);
            return null;
        }
    }

    private void zoomToAllMarkers(List<GeoPoint> points) {
        if (points.size() > 1) {
            double north = points.stream().mapToDouble(GeoPoint::getLatitude).max().orElse(cityPoint.getLatitude());
            double south = points.stream().mapToDouble(GeoPoint::getLatitude).min().orElse(cityPoint.getLatitude());
            double east = points.stream().mapToDouble(GeoPoint::getLongitude).max().orElse(cityPoint.getLongitude());
            double west = points.stream().mapToDouble(GeoPoint::getLongitude).min().orElse(cityPoint.getLongitude());

            BoundingBox box = new BoundingBox(north, east, south, west);
            map.zoomToBoundingBox(box, true, 100);
        } else {
            map.getController().setCenter(cityPoint);
            map.getController().setZoom(12.0);
        }
    }

    private class CustomInfoWindow extends InfoWindow {
        private final String title;
        private final String description;

        public CustomInfoWindow(MapView mapView, String title, String description) {
            super(R.layout.custom_info_window, mapView);
            this.title = title;
            this.description = description;
        }

        @Override
        public void onOpen(Object item) {
            android.widget.TextView titleView = mView.findViewById(R.id.infoWindowTitle);
            android.widget.TextView descView = mView.findViewById(R.id.infoWindowDescription);

            if (titleView != null) titleView.setText(title);
            if (descView != null) descView.setText(description);
        }

        @Override
        public void onClose() {}
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_down);
    }
}
