package lk.lifesystemsinc.agrospot.fragment;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.adapter.InvoiceAdapter;
import lk.lifesystemsinc.agrospot.databinding.FragmentInvoiceBinding;
import lk.lifesystemsinc.agrospot.helpers.DatabaseHelper;
import lk.lifesystemsinc.agrospot.model.Buyer;
import lk.lifesystemsinc.agrospot.model.Farmer;
import lk.lifesystemsinc.agrospot.model.Invoice;
import lk.lifesystemsinc.agrospot.model.Product;
import lk.lifesystemsinc.agrospot.networkCheck.NetworkChecker;

public class InvoiceFragment extends Fragment {

    /// get the binding and adapter

    private FragmentInvoiceBinding fragmentInvoiceBinding;

    private InvoiceAdapter invoiceAdapter;

    private List<Invoice> invoiceList = new ArrayList<>();

    public InvoiceFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentInvoiceBinding = FragmentInvoiceBinding.inflate(inflater, container, false);

        return fragmentInvoiceBinding.getRoot(); ///get the parent layout and set
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        fragmentInvoiceBinding.InvoiceRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));

        /// check the network availability

        if (NetworkChecker.isNetworkAvailable(getContext())) {

            loadInvoiceFromFireStore(); ///if data on load from frestore

        } else {

            loadInvoiceFromSQLite(); ///if no data load from sqlite
            Snackbar.make(fragmentInvoiceBinding.getRoot(), "Showing offline data", Snackbar.LENGTH_SHORT).setBackgroundTint(R.color.primary_blue_green).show();

        }

        /// check the network availability

        /// for search

        fragmentInvoiceBinding.InvoiceSearchInputfieldId.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable searchText) {

                searchFilter(searchText.toString());

            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });

        /// for search

    }

    /// load data from firestore

    private void loadInvoiceFromFireStore() {

        String currentBuyerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("invoice").whereEqualTo("buyer.buyerId", currentBuyerId).whereEqualTo("orders.paymentStatus.paymentStatusName","Paid").get().addOnSuccessListener(queryDocumentSnapshots -> {

            if (invoiceList == null) {

                invoiceList = new ArrayList<>();

            }

            invoiceList.clear(); ///clear the duplicate data

            Log.i("AgroSPotPayment", "invoice found");

            for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {

                Invoice invoice = doc.toObject(Invoice.class);

                invoiceList.add(invoice);

            }

            updateUI();

        });

    }

    /// load data from firestore

    /// load form slqite

    private void loadInvoiceFromSQLite() {

        DatabaseHelper databaseHelper = new lk.lifesystemsinc.agrospot.helpers.DatabaseHelper(getContext());

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_INVOICES + " WHERE " + DatabaseHelper.COLUMN_PAYMENT_STATUS +" = 'Paid'";

        Cursor cursor = db.rawQuery(query, null);

        invoiceList.clear(); ///clear teh duplicates

        if (cursor.moveToFirst()) {

            do {

                Invoice invoice = new Invoice();

                invoice.setProduct(new Product());
                invoice.setBuyer(new Buyer());
                invoice.setFarmer(new Farmer());

                invoice.setPkInvoiceId(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_ID)));
                invoice.setInvoiceId(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_INV_ID)));
                invoice.setIssuedDate(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_DATE)));
                invoice.setProductTotal(cursor.getDouble(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_TOTAL)));
                invoice.getProduct().setProductName(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_PRODUCT_NAME)));
                invoice.getBuyer().setUserName(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_BUYER_NAME)));
                invoice.getFarmer().setFarmerUserName(cursor.getString(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_SELLER_NAME)));
                invoice.setProductQuantity(cursor.getDouble(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_QTY)));
                invoice.setProductPerKiloPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(databaseHelper.COLUMN_PRICE_PER_KILO)));

                invoiceList.add(invoice);

            } while (cursor.moveToNext());
        }

        cursor.close();

        db.close();

        updateUI();

    }

    /// load form slqite

    /// update the ui

    private void updateUI() {

        if (invoiceAdapter == null) {

            invoiceAdapter = new InvoiceAdapter(invoiceList);

            fragmentInvoiceBinding.InvoiceRecyclerViewId.setAdapter(invoiceAdapter);

        } else {

            invoiceAdapter.notifyDataSetChanged();

        }

    }

    /// update the ui

    /// for search

    private void searchFilter(String searchText) {

        List<Invoice> filteredInvoicesList = new ArrayList<>();

        for (Invoice invoice : invoiceList) {

            if (invoice.getInvoiceId().toLowerCase().contains(searchText.toLowerCase()) || invoice.getProduct().getProductName().toLowerCase().contains(searchText.toLowerCase())) {

                filteredInvoicesList.add(invoice);

            }

        }

        invoiceAdapter.SearchInvoiceList(filteredInvoicesList);

    }

    /// for search

}