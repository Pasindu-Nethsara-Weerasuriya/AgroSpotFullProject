package lk.lifesystemsinc.agrospotfarmer.services;

import android.content.Context;
import com.google.auth.oauth2.GoogleCredentials;
import java.io.InputStream;
import java.util.Collections;
import lk.lifesystemsinc.agrospotfarmer.R;

public class AccessTokenUtils {
    public static String getAccessToken(Context context) {

        try {

            InputStream is = context.getResources().openRawResource(R.raw.service_account);

            GoogleCredentials credentials = GoogleCredentials.fromStream(is) .createScoped(Collections.singletonList("https://www.googleapis.com/auth/cloud-platform"));

            credentials.refreshIfExpired();

            return credentials.getAccessToken().getTokenValue();

        } catch (Exception e) {

            e.printStackTrace();

            return null;

        }

    }

}