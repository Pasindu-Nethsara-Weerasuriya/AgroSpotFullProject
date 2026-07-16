package lk.lifesystemsinc.agrospotfarmer.activity;

///  binding defining


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding loginBinding;

    ///  binding defining

    private ProgressDialog progressDialog;

    /// firebase setup

    private FirebaseAuth firebaseAuth;

    private FirebaseFirestore firebaseFirestore;

    /// firebase setup

    @Override
    protected void onStart() {

        super.onStart();

        if (firebaseAuth.getCurrentUser() != null) { /// check if the user is already login to app

            startActivity(new Intent(LoginActivity.this, MainActivity.class)); /// if already login to app redirect to the home

            finish();

        }

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {;

        super.onCreate(savedInstanceState);

        /// set the binding

        loginBinding = ActivityLoginBinding.inflate(getLayoutInflater()); ///inflate mean xml(layout) file convert to the actual view object

        setContentView(loginBinding.getRoot()); ///get the parent layout and set it

        /// set the binding

        ///initialize the firebase

        firebaseAuth = FirebaseAuth.getInstance();

        ///initialize the firebase

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in.... Please wait");
        progressDialog.setCancelable(false);

        //go to signUp page

       loginBinding.gotoSignUpId.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                Intent goToSignUp = new Intent(LoginActivity.this, SignUpActivity.class); //go to the signUp class

                startActivity(goToSignUp);

            }

        });

        //go to signUp page

        //acc signin

        loginBinding.loginBtnId.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                loginToAcc();

            }

        });

        //acc signin

    }

    public void loginToAcc() {

        /// get teh input field data

        String farmerEmail = loginBinding.farmerLoginEmailInputId.getText().toString().trim();

        String farmerMobile = loginBinding.farmerLoginMobileInputId.getText().toString().trim();

        /// get teh input field data

        if (farmerEmail.isEmpty()) {

            loginBinding.farmerLoginEmailInputId.setError("Please fill the email address field");
            loginBinding.farmerLoginEmailInputId.requestFocus();
            return;

        }

        if (!Patterns.EMAIL_ADDRESS.matcher(farmerEmail).matches()) {

            loginBinding.farmerLoginEmailInputId.setError("Invalid email address");
            loginBinding.farmerLoginEmailInputId.requestFocus();
            return;

        }

        if (farmerMobile.isEmpty()) {

            loginBinding.farmerLoginMobileInputId.setError("Please fill the mobile number field");
            loginBinding.farmerLoginMobileInputId.requestFocus();
            return;

        }

        if (!Patterns.PHONE.matcher(farmerMobile).matches() || farmerMobile.length() < 7) {

            loginBinding.farmerLoginMobileInputId.setError("Invalid mobile number");
            loginBinding.farmerLoginMobileInputId.requestFocus();
            return;

        }

        /// if all correct show the progress dialog

        progressDialog.show();

        /// if all correct show the progress dialog

        /// login using firebase auth

        firebaseAuth.signInWithEmailAndPassword(farmerEmail, farmerMobile).addOnCompleteListener(onComplete -> {

            if (onComplete.isSuccessful()) {

                /// if signin complete

                String userId = firebaseAuth.getCurrentUser().getUid();

                FirebaseFirestore.getInstance().collection("farmer").document(userId).get().addOnCompleteListener(onClomplete -> {

                    progressDialog.dismiss(); ///disable the spinner

                    if (onClomplete.isSuccessful() && onClomplete.getResult().exists()) {

                        Intent goToHomeIntent = new Intent(LoginActivity.this, MainActivity.class); //go to the home

                        goToHomeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); ///clear th old tast and start new task

                        startActivity(goToHomeIntent);

                        finish();

                    }else{

                        firebaseAuth.signOut();
                        Snackbar.make(loginBinding.getRoot(), "Access Denied: This account is not a Farmer account!", Snackbar.LENGTH_LONG).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

                    }

                });

            }else{

                progressDialog.dismiss();

                Snackbar.make(loginBinding.getRoot(), "Login Failed" + onComplete.getException().getMessage(), Snackbar.LENGTH_LONG).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

            }

        });

        /// login using firebase auth

    }
}