package lk.lifesystemsinc.agrospotadmin.fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.adapter.FarmerAdapter;
import lk.lifesystemsinc.agrospotadmin.databinding.FragmentFarmersBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Farmer;

public class FarmersFragment extends Fragment {

    /// define the binding

    private FragmentFarmersBinding fragmentFarmersBinding;
    private FarmerAdapter farmerAdapter;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseAuth firebaseAuth;
    private List<Farmer> farmerList;

    /// define the binding

    /// define admin

    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();

    /// define admin

    public FarmersFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentFarmersBinding = FragmentFarmersBinding.inflate(inflater,container,false);

        return fragmentFarmersBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseFirestore = FirebaseFirestore.getInstance();

        farmerList = new ArrayList<>();
        farmerAdapter = new FarmerAdapter(farmerList, getContext());

        /// set the layout to fragment

        fragmentFarmersBinding.farmerRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext())); ///set layout to our linear layout

        fragmentFarmersBinding.farmerRecyclerViewId.setAdapter(farmerAdapter); ///set the farmers to that

        /// set the layout to fragment

        /// call teh farmer loading

        loadFarmers();

        /// call teh farmer loading

        /// for search

        fragmentFarmersBinding.searchInputfieldId.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable farmerName) {

                searchUsers(farmerName.toString());

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });

        /// for search


    }

    /// search filter

    private void searchUsers(String farmerName) {

        List<Farmer> filteredFarmerarmerList = new ArrayList<>();

        for (Farmer farmer : farmerList) {

            if (farmer.getFarmerUserName().toLowerCase().contains(farmerName.toLowerCase())){

                filteredFarmerarmerList.add(farmer);

            }

        }

        farmerAdapter.updateSearchFarmerList(filteredFarmerarmerList);

    }

    /// search filter

    private void loadFarmers() {

        if (currentAdmin != null) {

            /// if admin in get the farmesr

            firebaseFirestore.collection("farmer").addSnapshotListener((onSuccess, onError) -> {

                if (onError != null) {

                    /// if any error

                    AlertHelper.showError(getContext(),"Loading Failed!","Loadings farmers failed, Please try again later");


                }

                /// if no error

                if (!onSuccess.isEmpty()) {

                    /// if data have

                    farmerList.clear(); ///clear the list for duplicate
                    farmerList.addAll(onSuccess.toObjects(Farmer.class));
                    farmerAdapter.notifyDataSetChanged(); ///notify the adapter about change

                }

            });

            /// if admin in get the farmesr

        }else {

            /// if admin is null

            Intent goToLogin = new Intent(getContext(), LoginActivity.class);

            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(goToLogin);

        }

    }
}