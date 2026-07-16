package lk.lifesystemsinc.agrospot.activity;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.databinding.ActivityMainBinding;
import lk.lifesystemsinc.agrospot.fragment.HomeFragment;
import lk.lifesystemsinc.agrospot.fragment.InvoiceFragment;
import lk.lifesystemsinc.agrospot.fragment.MyOrdersFragment;
import lk.lifesystemsinc.agrospot.fragment.ProductsFragment;
import lk.lifesystemsinc.agrospot.fragment.ProfileFragment;
import lk.lifesystemsinc.agrospot.helpers.DatabaseHelper;
import lk.lifesystemsinc.agrospot.manager.UserManager;
import lk.lifesystemsinc.agrospot.model.Buyer;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private float acceleration;
    private float currentAcceleration;
    private float lastAcceleration;
    private static final int SHAKE_THRESHOLD = 12;
    //define the binding
    private ActivityMainBinding mainBinding;
    //define the binding

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        Log.i("AgroSPot01: ", "Main activity call");

        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            getWindow().getDecorView().setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);

        }

        EdgeToEdge.enable(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { ///if version is up to 13

            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);

            }

        }

        ///  set the binding

        mainBinding = ActivityMainBinding.inflate(getLayoutInflater()); ///inflate mean xml(layout) file convert to the actual view object

        setContentView(mainBinding.getRoot()); ///get the parent layout and set it

        /// check if the user is loged

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {

            /// if in

            fetchUserData();

        } else {

            Intent intent = new Intent(MainActivity.this, LoginActivity.class); ///send to login
            startActivity(intent);
            finish();
            return;

        }

        /// check if the user is loged

        ///  set the binding

        /// get the bottom nav and load fragment

        if (savedInstanceState == null) { /// onlye when app load first time show the home

            loadFragment(new HomeFragment()); ///set the home fragment

        }

        mainBinding.bottomNavId.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                Fragment selectedFragment = null; ///nul when starting

                int menuItemId = menuItem.getItemId(); ///get the menu item id

                if (menuItemId == R.id.home_nav_id) {

                    selectedFragment = new HomeFragment();

                    setCheckedFragmentsLabelId(R.id.home_nav_id);

                    setFragmentChangeToastLabel("Home");

                } else if (menuItemId == R.id.my_products_nav_id) {

                    selectedFragment = new ProductsFragment();

                    setCheckedFragmentsLabelId(R.id.my_products_nav_id);

                    setFragmentChangeToastLabel("Products");

                } else if (menuItemId == R.id.my_orders_nav_id) {

                    selectedFragment = new MyOrdersFragment();

                    setCheckedFragmentsLabelId(R.id.my_orders_nav_id);

                    setFragmentChangeToastLabel("Orders");

                } else if (menuItemId == R.id.my_invoices_nav_id) {

                    selectedFragment = new InvoiceFragment();

                    setCheckedFragmentsLabelId(R.id.my_invoices_nav_id);

                    setFragmentChangeToastLabel("Invoices");

                } else if (menuItemId == R.id.user_profile_nav_id) {

                    selectedFragment = new ProfileFragment();

                    setCheckedFragmentsLabelId(R.id.user_profile_nav_id);

                    setFragmentChangeToastLabel("Profile");

                }

                if (selectedFragment != null) {

                    loadFragment(selectedFragment);

                    return true;

                }

                return false;

            }

        });

        ///check the current in fragment

        getSupportFragmentManager().addOnBackStackChangedListener(new FragmentManager.OnBackStackChangedListener() {
            @Override
            public void onBackStackChanged() {

                Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container_id); ///get the current in fragment

                if (currentFragment instanceof HomeFragment) {

                    setCheckedFragmentsLabelId(R.id.home_nav_id);

                    setFragmentChangeToastLabel("Home");

                } else if (currentFragment instanceof ProductsFragment) {

                    setCheckedFragmentsLabelId(R.id.my_products_nav_id);

                    setFragmentChangeToastLabel("Products");

                } else if (currentFragment instanceof ProductsFragment) {

                    setCheckedFragmentsLabelId(R.id.my_products_nav_id);

                    setFragmentChangeToastLabel("Products");

                } else if (currentFragment instanceof MyOrdersFragment) {

                    setCheckedFragmentsLabelId(R.id.my_orders_nav_id);

                    setFragmentChangeToastLabel("Orders");

                } else if (currentFragment instanceof InvoiceFragment) {

                    setCheckedFragmentsLabelId(R.id.my_invoices_nav_id);

                    setFragmentChangeToastLabel("Invoices");

                } else if (currentFragment instanceof ProfileFragment) {

                    setCheckedFragmentsLabelId(R.id.user_profile_nav_id);

                    setFragmentChangeToastLabel("Profile");

                }

            }

        });

        ///check the current in fragment

        /// get the bottom nav and load fragment

        /// logout method

        findViewById(R.id.headerLogoutBtnId).setOnClickListener(onClick -> {

            new AlertDialog.Builder(MainActivity.this).setTitle("Logout").setMessage("Are you sure you want to logout").setPositiveButton("Yes, Logout", (dialog, which) -> {

                FirebaseAuth.getInstance().signOut(); ///log out from firebase

                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();

                Toast.makeText(MainActivity.this, "Logout successfully", Toast.LENGTH_SHORT).show();

            }).setNegativeButton("Cancel", null).show();

        });

        /// logout method

        /// push notification

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(tokeReceived -> {

            if (!tokeReceived.isSuccessful()) {

                /// if not token received

                Log.w("AgroSpotMesageNotification", "Fetch registration token failed", tokeReceived.getException());

                return;

            }

            String FCMToken = tokeReceived.getResult(); ///get the token

            /// update the firestore buyer  from token id

            String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid(); ///get the curent user

            if (currentUserId != null) {

                FirebaseFirestore.getInstance().collection("buyer").document(currentUserId).update("fcmToken", FCMToken);

            } else {

                Snackbar.make(mainBinding.getRoot(), "Please login to Account", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

            }

        });

        /// push notification

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensorManager.registerListener(this, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_NORMAL);

        acceleration = 10f;
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;

    }

    //method for change fragment

    /// for sensor controll
    @Override
    public void onSensorChanged(SensorEvent event) {

        float x = event.values[0];

        float y = event.values[1];

        float z = event.values[2];

        lastAcceleration = currentAcceleration;

        currentAcceleration = (float) Math.sqrt(x * x + y * y + z * z);

        float delta = Math.abs(currentAcceleration - lastAcceleration);

        acceleration = acceleration * 0.9f + delta;

        if (acceleration > 12) {

            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container_id); ///when phone shake get the container id and go to home

            if (currentFragment != null && !(currentFragment instanceof HomeFragment)) {

                acceleration = 0;

                new Handler(Looper.getMainLooper()).post(() -> {

                    loadFragment(new HomeFragment());

                    setCheckedFragmentsLabelId(R.id.home_nav_id);

                    Log.i("AgroSpotShake", "Device Shaked! Returning to Home.");

                });

            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {

        super.onResume();

        sensorManager.registerListener(this, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_NORMAL);

    }

    @Override
    protected void onPause() {

        sensorManager.unregisterListener(this);

        super.onPause();

    }

    /// for sensor controll

    /// for map location show

    public void showLocationOnMap(double latitude, double longitude, String label) {
        /// load home fragment
        HomeFragment homeFragment = new HomeFragment();

        Bundle bundle = new Bundle(); ///send data through bundle

        bundle.putDouble("target_lat", latitude);

        bundle.putDouble("target_lng", longitude);

        bundle.putString("target_label", label);

        homeFragment.setArguments(bundle);

        /// chancge the fragment and set the bottom nav
        loadFragment(homeFragment);

        setCheckedFragmentsLabelId(R.id.home_nav_id);
    }

    /// for map location show

    public void loadFragment(Fragment fragment) { /// for load fragment

        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container_id, fragment).setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE).addToBackStack(null).commit(); /// get the framer layout from id.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE).addToBackStack(null).commit(); /// set the animation and add backstack

    }

    private void setCheckedFragmentsLabelId(@IdRes int menuItem) { /// for change the menu icons

        mainBinding.bottomNavId.getMenu().findItem(menuItem).setChecked(true);

    }

    private void setFragmentChangeToastLabel(String labelName) { /// for change the label names

        //Toast.makeText(MainActivity.this, labelName, Toast.LENGTH_SHORT).show();

        Snackbar snackbar = Snackbar.make(mainBinding.getRoot(), labelName, Snackbar.LENGTH_SHORT);

        snackbar.setAnchorView(mainBinding.bottomNavId); ///show the toast top of the bottom nav not in

        //change the snack bar shape

        android.view.View snackBarView = snackbar.getView();

        snackBarView.setBackgroundResource(R.drawable.shape_bg_snackbar); ///change the bg

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) snackBarView.getLayoutParams(); ///get the layout params for change widh and height etc..

        params.setMargins(50, 0, 50, 40);

        params.width = ViewGroup.LayoutParams.WRAP_CONTENT; ///set the width like the text sizes

        snackBarView.setLayoutParams(params); ///set the params

        TextView textView = snackBarView.findViewById(android.R.id.message);

        if (textView == null) {

            textView = snackBarView.findViewById(android.R.id.message);

        }

        if (textView != null) {

            textView.setTextColor(Color.WHITE);

            textView.setTextAlignment(android.view.View.TEXT_ALIGNMENT_CENTER);

            textView.setTypeface(Typeface.DEFAULT_BOLD);

        }

        snackbar.show();

    }

    //method for change fragment

    /// method for get user data
    private void fetchUserData() {

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid(); ///get the current user user id

        FirebaseFirestore.getInstance().collection("buyer").document(userId).get().addOnSuccessListener(onSuccess -> {

            if (onSuccess.exists()) {

                Buyer buyer = onSuccess.toObject(Buyer.class);

                /// save user in the singleton

                UserManager.getInstance().setUser(buyer);

            }

        });

    }

    /// method for get user data

    /// stop the map running in device when payment start

    public void prepareForPayment() {

        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container_id, new Fragment()).commitAllowingStateLoss(); ///remove the map and add the new blank fragment for hardware save

        new Thread(() -> {

            Glide.get(MainActivity.this).clearDiskCache();

        }).start();

        Glide.get(this).clearMemory();

        System.gc();
        Runtime.getRuntime().gc();

        Log.i("AgroSPotPayment", "RAM cleared and process isolated");

    }

    /// stop the map running in device when payment start

}