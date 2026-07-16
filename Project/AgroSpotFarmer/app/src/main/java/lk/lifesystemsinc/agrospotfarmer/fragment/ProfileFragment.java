package lk.lifesystemsinc.agrospotfarmer.fragment;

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

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentProfileBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.manager.UserManager;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding fragmentProfileBinding;
    private FirebaseFirestore firebaseFirestore;
    private Farmer currentFarmer = UserManager.getInstance().getCurrentUser();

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

        fragmentProfileBinding.updateFarmerProfileBtnId.setOnClickListener(onClick -> {

            updateFarmerProfile(onClick.getContext()); ///update the profile method

        });

    }

    /// load data from userManager

    private void loadCurrentUserData() {

        if (currentFarmer != null) {

            /// if farmer in get get details from user manager

            fragmentProfileBinding.profileFarmerEmailAddress.setText(currentFarmer.getFarmerEmailAddress());

            fragmentProfileBinding.profileFarmerMobileNumber.setText(currentFarmer.getFarmerMobileNumber());

            fragmentProfileBinding.profileFarmerUserName.setText(currentFarmer.getFarmerUserName());

            if (currentFarmer.getFarmerBankAccountNumber() != null) {

                fragmentProfileBinding.profileFarmerBankAccNumber.setText(currentFarmer.getFarmerBankAccountNumber());

            }

            if (currentFarmer.getFarmerBankAccountName() != null) {

                fragmentProfileBinding.profileFarmerNameBankAccount.setText(currentFarmer.getFarmerBankAccountName());

            }

            if (currentFarmer.getFarmerAccountBank() != null) {

                fragmentProfileBinding.profileFarmerBankAccBankName.setText(currentFarmer.getFarmerAccountBank());

            }

        }

    }

    /// load data from userManager

    private void updateFarmerProfile(Context context) {

        String email = fragmentProfileBinding.profileFarmerEmailAddress.getText().toString().trim();

        String mobile = fragmentProfileBinding.profileFarmerMobileNumber.getText().toString().trim();

        String name = fragmentProfileBinding.profileFarmerUserName.getText().toString().trim();

        String accNo = fragmentProfileBinding.profileFarmerBankAccNumber.getText().toString().trim();

        String accName = fragmentProfileBinding.profileFarmerNameBankAccount.getText().toString().trim();

        String bankName = fragmentProfileBinding.profileFarmerBankAccBankName.getText().toString().trim();

        /// one time validation

        if (email.isEmpty() || mobile.isEmpty() || name.isEmpty() || accNo.isEmpty() || accName.isEmpty() || bankName.isEmpty()) {

            Snackbar.make(fragmentProfileBinding.getRoot(), "Please fill all fields, including bank details", Snackbar.LENGTH_SHORT).setBackgroundTint(getContext().getColor(R.color.primary_red)).show();

            return;

        }

        /// one time validation

        if (currentFarmer != null) {

            /// get the login user from auth

            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

            /// get the login user from auth

            if (firebaseUser != null) {

                firebaseUser.updatePassword(mobile).addOnCompleteListener(onComplete -> {

                    if (onComplete.isSuccessful()) {

                        currentFarmer.setFarmerEmailAddress(email);
                        currentFarmer.setFarmerMobileNumber(mobile);
                        currentFarmer.setFarmerUserName(name);
                        currentFarmer.setFarmerBankAccountNumber(accNo);
                        currentFarmer.setFarmerBankAccountName(accName);
                        currentFarmer.setFarmerAccountBank(bankName);

                        // Firestore Update
                        firebaseFirestore.collection("farmer").document(currentFarmer.getFarmerId()).set(currentFarmer).addOnSuccessListener(onSuccess -> {

                            UserManager.getInstance().setCurrentUser(currentFarmer); ///update the singleton

                            AlertHelper.showSuccess(context, "Updated", "Profile update success");

                        }).addOnFailureListener(exception -> {

                            AlertHelper.showError(context,"Update failed","Profile update failed, Please try again later");
                            Log.i("update fail", "updatefail", exception);

                        });

                    }else{

                        AlertHelper.showError(context,"Update failed","Profile update failed, Please try again later");
                        Log.e("update fail", "Error: " + onComplete.getException().getMessage());

                    }

                });

            }

        }

    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        fragmentProfileBinding = null;

    }

}