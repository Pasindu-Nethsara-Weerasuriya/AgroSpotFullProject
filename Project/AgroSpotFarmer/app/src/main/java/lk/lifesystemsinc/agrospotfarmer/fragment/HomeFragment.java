package lk.lifesystemsinc.agrospotfarmer.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.model.Product;

public class HomeFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        /// initializing the gmap

        SupportMapFragment supportMapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.homeMapId);

        if (supportMapFragment != null) {

            supportMapFragment.getMapAsync(this);

        }

        return view;

        /// initializing the gmap

    }

    public void onMapReady (GoogleMap map){

        this.googleMap = map;

        googleMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Nullable

            @Override
            public View getInfoContents(@NonNull Marker marker) {

                return null;

            }

            @Nullable

            @Override
            public View getInfoWindow(@NonNull Marker marker) {

                View view = getLayoutInflater().inflate(R.layout.item_custom_info_map_window, null);

                TextView productName = view.findViewById(R.id.info_product_name);

                TextView productQty = view.findViewById(R.id.info_product_qty);

                productName.setText(marker.getTitle());

                productQty.setText(marker.getSnippet() +" "+ "Kg Available");

                return view;

            }

        });

        FirebaseFirestore.getInstance().collection("product").get().addOnSuccessListener(getProducts -> {

            List<LatLng> usedLocationsFarmers = new ArrayList<>(); ///map remember location

            for (QueryDocumentSnapshot queryDocumentSnapshot : getProducts) {

                Product product = queryDocumentSnapshot.toObject(Product.class);

                if (product.getHarvestingLocation() != null) {

                    double latitude = product.getHarvestingLocation().getLatitude();
                    double longitude = product.getHarvestingLocation().getLongitude();

                    LatLng positions = new LatLng(product.getHarvestingLocation().getLatitude(), product.getHarvestingLocation().getLongitude());

                    while (usedLocationsFarmers.contains(positions)) {

                        latitude += 0.000010;
                        longitude += 0.00010;

                        positions = new LatLng(latitude, longitude);

                    }

                    usedLocationsFarmers.add(positions);/// add the used locations in mao

                    googleMap.addMarker(new MarkerOptions().position(positions).title(product.getProductName()).snippet(String.format("%.1f",product.getProductQuantity())));

                }

            }

        });

        /// if product has location, zoom to that location

        checkSelectedLocation();

        /// if product has location, zoom to that location

    }

    /// if product has location, zoom to that location

    private void checkSelectedLocation () {

        if (getArguments() != null && getArguments().containsKey("lat")) {

            double latitude = getArguments().getDouble("lat"); ///get the latitude from product
            double longitude = getArguments().getDouble("lon"); ///longitude from product
            String productName = getArguments().getString("productName"); ///product name
            String productQty = getArguments().getString("productQty");

            LatLng  sellingLocation = new LatLng(latitude, longitude);

            Marker marker = googleMap.addMarker(new MarkerOptions().position(sellingLocation).title(productName).snippet(productQty).icon((BitmapDescriptorFactory.fromResource(R.drawable.ic_agrospot_location_1)))); ///set the marker as the product title

            if (marker != null) {

                /// after map zoom finish show the marker title

                marker.showInfoWindow();

            }

            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(sellingLocation, 15));

        }else{

            LatLng SriLanka = new LatLng(7.8731, 80.7718);
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(SriLanka, 7));

        }

    }

    /// if product has location, zoom to that location

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

}