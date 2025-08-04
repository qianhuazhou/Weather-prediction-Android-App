package edu.uiuc.cs427app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toolbar;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import java.io.IOException;
import java.util.List;
import java.util.Locale;


/**
 * Activity that displays a Google Map with a marker at a specific location.
 * <p>
 * The location is passed via Intent extras, including the city name, latitude, and longitude.
 * A marker is added to the map, and the camera zooms to that location.
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private  String city;
    private double latitude;
    private double longitude;

    /**
     * Initializes the activity and sets up the Google Map fragment.
     * Retrieves the city name and coordinates from the intent.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                           being shut down, this contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps); // Ensure this matches your XML filename

        // getting the city ,longitude and latitude from the intent
        city = getIntent().getStringExtra("locationName");
        latitude = getIntent().getDoubleExtra("latitude", 0.0);
        longitude = getIntent().getDoubleExtra("longitude", 0.0);

        // Enable the Up (back) arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true); // Optional
        }

        // Initialize the map fragment
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    /**
     * Called when the Google Map is ready to be used.
     * Adds a marker at the provided latitude and longitude, and zooms in on the location.
     *
     * @param googleMap The GoogleMap object provided by the callback.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Enable built-in zoom controls
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Optional: Enable zoom gestures (pinch to zoom)
        mMap.getUiSettings().setZoomGesturesEnabled(true);

        //getting the latLan object to draw/position on the map
        LatLng cityLocation = new LatLng(latitude, longitude);
        mMap.addMarker(new MarkerOptions().position(cityLocation).title(city +"," +latitude+"," +longitude ));

        //moves and zooms the Google Map camera to a
        // specific latitude and longitude with Zoom Level 12
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(cityLocation, 12));

    }


    /**
     * Handles the action bar's up/back button.
     *
     * @param item The selected menu item.
     * @return true if the item was handled, false otherwise.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // Navigate back when the up arrow is pressed
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}


