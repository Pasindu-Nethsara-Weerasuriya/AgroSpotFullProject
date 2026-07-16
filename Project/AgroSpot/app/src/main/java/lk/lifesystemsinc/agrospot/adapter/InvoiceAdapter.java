package lk.lifesystemsinc.agrospot.adapter;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import lk.lifesystemsinc.agrospot.databinding.ItemInvoiceBinding;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.helpers.DatabaseHelper;
import lk.lifesystemsinc.agrospot.model.Invoice;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    /// define the invoice lists

    private List<Invoice> invoiceList;

    /// define the invoice lists

    public InvoiceAdapter(List<Invoice> invoiceList) {

        this.invoiceList = invoiceList;

    }


    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { /// get the xml design to memory and create the Binding

        /// inflate the layout

        ItemInvoiceBinding itemInvoiceBinding = ItemInvoiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new InvoiceViewHolder(itemInvoiceBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {

        Invoice invoice = invoiceList.get(position);

        holder.itemInvoiceBinding.invoiceInvoiceIssuedDateId.setText(invoice.getIssuedDate());
        holder.itemInvoiceBinding.invoiceInvoiceIdId.setText(invoice.getInvoiceId());
        holder.itemInvoiceBinding.invoiceProductNameId.setText(invoice.getProduct().getProductName());
        holder.itemInvoiceBinding.invoiceInvoiceForNameId.setText(invoice.getBuyer().getUserName());
        holder.itemInvoiceBinding.invoiceSellerNameTxtId.setText(invoice.getFarmer().getFarmerUserName());
        holder.itemInvoiceBinding.invoiceQtyId.setText(String.format("%.2f", invoice.getProductQuantity()) + " " + "Kilo");
        holder.itemInvoiceBinding.invoiceTotalPriceId.setText("LKR" + " " + String.format("%.2f", invoice.getProductTotal()));
        holder.itemInvoiceBinding.invoicePricePerKiloId.setText("LKR" + " " + String.format("%.2f", invoice.getProductPerKiloPrice()) + " " + "Per Kilo");

        holder.itemInvoiceBinding.invoiceDeleteBtnId.setOnClickListener(OnDelectClick -> {

            AlertHelper.showConfirmation(OnDelectClick.getContext(), "Delete Invoice", "Are you sure you want to remove this invoice from your history?", () -> {

                deleteInvoiceFromFirestore(invoice, OnDelectClick.getContext(), position); ///remove from firestore

            });

        });

    }

    /// delete invoice form firestore and sqlite

    private void deleteInvoiceFromFirestore(Invoice invoice, Context context, int position) {

        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("invoice").document(invoice.getPkInvoiceId()).delete().addOnSuccessListener(OnSuccess -> {

            deleteInvoiceFromSQLite(invoice.getPkInvoiceId(), context); ///if success remove from sqlite

            invoiceList.remove(position); ///remoe from ui

            notifyItemRemoved(position);

            notifyItemRangeChanged(position, invoiceList.size());

            AlertHelper.showSuccess(context, "Deleted", "Invoice deleted successfully");

        }).addOnFailureListener(exception -> {

            AlertHelper.showError(context, "Deleted", "Invoice deleteing fail");

            Log.i("Agrospot invoice", "deleteInvoiceFromFirestore fail: ",exception);

        });

    }

    private void deleteInvoiceFromSQLite(String pkId, Context context) {

        DatabaseHelper dbHelper = new DatabaseHelper(context);

        /// remove using pk

        SQLiteDatabase sqLiteDatabase = dbHelper.getWritableDatabase();

        sqLiteDatabase.delete(lk.lifesystemsinc.agrospot.helpers.DatabaseHelper.TABLE_INVOICES, lk.lifesystemsinc.agrospot.helpers.DatabaseHelper.COLUMN_ID + " = ?", new String[]{pkId});

        sqLiteDatabase.close();

        /// remove using pk

    }

    /// delete invoice form firestore and sqlite

    @Override
    public int getItemCount() {

        return invoiceList != null ? invoiceList.size() : 0; ///update the item on the lists

    }

    public static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        /// this remember the every view

        ItemInvoiceBinding itemInvoiceBinding;

        public InvoiceViewHolder(ItemInvoiceBinding invoiceBinding) {

            super(invoiceBinding.getRoot());

            this.itemInvoiceBinding = invoiceBinding;

        }

    }

    /// for search method

    public void SearchInvoiceList(List<Invoice> invoiceList) {

        this.invoiceList = invoiceList;

        notifyDataSetChanged();

    }

    /// for search method

}
