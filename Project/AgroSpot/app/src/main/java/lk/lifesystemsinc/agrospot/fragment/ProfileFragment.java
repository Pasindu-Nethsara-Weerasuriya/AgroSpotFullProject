package lk.lifesystemsinc.agrospot.fragment;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.databinding.FragmentProfileBinding;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.manager.UserManager;
import lk.lifesystemsinc.agrospot.model.Buyer;
import lk.lifesystemsinc.agrospot.model.BuyerLocation;

public class ProfileFragment extends Fragment {

    /// for location providers
    private double currentLatitude;
    private double currentLongitude;
    private String currentAddress;
    private String currentCity;

    private FusedLocationProviderClient fusedLocationProviderClient;

    /// for location providers

    private FragmentProfileBinding fragmentProfileBinding;
    private Buyer currentBuyer = UserManager.getInstance().getUser();

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        /// load the profile using binding
        fragmentProfileBinding = FragmentProfileBinding.inflate(inflater, container, false);

        return fragmentProfileBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        if (currentBuyer != null) {

            setUserDataToUI();

            if (currentBuyer.getBuyerLocation() != null) { /// if user already have location get that

                currentLatitude = currentBuyer.getBuyerLocation().getLatitude();
                currentLongitude = currentBuyer.getBuyerLocation().getLongitude();
                currentCity = currentBuyer.getBuyerLocation().getCityName();

            }

        }

        /// when udate

        fragmentProfileBinding.updateBuyerProfileBtnId.setOnClickListener(onClick -> {

            updateUserProfile(onClick.getContext());

        });

        /// when udate


        /// when location get click

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        fragmentProfileBinding.addBuyerLocationId.setOnClickListener(onClick -> {


            getBuyerLocation();

        });

        /// when location get click
    }

    private void setUserDataToUI() {

        fragmentProfileBinding.profileBuyerEmailAddress.setText(currentBuyer.getEmailAddress());

        fragmentProfileBinding.profileBuyerMobileNumber.setText(currentBuyer.getMobileNumber());

        fragmentProfileBinding.profileBuyerUserName.setText(currentBuyer.getUserName());

        /// if location not null show the address

        if (currentBuyer.getBuyerLocation() != null) {

            fragmentProfileBinding.addBuyerLocationId.setText(currentBuyer.getBuyerLocation().getAddress());

        }

        /// if location not null show the address

        fragmentProfileBinding.profileBuyerEmailAddress.setEnabled(false); ///email field disable for buyer
        fragmentProfileBinding.profileBuyerEmailAddress.setAlpha(0.7f);
    }

    /// for get location

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {

        if (isGranted) {

            getBuyerLocation(); ///call the method

        }else{

            Snackbar.make(fragmentProfileBinding.getRoot(), "Location permission denied", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

        }

    });

    private void getBuyerLocation() {

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);

            return;

        }

        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {

            if (location != null ) {

                ///if location hjave

                currentLatitude = location.getLatitude();
                currentLongitude = location.getLongitude();

                /// get the city from it

                getAddressFromLocation(currentLatitude, currentLongitude);

                /// get the city from it

            }

        });

    }

    private void getAddressFromLocation(double currentLatitude, double currentLongitude) {

        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocation(currentLatitude, currentLongitude, 1);

            if (addresses != null && !addresses.isEmpty()) {

                Address address = addresses.get(0);

                currentAddress = address.getAddressLine(0); ///get the full address

                currentCity = address.getLocality(); ///get the city name

                if (currentCity == null) {

                    /// if no city get teh sub area

                    currentCity = address.getSubAdminArea();

                }

                /// set address to the field

                fragmentProfileBinding.addBuyerLocationId.setText(currentAddress);

            }

        }catch (IOException exception){

            Log.e("AgroSpotLocation", "Location get failed", exception);

        }

    }

    /// for get location

    /// firebase update

    private void updateUserProfile(Context context) {

        String newName = fragmentProfileBinding.profileBuyerUserName.getText().toString().trim();

        String newMobile = fragmentProfileBinding.profileBuyerMobileNumber.getText().toString().trim();

        if (newName.isEmpty()) {

            fragmentProfileBinding.profileBuyerUserName.setError("Name is required field!");

            fragmentProfileBinding.profileBuyerUserName.requestFocus();

            return;
        }

        if (newMobile.isEmpty()) {

            fragmentProfileBinding.profileBuyerMobileNumber.setError("Mobile number is required field!");

            fragmentProfileBinding.profileBuyerMobileNumber.requestFocus();

            return;

        }

        currentBuyer.setUserName(newName);
        currentBuyer.setMobileNumber(newMobile);

        if (currentBuyer.getBuyerLocation() == null) {

            /// update the location
            currentBuyer.setBuyerLocation(new BuyerLocation());

        }

        /// get the buyer from auth

        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        /// get the buyer from auth

        if (firebaseUser != null) {

            /// if user in

            firebaseUser.updatePassword(newMobile).addOnCompleteListener(onComplete -> {

                if (onComplete.isSuccessful()) {

                    currentBuyer.getBuyerLocation().setAddress(currentAddress != null ? currentAddress : fragmentProfileBinding.addBuyerLocationId.getText().toString()); ///if already have the address get that or get the address from field

                    currentBuyer.getBuyerLocation().setLatitude(currentLatitude);

                    currentBuyer.getBuyerLocation().setLongitude(currentLongitude);

                    currentBuyer.getBuyerLocation().setCityName(currentCity);

                    /// save to firestore
                    FirebaseFirestore.getInstance().collection("buyer").document(currentBuyer.getBuyerId()).set(currentBuyer).addOnSuccessListener(onSuccess -> {

                        UserManager.getInstance().setUser(currentBuyer); ///update the data in singeleton

                        AlertHelper.showSuccess(context, "Updated", "Profile Updated Successfully!");

                    }).addOnFailureListener(exception -> {

                        AlertHelper.showError(context,"Update failed","Profile update failed, Please try again later");

                    });

                }else{

                    Log.e("update fail", "Error: " + onComplete.getException().getMessage());
                    AlertHelper.showError(context,"Update failed","Profile update failed, Logout and Login again to change mobile number");

                }

            });

        }

    }

    /// firebase update

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        fragmentProfileBinding = null; ///for stop memory leak

    }

}