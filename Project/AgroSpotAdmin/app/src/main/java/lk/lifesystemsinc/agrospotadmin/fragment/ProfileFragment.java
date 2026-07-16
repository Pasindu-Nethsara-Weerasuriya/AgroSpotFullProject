package lk.lifesystemsinc.agrospotadmin.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.databinding.FragmentProfileBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding fragmentProfileBinding;
    private FirebaseFirestore firebaseFirestore;
    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentProfileBinding = FragmentProfileBinding.inflate(inflater, container, false);

        return fragmentProfileBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseFirestore = FirebaseFirestore.getInstance();

        /// load the current data from userManager

        loadCurrentUserData();

        /// load the current data from userManager

        fragmentProfileBinding.updateAdminProfileBtnId.setOnClickListener(onClick -> {

            updateAdminProfile(onClick.getContext()); ///update the profile method

        });

    }

    /// load data from userManager

    private void loadCurrentUserData() {

        if (currentAdmin != null) {

            /// if farmer in get get details from user manager

            fragmentProfileBinding.profileAdminEmailAddress.setText(currentAdmin.getEmailAddress());

            fragmentProfileBinding.profileAdminMobileNumber.setText(currentAdmin.getMobileNumber());

            fragmentProfileBinding.profileAdminUserName.setText(currentAdmin.getUserName());

        }

    }

    /// load data from userManager

    private void updateAdminProfile(Context context) {

        String email = fragmentProfileBinding.profileAdminEmailAddress.getText().toString().trim();

        String mobile = fragmentProfileBinding.profileAdminMobileNumber.getText().toString().trim();

        String name = fragmentProfileBinding.profileAdminUserName.getText().toString().trim();

        /// one time validation

        if (email.isEmpty() || mobile.isEmpty() || name.isEmpty()) {

            Snackbar.make(fragmentProfileBinding.getRoot(), "Please fill all fields, including bank details", Snackbar.LENGTH_SHORT).setBackgroundTint(getContext().getColor(R.color.primary_red)).show();

            return;

        }

        /// one time validation

        if (currentAdmin != null) {

            /// get the current login user from auth

            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

            if (firebaseUser != null) {

                firebaseUser.updatePassword(mobile).addOnCompleteListener(onComplete -> {

                    if (onComplete.isSuccessful()) {

                        currentAdmin.setMobileNumber(mobile);
                        currentAdmin.setUserName(name);

                        // Firestore Update
                        firebaseFirestore.collection("admin").document(currentAdmin.getAdminId()).set(currentAdmin).addOnSuccessListener(onSuccess -> {

                            UserManager.getInstance().setCurrentUser(currentAdmin); ///update the singleton

                            AlertHelper.showSuccess(context,"Updated","Profile update success");

                        }).addOnFailureListener(exception -> {

                            AlertHelper.showError(context,"Update failed","Profile update failed, Please try again later");
                            Log.i("update fail", "updatefail", exception);

                        });

                    }else{

                        Log.e("update fail", "Error: " + onComplete.getException().getMessage());
                        AlertHelper.showError(context,"Update failed","Profile update failed, Logout and Login again to change mobile number");

                    }

                });

            }

            /// get the current login user from auth

        }

    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        fragmentProfileBinding = null;

    }

}