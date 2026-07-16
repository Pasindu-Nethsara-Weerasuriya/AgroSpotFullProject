package lk.lifesystemsinc.agrospotfarmer.splash;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.activity.LoginActivity;

public class SplashActivity extends AppCompatActivity {

    private boolean isMovingToNext = false; ///for run intent only one time we define this flag

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SplashScreen splashScreen = SplashScreen.installSplashScreen(this); ///install the splashscreen and define

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash);

        final long startTime = System.currentTimeMillis(); /// get the system time

        splashScreen.setKeepOnScreenCondition(new SplashScreen.KeepOnScreenCondition() {
            @Override
            public boolean shouldKeepOnScreen() {

                long elpsed = System.currentTimeMillis() - startTime; /// watch the time gap in waiting

                if (elpsed >= 2500 && !isMovingToNext) {

                    /// if time gap is more than 3 sec

                    isMovingToNext = true; //set true

                    Intent goToLogin = new Intent(SplashActivity.this, LoginActivity.class); //crate new intent and move to the login screen and finish that activity

                    startActivity(goToLogin);

                    finish();

                    return false;

                }

                return  true;

            }

        });

    }

}
