package lk.lifesystemsinc.agrospotadmin.activity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.databinding.ActivityLoginBinding;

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

        firebaseFirestore = FirebaseFirestore.getInstance();

        ///initialize the firebase

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in.... Please wait");
        progressDialog.setCancelable(false);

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

        String adminEmail = loginBinding.adminLoginEmailInputId.getText().toString().trim();

        String adminMobile = loginBinding.adminLoginMobileInputId.getText().toString().trim();

        /// get teh input field data

        if (adminEmail.isEmpty()) {

            loginBinding.adminLoginEmailInputId.setError("Please fill the email address field");
            loginBinding.adminLoginEmailInputId.requestFocus();
            return;

        }

        if (!Patterns.EMAIL_ADDRESS.matcher(adminEmail).matches()) {

            loginBinding.adminLoginEmailInputId.setError("Invalid email address");
            loginBinding.adminLoginEmailInputId.requestFocus();
            return;

        }

        if (adminMobile.isEmpty()) {

            loginBinding.adminLoginMobileInputId.setError("Please fill the mobile number field");
            loginBinding.adminLoginMobileInputId.requestFocus();
            return;

        }

        if (!Patterns.PHONE.matcher(adminMobile).matches() || adminMobile.length() < 7) {

            loginBinding.adminLoginMobileInputId.setError("Invalid mobile number");
            loginBinding.adminLoginMobileInputId.requestFocus();
            return;

        }

        /// if all correct show the progress dialog

        progressDialog.show();

        Log.i("AgroSPotAdmin", "admin: "+adminEmail+" "+adminMobile);

        /// if all correct show the progress dialog

        /// login using firebase auth

        firebaseAuth.signInWithEmailAndPassword(adminEmail, adminMobile).addOnCompleteListener(onComplete -> {

            if (onComplete.isSuccessful()) {

                /// if signin complete

                String userId = firebaseAuth.getCurrentUser().getUid();

                FirebaseFirestore.getInstance().collection("admin").document(userId).get().addOnCompleteListener(onClomplete -> {

                    Log.i("AgroSPotAdmin", "login call");

                    progressDialog.dismiss(); ///disable the spinner

                    if (onClomplete.isSuccessful() && onClomplete.getResult().exists()) {

                        Log.i("AgroSPotAdmin", "mail and password is admin: "+adminEmail+" "+adminMobile);

                        Intent goToHomeIntent = new Intent(LoginActivity.this, MainActivity.class); //go to the home

                        goToHomeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); ///clear th old tast and start new task

                        startActivity(goToHomeIntent);

                        finish();

                    }else{

                        firebaseAuth.signOut();
                        Snackbar.make(loginBinding.getRoot(), "Access Denied: This account is not a Admin account!", Snackbar.LENGTH_LONG).setBackgroundTint(getResources().getColor(R.color.primary_red)).show();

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