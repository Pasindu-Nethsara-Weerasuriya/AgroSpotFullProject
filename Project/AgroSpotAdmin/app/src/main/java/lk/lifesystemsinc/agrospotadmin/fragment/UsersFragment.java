package lk.lifesystemsinc.agrospotadmin.fragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.adapter.UserAdapter;
import lk.lifesystemsinc.agrospotadmin.databinding.FragmentUsersBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Buyer;

public class UsersFragment extends Fragment {

    /// define the var

    private UserAdapter userAdapter;
    private FragmentUsersBinding fragmentUsersBinding;
    private List<Buyer> buyerList;
    private FirebaseFirestore firebaseFirestore;
    private Admin admin = UserManager.getInstance().getCurrentUser();

    /// define the var

    public UsersFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentUsersBinding = FragmentUsersBinding.inflate(inflater,container,false);

        return fragmentUsersBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseFirestore = FirebaseFirestore.getInstance();

        buyerList = new ArrayList<>();
        userAdapter = new UserAdapter(buyerList, getContext());

        /// set the layout

        fragmentUsersBinding.userRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentUsersBinding.userRecyclerViewId.setAdapter(userAdapter);

        /// set the layout

        /// call the load users method

        loadUsers();

        /// call the load users method

        /// for search

        fragmentUsersBinding.searchInputfieldId.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable userName) {

                searchFilter(userName.toString());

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

    /// for search

    private void searchFilter(String userName) {

        List<Buyer> filterBuyerList = new ArrayList<>();

        for (Buyer buyer : buyerList) {

            if (buyer.getUserName().toLowerCase().contains(userName.toLowerCase())){

                filterBuyerList.add(buyer);

            }

        }

        userAdapter.updateSearchUserList(filterBuyerList);

    }

    /// for search

    /// for load users

    private void loadUsers() {

        if (admin != null){

            /// if the admin login

            firebaseFirestore.collection("buyer").addSnapshotListener((onSuccess, error) -> {

                /// check if have error

                if (error != null) {

                    AlertHelper.showError(getContext(),"Loading Failed!","Cant load buyers, Try again later");

                    Log.w("AgroSpotLoadUserError", "Error: "+error.getMessage());

                }

                /// check if have error

                /// if no error

                if (!onSuccess.isEmpty()) {

                    /// if have buyers

                    buyerList.clear();/// remove the duplicate

                   buyerList.addAll(onSuccess.toObjects(Buyer.class));

                    userAdapter.notifyDataSetChanged(); ///notify the adapter

                }

                /// if no error

            });

        }else {

            /// if admin not login

            Intent goToLogin = new Intent(getContext(), LoginActivity.class);

            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(goToLogin);

        }

    }

    /// for load users

}