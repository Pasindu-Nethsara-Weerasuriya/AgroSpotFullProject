package lk.lifesystemsinc.agrospotfarmer.helper;

import android.content.Context;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import lk.lifesystemsinc.agrospotfarmer.R;

public class AlertHelper {

    /// for success

    public static void showSuccess(Context context, String title, String message) {

        new MaterialAlertDialogBuilder(context).setTitle(title).setMessage(message).setIcon(R.drawable.ic_agrospot_payment_transaction)

                .setPositiveButton("OK", null).show();

    }

    /// for success

    /// for error

    public static void showError(Context context, String title, String message) {

        new MaterialAlertDialogBuilder(context).setTitle(title).setMessage(message).setIcon(R.drawable.ic_agrospot_navicon)

                .setPositiveButton("Got it", null).show();

    }

    /// for error

    /// for call back

    public interface AlertCallback {

        void onConfirm();

    }

    /// for call back

    /// for confirmation

    public static void showConfirmation(Context context, String title, String message, AlertCallback callback) {

        new MaterialAlertDialogBuilder(context).setTitle(title).setMessage(message).setPositiveButton("Yes, Proceed", (dialog, which) -> callback.onConfirm()).setNegativeButton("Cancel", null).show();

    }

    /// for confirmation
}