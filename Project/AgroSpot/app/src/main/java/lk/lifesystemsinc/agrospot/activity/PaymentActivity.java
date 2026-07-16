package lk.lifesystemsinc.agrospot.activity;

import okhttp3.*;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.databinding.ActivityPaymentBinding;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.helpers.DatabaseHelper;
import lk.lifesystemsinc.agrospot.model.FarmerWallet;
import lk.lifesystemsinc.agrospot.model.Invoice;
import lk.lifesystemsinc.agrospot.model.OrderStatus;
import lk.lifesystemsinc.agrospot.model.Orders;
import lk.lifesystemsinc.agrospot.model.PaymentStatus;

public class PaymentActivity extends AppCompatActivity {

    private PaymentSheet paymentSheet;
    private String customerConfig;
    private String paymentIntentClientSecret;

    private ActivityPaymentBinding activityPaymentBinding;

    private static final int PaymentPaidStatus = 1;
    private static final int PaymentPaidStatusId = 1;

    private Orders order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        activityPaymentBinding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(activityPaymentBinding.getRoot());

        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);

        order = (Orders) getIntent().getSerializableExtra("order_data");

        if (order != null) {

            setupStripPayment();

        } else {

            finish();

        }

    }
    private void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {

        if (paymentSheetResult instanceof PaymentSheetResult.Completed) {

            Log.i("StripePayment", "Payment Success");

            handleSuccessPayment(); ///call the payment method

        } else if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {

            AlertHelper.showError(this, "Payment Canceled", "You have canceled the transaction.");

            Log.i("StripePayment", "Payment Canceled");

            goToMain();

        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {

            Throwable error = ((PaymentSheetResult.Failed) paymentSheetResult).getError();

            Log.e("StripePayment", "Payment Failed: " + error.getLocalizedMessage());

            AlertHelper.showError(this, "Warning", "Payment failed: " + error.getLocalizedMessage());

            goToMain();

        }

    }

    private void setupStripPayment() {

        PaymentConfiguration.init(getApplicationContext(),"pk_test_51TFYUoCZMYTcDvUy3lQCwqkeRjs9jVZmhhySBPUnIN5lIjeWyvlmkbUoGDXujdM3ZcOyrQr0kkbh0bYtXeBpa0Bl00abVnGW9h");

        if (order != null) {

            createPaymentIntent(order.getOrderTotal());

        }

    }

    private void createPaymentIntent(double amount) {

        OkHttpClient client = new OkHttpClient();

        long amountInCents = (long) (amount);

        RequestBody body = new FormBody.Builder().add("amount", String.valueOf(amountInCents)).add("currency", "sgd").build();

        Request request = new Request.Builder().url("https://api.stripe.com/v1/payment_intents").header("Authorization", "Bearer sk_test_51TFYUoCZMYTcDvUyT1gVF3LDJyl7Vt857fO5ICxwkVsBQRrgt5uUkwKteyORHbMplRli3RrQyt1ql5sKyrdSLV7700pppPU1Gp").post(body).build();

        client.newCall(request).enqueue(new Callback() {

            @Override

            public void onFailure(Call call, IOException e) {

                Log.e("StripeAPI", "Error: " + e.getMessage());

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (response.isSuccessful()) {

                    String responseData = response.body().string();

                    try {

                        org.json.JSONObject jsonObject = new org.json.JSONObject(responseData);

                        paymentIntentClientSecret = jsonObject.getString("client_secret");

                        new Handler(Looper.getMainLooper()).post(() -> presentPaymentSheet());

                    } catch (org.json.JSONException e) {

                        e.printStackTrace();

                    }

                }

            }

        });

    }

    private void handleSuccessPayment() {

        PaymentStatus paidStatus = new PaymentStatus();

        paidStatus.setPaymentStatusId(String.valueOf(PaymentPaidStatusId));

        paidStatus.setPaymentStatusName("Paid");

        order.setPaymentStatus(paidStatus);

        OrderStatus pendingOrderStatus = new OrderStatus();

        pendingOrderStatus.setOrderStatusId("2");

        pendingOrderStatus.setOrderStatusName("Pending");

        order.setOrderStatus(pendingOrderStatus);

        saveOrderToFireStore(order, this);

    }

    private void presentPaymentSheet() {

        final PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("AgroSpot Inc.").build();

        if (paymentIntentClientSecret != null) {

            paymentSheet.presentWithPaymentIntent(paymentIntentClientSecret, configuration);

        } else {

            Log.e("Stripe", "Client Secret missing. You need a backend to generate this.");

        }
    }

    /// order save to firestore

    private void saveOrderToFireStore(Orders orders, Context context) {

        FirebaseFirestore.getInstance().collection("orders").document(orders.getPkOrdersId()).set(orders).addOnSuccessListener(onSuccess -> {

            completeOrderAndStockUpdate(orders,context);

            Log.i("AgroSPotPayment", "Firestore Save Success");

            AlertHelper.showSuccess(context, "Payment", "Order Placed Successfully!");

            goToMain();

        }).addOnFailureListener(onFail -> {

            AlertHelper.showError(context, "Payment", "Order Placed failed");

            Log.e("AgroSPotPayment", "Firestore Save Fail: " + onFail.getMessage());

            goToMain();

        });
    }

    /// order save to firestore



    @Override
    protected void onPause() {
        super.onPause();

        if (isFinishing()) {

            Glide.get(this).clearMemory();

        }
    }

    /// payment handeling

    public void completeOrderAndStockUpdate(Orders orders, Context context) {

        Log.i("AgroSPotPayment", "Payment Success - Starting Transaction");

        FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();

        /// search teh document where order id

        firebaseFirestore.runTransaction(transaction -> {

            /// references

            DocumentReference productRef = firebaseFirestore.collection("product").document(orders.getProduct().getProductId()); ///ref the product

            DocumentReference farmerWalletRef = firebaseFirestore.collection("farmerWallet").document(orders.getFarmer().getFarmerId()); ///search teh wallet from farmerId

            DocumentReference orderReference = firebaseFirestore.collection("orders").document(orders.getPkOrdersId()); ///reference the order

            DocumentSnapshot productSnapshot = transaction.get(productRef); ///get the product snapshot

            DocumentSnapshot walletSnapshot = transaction.get(farmerWalletRef);

            /// references

            /// get teh stock now have

            if (productSnapshot.exists()) {

                Double currentQty = productSnapshot.getDouble("productQuantity");

                double purchasedQty = orders.getOrderQuantity();

                if (currentQty != null) {

                    /// minus the stock

                    transaction.update(productRef, "productQuantity", currentQty - purchasedQty);

                    Log.i("AgroSPotPayment", "Payment Is Success and minus the qty from stock");


                }


            }

            /// update the farmer wallet

            double orderAmount = orders.getOrderTotal();

            if (walletSnapshot.exists()) {

                Log.i("AgroSPotPayment", "farmer wallet found");

                /// if wallet find get teh total and today

                Double currentToday = walletSnapshot.getDouble("todaySellings");
                Double currentTotal = walletSnapshot.getDouble("totalSellings");

                double todayValue = (currentToday != null) ? currentToday : 0.0;
                double totalValue = (currentTotal != null) ? currentTotal : 0.0;

                transaction.update(farmerWalletRef, "todaySellings", todayValue + orderAmount);

                transaction.update(farmerWalletRef, "totalSellings", totalValue + orderAmount);


            }else{

                /// if first order

                Log.i("AgroSPotPayment", "no farmer wallet found, create new one");

                FarmerWallet farmerWallet = new FarmerWallet();

                farmerWallet.setFwalletId(orders.getFarmer().getFarmerId());
                farmerWallet.setTodaySellings(orderAmount);
                farmerWallet.setTotalSellings(orderAmount);
                farmerWallet.setFarmer(orders.getFarmer());

                transaction.set(farmerWalletRef, farmerWallet);

                Log.i("AgroSPotPayment", "new wallet found, updated");

                /// if first order

            }

            /// update the farmer wallet

            ///payment ststus update

            PaymentStatus paidStatus = new PaymentStatus();
            paidStatus.setPaymentStatusId(String.valueOf(PaymentPaidStatus));
            paidStatus.setPaymentStatusName("Paid");

            transaction.update(orderReference, "paymentStatus", paidStatus); ///set the status as paid

            ///payment ststus update

            return null;

        }).addOnSuccessListener(OnSuccess -> {

            Log.i("AgroSPotPayment", "Payment Is Success and call the invoice");

            new Handler(Looper.getMainLooper()).postDelayed(() -> {

                createInvoice(orders);

            }, 1000);


        }).addOnFailureListener(onFail -> {

            Log.i("AgroSPotPayment", "Payment success update fail:"+" "+onFail.getMessage());

            AlertHelper.showError(context, "Warning", "Update Fail"+" "+onFail.getMessage());

        });

    }

    /// invoice create

    private void createInvoice(Orders orders) {

        Log.i("AgroSPotPayment", "Payment success create invoice start");

        FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();

        /// cerate invoice model
        Invoice invoice = new Invoice();
        invoice.setPkInvoiceId(java.util.UUID.randomUUID().toString());
        invoice.setInvoiceId("#ASIV" + orders.getOrderId().replace("#AGS", ""));
        invoice.setIssuedDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        invoice.setProduct(orders.getProduct());

        invoice.setBuyer(orders.getBuyer());

        invoice.setFarmer(orders.getFarmer());

        invoice.setOrders(orders);

        invoice.setProductQuantity(orders.getOrderQuantity());

        invoice.setProductTotal(orders.getOrderTotal());

        invoice.setProductPerKiloPrice(orders.getPricePreKilo());

        invoice.setOrders(orders);

        if (orders.getPaymentStatus() == null) {

            PaymentStatus paidStatus = new PaymentStatus();
            paidStatus.setPaymentStatusId("1");
            paidStatus.setPaymentStatusName("Paid");
            orders.setPaymentStatus(paidStatus);

        }else{

            orders.getPaymentStatus().setPaymentStatusId("1");
            orders.getPaymentStatus().setPaymentStatusName("Paid");
        }

        /// save to firestore
        firebaseFirestore.collection("invoice").document(invoice.getPkInvoiceId()).set(invoice).addOnSuccessListener(aVoid -> {

            Log.i("AgroSPotPayment", "Invoice saved to Firestore Success!");

            Snackbar.make(activityPaymentBinding.getRoot(), "Order Placed Successfully!", Snackbar.LENGTH_SHORT).setBackgroundTint(getColor(R.color.primary_green)).show();

            Log.i("AgroSPotPayment", "Order place and go to teh invoice page");

            saveInvoiceToLocalDb(invoice);

        });

        Log.i("AgroSPotPayment", "Order place and sve to the local db success");

    }

    /// invoice create

    /// save data to sqlite

    private void saveInvoiceToLocalDb(Invoice invoice) {

        Log.i("AgroSPotPayment", "save invoice to local db  call");

        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        SQLiteDatabase sqLiteDatabase = databaseHelper.getWritableDatabase();

        ContentValues contentValues = new ContentValues();

        contentValues.put(DatabaseHelper.COLUMN_ID, invoice.getPkInvoiceId());
        contentValues.put(DatabaseHelper.COLUMN_INV_ID, invoice.getInvoiceId());
        contentValues.put(DatabaseHelper.COLUMN_DATE, invoice.getIssuedDate());
        contentValues.put(DatabaseHelper.COLUMN_TOTAL, invoice.getProductTotal());
        contentValues.put(DatabaseHelper.COLUMN_PRODUCT_NAME, invoice.getProduct().getProductName());
        contentValues.put(DatabaseHelper.COLUMN_BUYER_NAME, invoice.getBuyer().getUserName());
        contentValues.put(DatabaseHelper.COLUMN_SELLER_NAME, invoice.getFarmer().getFarmerUserName());
        contentValues.put(DatabaseHelper.COLUMN_QTY, invoice.getProductQuantity());
        contentValues.put(DatabaseHelper.COLUMN_PRICE_PER_KILO, invoice.getProductPerKiloPrice());
        contentValues.put(DatabaseHelper.COLUMN_PAYMENT_STATUS, "Paid");

        sqLiteDatabase.insert(DatabaseHelper.TABLE_INVOICES, null, contentValues);
        sqLiteDatabase.close();

        Log.i("AgroSPotPayment", "save invoice to local db saved");

    }

    /// save data to sqlite

    ///payment handeling

    ///go to main

    private void goToMain() {

        Intent intent = new Intent(this, MainActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(intent);

        finish();

    }
}