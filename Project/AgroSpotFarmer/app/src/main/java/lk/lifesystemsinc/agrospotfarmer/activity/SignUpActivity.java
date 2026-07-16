package lk.lifesystemsinc.agrospotfarmer.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.ActivitySignUpBinding;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;

public class SignUpActivity extends AppCompatActivity {

    /// progress bar

    private ProgressDialog progressDialog;

    /// progress bar

    /// firebase authentication

    private FirebaseAuth firebaseAuth;

    private FirebaseFirestore firebaseFirestore;

    /// firebase authentication

    /// define the binding

    private ActivitySignUpBinding signUpBinding;

    /// define the binding

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        ///  set te binding

        signUpBinding = ActivitySignUpBinding.inflate(getLayoutInflater()); //////inflate mean xml(layout) file convert to the actual view object

        setContentView(signUpBinding.getRoot());

        ///  set te binding

        /// initialize the firebase

        firebaseAuth = FirebaseAuth.getInstance();

        firebaseFirestore = FirebaseFirestore.getInstance();

        /// initialize the firebase

        /// go to the login

        signUpBinding.goToSignInId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent gotoSignIn = new Intent(SignUpActivity.this, LoginActivity.class); //go to signin

                startActivity(gotoSignIn);

                finish();

                overridePendingTransition(0 ,0);

            }

        });

        /// go to the login

        /// SignUpToAcc

        signUpBinding.createAccBtnId.setOnClickListener(createAccount -> {

            SignUpToAcc();

        });

        /// SignUpToAcc

        progressDialog = new ProgressDialog(this);

        progressDialog.setMessage("Creating your account.....Please wait");

        progressDialog.setCancelable(false);

    }

    private void SignUpToAcc () {

        /// get the data from textField

        String emailAddress = signUpBinding.signUpEmailAddressInputId.getText().toString().trim();

        String mobileNumber = signUpBinding.signUpMobileNumberInputId.getText().toString().trim();

        String userName = signUpBinding.signUpUserNameInputId.getText().toString().trim();

        boolean isAgreedToTandCon = signUpBinding.signupIsAgreedId.isChecked(); ///check if it checked

        if (emailAddress.isEmpty()) {

            signUpBinding.signUpEmailAddressInputId.setError("Please fill email address field");

            signUpBinding.signUpEmailAddressInputId.requestFocus();

            return;

        }

        /// check the email is valid

        if (!Patterns.EMAIL_ADDRESS.matcher(emailAddress).matches()){

            signUpBinding.signUpEmailAddressInputId.setError("Please enter a valid email address");

            signUpBinding.signUpEmailAddressInputId.requestFocus(); ///focus to email field

            return;

        }

        /// check the email is valid

        if (mobileNumber.isEmpty()){

            signUpBinding.signUpMobileNumberInputId.setError("Please fill mobile number field");

            signUpBinding.signUpMobileNumberInputId.requestFocus();

            return;

        }

        /// check the mobile number is valid

        if (!Patterns.PHONE.matcher(mobileNumber).matches() || mobileNumber.length() < 7){

            signUpBinding.signUpMobileNumberInputId.setError("Please enter a valid mobile number");

            signUpBinding.signUpMobileNumberInputId.requestFocus(); ///focus to mobile number field

            return;

        }

        /// check the mobile number is valid

        if (userName.isEmpty()){

            signUpBinding.signUpUserNameInputId.setError("Please fill user name field");

            signUpBinding.signUpUserNameInputId.requestFocus();

            return;

        }

        if (!isAgreedToTandCon) {

            signUpBinding.signupIsAgreedId.setError("Please agree to Terms & Conditions and Privacy Policy");

            signUpBinding.signupIsAgreedId.requestFocus();

            return;

        }

        /// get the data from textField

        /// set progres dialog

        progressDialog.show();

        /// set progres dialog

        /// check if the mobile number is already is used and registered

        firebaseFirestore.collection("farmer").whereEqualTo("farmerEmailAddress", emailAddress).get().addOnCompleteListener(ifFound -> {


            if (ifFound.isSuccessful()) {

                if (!ifFound.getResult().isEmpty()){

                    progressDialog.dismiss();
                    Snackbar.make(signUpBinding.getRoot(), "This email address is already registered", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

                }else{

                    firebaseFirestore.collection("buyer").whereEqualTo("emailAddress", emailAddress).get().addOnCompleteListener(onComplete ->{

                        if (onComplete.isSuccessful()) {

                            if (!onComplete.getResult().isEmpty()) {

                                progressDialog.dismiss();

                                Snackbar.make(signUpBinding.getRoot(), "this email is already a buyer account, Please use diferent email for register",Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

                            }else{

                                createFirebaseAccount(emailAddress,mobileNumber,userName);

                            }

                        }else {

                            progressDialog.dismiss();

                        }

                    });

                }

            }else{

                Snackbar.make(signUpBinding.getRoot(), "Error on checking data", Snackbar.LENGTH_SHORT).show();

            }

        });

        /// check if the mobile number is already is used and registered



    }

    private void createFirebaseAccount(String emailAddress, String mobileNumber, String userName) {

        /// create the account using firebase auth

        firebaseAuth.createUserWithEmailAndPassword(emailAddress, mobileNumber).addOnCompleteListener(createAcc -> {

            if (createAcc.isSuccessful()) {

                String userId = firebaseAuth.getCurrentUser().getUid();

                saveFarmerToFireStore(userId, emailAddress, mobileNumber, userName);

            }else{

                progressDialog.dismiss();
                Snackbar.make(signUpBinding.getRoot(), "Authentication Failed: "+ createAcc.getException().getMessage(), Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

            }

        });

        /// create the account using firebase auth

    }

    private void saveFarmerToFireStore(String userId, String emailAddress, String mobileNumber, String userName) {

        /// get the time stamp

        String agreedTimeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        /// get the time stamp

        /// add the new farmer to collection

        Farmer farmer = new Farmer();

        farmer.setFarmerId(userId);
        farmer.setFarmerEmailAddress(emailAddress);
        farmer.setFarmerMobileNumber(mobileNumber);
        farmer.setFarmerUserName(userName);
        farmer.setAgreedToTermsCondition(true); ///agree to t&c pv
        farmer.setAgreedTimeStamp(agreedTimeStamp);

        farmer.setFarmerAccountBank("");
        farmer.setFarmerBankAccountName("");
        farmer.setFarmerBankAccountNumber("");

        /// save the data in db

        firebaseFirestore.collection("farmer").document(userId).set(farmer).addOnSuccessListener(onSuccess -> {

            progressDialog.dismiss();

            Snackbar.make(signUpBinding.getRoot(), "Welcome to AgroSpot!", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.secondary_green)).show();

            /// if success go to home

            Intent goToMainActivity = new Intent(SignUpActivity.this, MainActivity.class); /// move to the signup form main activity

            goToMainActivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(goToMainActivity); ///start the activity

            finish();

            /// if success go to home

        }).addOnFailureListener(fail -> {

            progressDialog.dismiss();

            Snackbar.make(signUpBinding.getRoot(), "Server Error!, Please try again later", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

        });

        /// save the data in db

        /// add the new farmer to collection

    }
}