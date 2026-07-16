package lk.lifesystemsinc.agrospotfarmer.fragment;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentAddProductBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;
import lk.lifesystemsinc.agrospotfarmer.model.HarvestingLocation;
import lk.lifesystemsinc.agrospotfarmer.model.Product;
import lk.lifesystemsinc.agrospotfarmer.model.ProductStatus;


public class AddProductFragment extends Fragment {

    private ProgressDialog progressDialog;

    /// to get location

    private double currentLatitude;
    private double currentLongitude;
    private String currentAddress;

    private String currentCity;

    /// to get location

    private FusedLocationProviderClient fusedLocationProviderClient;

    //for image picker

    private ActivityResultLauncher<PickVisualMediaRequest> imagePickerLauncher; ///for choose the image we create the activity

    private Uri ProductImageUri; ///for store image location

    //for image picker

    //define the binding

    private FragmentAddProductBinding addProductBinding;

    //define the binding

    public AddProductFragment() {
        // Required empty public constructor
    }


    ///for activities

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

       imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), ImageUri->{ /// set up the launcher

           if (ImageUri != null) {

               /// if uri not null

            ProductImageUri = ImageUri;

            /// get the id in image view design and set the image

            addProductBinding.productImgIconId.setImageURI(ProductImageUri);

           }else{

               Log.d("PhotoPicker","No media selected"); ///if no photo select and back

           }

       });

       /// for get the location

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());

       /// for get the location

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        addProductBinding = FragmentAddProductBinding.inflate(inflater,container,false); ///inflate mean xml(layout) file convert to the actual view object

        return addProductBinding.getRoot(); ///get the parent layout and set it

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        setUpTotalCalculation();

        setUpDatePicker();

        /// for image picker

        addProductBinding.productImgCardId.setOnClickListener(selectImageView -> {

            imagePickerLauncher.launch(new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()); ///show image only in the gallery

        });

        /// when click the location field

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        addProductBinding.addProductProductSellingLocationId.setOnClickListener( onClick -> {

            /// when click

            getLastLocation();

        });

        /// when click the location field

        /// add product btn click

        addProductBinding.addProductBtnId.setOnClickListener( pressBtn -> {

            uploadProductDate(pressBtn.getContext());

        });

        /// add product btn click

    }

    /// for date selecting

    private void setUpDatePicker() {

        addProductBinding.harvestingDateEditTextId.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                MaterialDatePicker<Long> HarvestDatePicker = MaterialDatePicker.Builder.datePicker().setTitleText("Select date").setSelection(MaterialDatePicker.todayInUtcMilliseconds()).build(); ///get the material date picker(calender)

                HarvestDatePicker.addOnPositiveButtonClickListener(selection -> {

                    String HarvestDateString = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(selection)); ///get the local date

                    addProductBinding.harvestingDateEditTextId.setText(HarvestDateString); ///set the local date to the harvest date text field

                });

                HarvestDatePicker.show(getChildFragmentManager(), "DATE_PICKER");

            }

        });

    }

    /// for date selecting

    /// for setup the total calculate auto

    private void setUpTotalCalculation () {

        TextWatcher totalTextWatcher = new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {

                calculateTotal(); ///call the total calculate method

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {



            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {



            }
        };

        addProductBinding.addProductProductQuantityId.addTextChangedListener(totalTextWatcher);
        addProductBinding.addProductProductPricePreKiloId.addTextChangedListener(totalTextWatcher);

    }

    private void calculateTotal () {

        /// calculate the total

        String productQty = addProductBinding.addProductProductQuantityId.getText().toString().trim();

        String productPricePerKilo = addProductBinding.addProductProductPricePreKiloId.getText().toString().trim();

        /// calculate the

        if (!productQty.isEmpty() && !productPricePerKilo.isEmpty()) {

            /// check if the fields are not empty

            try {

                double productQuantity = Double.parseDouble(productQty);

                double pricePerKilo = Double.parseDouble(productPricePerKilo);

                double productTotal = productQuantity * pricePerKilo; ///product total

                addProductBinding.addProductProductTotalPriceId.setText(String.valueOf(productTotal)); ///set product total in text field

            }catch (NumberFormatException exception) {

                addProductBinding.addProductProductTotalPriceId.setText("0");

            }

            /// check if the fields are not empty

        }else{

            addProductBinding.addProductProductTotalPriceId.setText(""); ///empty fields

        }

    }

    /// for setup the total calculate auto

    /// for get the location

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {

        if (isGranted) {

            getLastLocation();

        }else{

            AlertHelper.showError(getContext(), "Permission Denied", "Location permission denied");

        }

    });

    private void getLastLocation () {

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            /// check if the permission are granted

            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);

            return;

        }

        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {

            if (location != null) {

                /// if location not null

                currentLatitude = location.getLatitude(); ///get the latitude
                currentLongitude = location.getLongitude(); ///get the longitude

                /// check the city form latitude and longitude

                getAddressFromLocation(currentLatitude, currentLongitude);

                /// check the city form latitude and longitude

            }

        });

    }

    private void getAddressFromLocation(double currentLatitude, double currentLongitude) {

        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());

        try {

            List<Address> addresses = geocoder.getFromLocation(currentLatitude, currentLongitude, 1);

            if (addresses != null && !addresses.isEmpty()) {

                /// if address not empty and set

                Address address = addresses.get(0);

                currentAddress = address.getAddressLine(0); ///get teh full address

                currentCity = address.getLocality(); ///get the city name

                /// if no city get the subAdminArea area

                if (currentCity == null) {

                    currentCity = address.getSubAdminArea();

                }

                /// set the address in the field

                addProductBinding.addProductProductSellingLocationId.setText(currentAddress);

                /// if no city get the subAdminArea area

            }

        }catch (IOException exception){

            Log.e("Lcoation Error", "Geocoder failed", exception);

        }

    }

    /// for get the location

    /// for upload product data

    private void uploadProductDate (Context context) {

        String productName = addProductBinding.addProductProductNameId.getText().toString().trim();

        ///get the farmer

        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid(); ///get the user id

        String currentEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        ///get the farmer

        if (ProductImageUri == null) {

            AlertHelper.showError(context, "Add Product", "Please select a product image");

            return;

        }

        if (productName.isEmpty()) {

            addProductBinding.addProductProductNameId.setError("Please fill the product name field");

            return;

        }

        /// progressDialog start

        progressDialog = new ProgressDialog(getContext());

        progressDialog.setMessage("Saving product.....");
        progressDialog.setCancelable(false);
        progressDialog.show();

        /// progressDialog start

        /// for upload image in firebase storage

        String imageFileName = "products/" + java.util.UUID.randomUUID().toString() + ".jpg";
        com.google.firebase.storage.StorageReference storageReference = com.google.firebase.storage.FirebaseStorage.getInstance().getReference(imageFileName);

        storageReference.putFile(ProductImageUri).addOnSuccessListener(taskSnapshot -> {

            storageReference.getDownloadUrl().addOnSuccessListener(uri -> {

                String imageUrl = uri.toString();

                /// farmer add

                FirebaseFirestore.getInstance().collection("farmer").document(currentUserId).get().addOnSuccessListener(onSuccess -> {

                    if (onSuccess.exists()) {

                        String randomId = java.util.UUID.randomUUID().toString();
                        String farmerName = onSuccess.getString("farmerUserName");
                        String farmerMobile = onSuccess.getString("farmerMobileNumber");

                        Farmer farmer = new Farmer();
                        farmer.setFarmerId(currentUserId);
                        farmer.setFarmerEmailAddress(currentEmail);
                        farmer.setFarmerUserName(farmerName);
                        farmer.setFarmerMobileNumber(farmerMobile);

                        HarvestingLocation location = new HarvestingLocation();

                        location.setHarvestingLocationId(randomId);
                        location.setAddress(currentAddress);
                        location.setLatitude(currentLatitude);
                        location.setLongitude(currentLongitude);
                        location.setCityName(currentCity);

                        /// product status

                        ProductStatus productStatus = new ProductStatus();

                        productStatus.setpStatusId("1");
                        productStatus.setpStatusName("Available");

                        /// products

                        Product product = new Product();

                        product.setProductId(randomId);
                        product.setProductName(productName);
                        product.setProductQuantity(Double.parseDouble(addProductBinding.addProductProductQuantityId.getText().toString()));
                        product.setProductPricePerKilo(Double.parseDouble(addProductBinding.addProductProductPricePreKiloId.getText().toString()));
                        product.setProductPriceTotal(Double.parseDouble(addProductBinding.addProductProductTotalPriceId.getText().toString()));
                        product.setProductHarvestingDate(addProductBinding.harvestingDateEditTextId.getText().toString());
                        product.setImageUrl(imageUrl);
                        product.setHarvestingLocation(location);
                        product.setProductStatus(productStatus);
                        product.setFarmer(farmer);

                        FirebaseFirestore.getInstance().collection("product").document(product.getProductId()).set(product).addOnSuccessListener(productAdd -> {

                            progressDialog.dismiss(); ///hide the progress dialog

                            AlertHelper.showSuccess(context, "Add Product", "Product adding successfully");

                            /// if successfully add go back

                            getParentFragmentManager().popBackStack();

                        }).addOnFailureListener(onFail -> {

                            progressDialog.dismiss();

                            AlertHelper.showSuccess(context, "Add Product", "Product adding failed");

                            Log.e("Firestore Error", onFail.getMessage());

                        });

                        /// products

                    }

                });

                /// farmer add

            });

        }).addOnFailureListener(onFail -> {

            progressDialog.dismiss();

            AlertHelper.showSuccess(context, "Add Product", "Product adding failed");

            Log.e("Firestore Error", onFail.getMessage());

        });

        /// for upload image in firebase storage

    }

    /// for upload product data


}