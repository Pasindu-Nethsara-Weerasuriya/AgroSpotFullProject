package lk.lifesystemsinc.agrospotfarmer.activity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.ActivityMainBinding;
import lk.lifesystemsinc.agrospotfarmer.fragment.AddProductFragment;
import lk.lifesystemsinc.agrospotfarmer.fragment.HomeFragment;
import lk.lifesystemsinc.agrospotfarmer.fragment.OrdersFragment;
import lk.lifesystemsinc.agrospotfarmer.fragment.ProductsFragment;
import lk.lifesystemsinc.agrospotfarmer.fragment.ProfileFragment;
import lk.lifesystemsinc.agrospotfarmer.fragment.WalletFragment;
import lk.lifesystemsinc.agrospotfarmer.manager.UserManager;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;

public class MainActivity extends AppCompatActivity {

    //define the binding

    private ActivityMainBinding mainBinding;

    //define the binding

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        ///  set the binding

        mainBinding = ActivityMainBinding.inflate(getLayoutInflater()); ///inflate mean xml(layout) file convert to the actual view object

        setContentView(mainBinding.getRoot()); ///get the parent layout and set it


        ///  set the binding

        /// check the user is loged

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {

            /// if in

            fetchUserData();

        }else{

            Intent goToLogin = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(goToLogin);
            finish();
            return;

        }

        /// check the user is loged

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

                }else if (menuItemId == R.id.product_listing_nav_id){

                    selectedFragment = new AddProductFragment();

                    setCheckedFragmentsLabelId(R.id.product_listing_nav_id);

                    setFragmentChangeToastLabel("Add Products");

                }else if (menuItemId == R.id.my_products_nav_id) {

                    selectedFragment = new ProductsFragment();

                    setCheckedFragmentsLabelId(R.id.my_products_nav_id);

                    setFragmentChangeToastLabel("Products");

                } else if (menuItemId == R.id.my_orders_nav_id) {

                    selectedFragment = new OrdersFragment();

                    setCheckedFragmentsLabelId(R.id.my_orders_nav_id);

                    setFragmentChangeToastLabel("Orders");

                } else if (menuItemId == R.id.my_wallet_nav_id) {

                    selectedFragment = new WalletFragment();

                    setCheckedFragmentsLabelId(R.id.my_wallet_nav_id);

                    setFragmentChangeToastLabel("Wallet");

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

                if (currentFragment instanceof  HomeFragment) {

                    setCheckedFragmentsLabelId(R.id.home_nav_id);

                    setFragmentChangeToastLabel("Home");

                } else if (currentFragment instanceof AddProductFragment) {

                    setCheckedFragmentsLabelId(R.id.product_listing_nav_id);

                    setFragmentChangeToastLabel("Add Products");

                } else if (currentFragment instanceof ProductsFragment) {

                    setCheckedFragmentsLabelId(R.id.my_products_nav_id);

                    setFragmentChangeToastLabel("Products");

                } else if (currentFragment instanceof OrdersFragment) {

                    setCheckedFragmentsLabelId(R.id.my_orders_nav_id);

                    setFragmentChangeToastLabel("Orders");

                } else if (currentFragment instanceof WalletFragment) {

                    setCheckedFragmentsLabelId(R.id.my_wallet_nav_id);

                    setFragmentChangeToastLabel("Wallet");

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

    }

    //method for change fragment

    public void loadFragment(Fragment fragment) { /// for load fragment

        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container_id, fragment) /// get the framer layout from id
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE).addToBackStack(null).commit(); /// set the animation and add backstack

    }

    private void setCheckedFragmentsLabelId(@IdRes int menuItem){ /// for change the menu icons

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

        params.setMargins(50, 0,50,40);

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

        FirebaseFirestore.getInstance().collection("farmer").document(userId).get().addOnSuccessListener(onSuccess -> {

            if (onSuccess.exists()) {

                Farmer farmer = onSuccess.toObject(Farmer.class);

                /// save user in the singleton

                UserManager.getInstance().setCurrentUser(farmer);

            }

        });

    }

    /// method for get user data


}