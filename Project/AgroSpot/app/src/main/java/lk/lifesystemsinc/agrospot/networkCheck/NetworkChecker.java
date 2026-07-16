package lk.lifesystemsinc.agrospot.networkCheck;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;

public class NetworkChecker {

   public static boolean isNetworkAvailable(Context context) {

       if (context == null) {

           return false;

       }

       ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

       if (connectivityManager != null) {

           if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { /// for android version 10+

               NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());

               if (networkCapabilities != null) {

                   return networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);

               }

           }else { /// for under 10

               NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
               return activeNetworkInfo != null && activeNetworkInfo.isConnected();

           }

       }

       return false;

   }

}
