package lk.lifesystemsinc.agrospot.activity;

///  binding defining


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.databinding.ActivityLoginBinding;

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

        String buyerEmail = loginBinding.buyerLoginEmailInputId.getText().toString().trim();

        String buyerMobile = loginBinding.buyerLoginMobileInputId.getText().toString().trim();

        /// get teh input field data

        if (buyerEmail.isEmpty()) {

            loginBinding.buyerLoginEmailInputId.setError("Please fill the email address field");
            loginBinding.buyerLoginEmailInputId.requestFocus();
            return;

        }

        if (!Patterns.EMAIL_ADDRESS.matcher(buyerEmail).matches()) {

            loginBinding.buyerLoginEmailInputId.setError("Invalid email address");
            loginBinding.buyerLoginEmailInputId.requestFocus();
            return;

        }

        if (buyerMobile.isEmpty()) {

            loginBinding.buyerLoginMobileInputId.setError("Please fill the mobile number field");
            loginBinding.buyerLoginMobileInputId.requestFocus();
            return;

        }

        if (!Patterns.PHONE.matcher(buyerMobile).matches() || buyerMobile.length() < 7) {

            loginBinding.buyerLoginMobileInputId.setError("Invalid mobile number");
            loginBinding.buyerLoginMobileInputId.requestFocus();
            return;

        }

        /// if all correct show the progress dialog

        progressDialog.show();

        /// if all correct show the progress dialog

        /// login using firebase auth

        firebaseAuth.signInWithEmailAndPassword(buyerEmail, buyerMobile).addOnCompleteListener(onComplete -> {

            progressDialog.dismiss(); ///disable the spinner

            if (onComplete.isSuccessful()) {

                /// if signin complete

                String userId = firebaseAuth.getCurrentUser().getUid();

                FirebaseFirestore.getInstance().collection("buyer").document(userId).get().addOnCompleteListener(task -> {

                    progressDialog.dismiss();

                    if (task.isSuccessful() && task.getResult().exists()){

                        Intent goToHomeIntent = new Intent(LoginActivity.this, MainActivity.class); //go to the home

                        goToHomeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); ///clear th old tast and start new task

                        startActivity(goToHomeIntent);

                        finish();

                    }else {

                        firebaseAuth.signOut();

                        Snackbar.make(loginBinding.getRoot(), "Access denied, This is a farmer account", Snackbar.LENGTH_SHORT).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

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