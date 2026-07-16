package lk.lifesystemsinc.agrospot.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import lk.lifesystemsinc.agrospot.activity.MainActivity;
import lk.lifesystemsinc.agrospot.activity.PaymentActivity;
import lk.lifesystemsinc.agrospot.codesGenerator.verificationCodegenerator;
import lk.lifesystemsinc.agrospot.databinding.FragmentPreOrderBinding;
import lk.lifesystemsinc.agrospot.databinding.ItemProductBinding;
import lk.lifesystemsinc.agrospot.fragment.HomeFragment;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.manager.UserManager;
import lk.lifesystemsinc.agrospot.model.Buyer;
import lk.lifesystemsinc.agrospot.model.Orders;
import lk.lifesystemsinc.agrospot.model.PaymentStatus;
import lk.lifesystemsinc.agrospot.model.Product;

public class BuyerProductAdapter extends RecyclerView.Adapter<BuyerProductAdapter.BuyerViewHolder> {

    private static final int PaymentPendingStatus = 2;
    private static final int PaymentPaidStatus = 1;

    private List<Product> productList;
    private Context context;

    private FragmentPreOrderBinding fragmentPreOrderBinding;

    public BuyerProductAdapter(List<Product> productList, Context context) {
        this.productList = productList;
        this.context = context;
    }

    @NonNull
    @Override
    public BuyerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding itemProductBinding = ItemProductBinding.inflate(LayoutInflater.from(context), parent, false);
        return new BuyerViewHolder(itemProductBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull BuyerViewHolder holder, int position) {

        Product product = productList.get(position); ///get the product list

        holder.binding.productNameId.setText(product.getProductName());
        holder.binding.productQuantityId.setText(String.format("%.2f",product.getProductQuantity()));
        holder.binding.productPriceId.setText(String.format("%.2f", product.getProductPricePerKilo()));
        holder.binding.harvestingOnDateId.setText(product.getProductHarvestingDate());
        holder.binding.availabilityShowId.setText(product.getProductStatus().getpStatusName());

        Glide.with(context).load(product.getImageUrl()).into(holder.binding.productImageId);

        holder.binding.productCallFarmerId.setOnClickListener(callFarmer -> { /// call the farmer

            if (product.getFarmer() != null && product.getFarmer().getFarmerMobileNumber() != null) {

                Intent callIntent = new Intent(Intent.ACTION_DIAL);

                callIntent.setData(Uri.parse("tel:" + product.getFarmer().getFarmerMobileNumber()));

                context.startActivity(callIntent);

            }

        });

        /// open the map location on product

        holder.binding.productMapViewId.setOnClickListener(onClick -> {

            if (product.getHarvestingLocation() != null) {

                Bundle bundle = new Bundle();

                bundle.putDouble("lat", product.getHarvestingLocation().getLatitude());
                bundle.putDouble("lon", product.getHarvestingLocation().getLongitude());
                bundle.putString("productName", product.getProductName());
                bundle.putString("productQty", String.valueOf(product.getProductQuantity()));

                HomeFragment homeFragment = new HomeFragment();

                homeFragment.setArguments(bundle);

                if (onClick.getContext() instanceof MainActivity) {

                    ((MainActivity) onClick.getContext()).loadFragment(homeFragment);

                }

            }

        });

        /// open the map location on product

        /// product map view

        /// product PreOrderShow

        holder.binding.productPreOrderBtnId.setOnClickListener(onClick -> {

            showPreOrderLayout(product, onClick.getContext());

        });

        /// product PreOrderShow

    }

    /// show the pre-order layout

    private void showPreOrderLayout(Product product, Context context){

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);

        FragmentPreOrderBinding fragmentPreOrderBinding = FragmentPreOrderBinding.inflate(LayoutInflater.from(this.context));

        bottomSheetDialog.setContentView(fragmentPreOrderBinding.getRoot()); ///view the pre order content

        /// set data to the fields

        fragmentPreOrderBinding.sheetProductName.setText(product.getProductName());
        fragmentPreOrderBinding.sheetProductPrice.setText("Rs."+" "+ String.format("%.2f", product.getProductPricePerKilo())+" "+"Per Kilo");

        /// when user insert qty auto calculate the total

        fragmentPreOrderBinding.sheetOrderQtyInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {

                try {

                    if (!charSequence.toString().isEmpty()){

                        double productQTy = Double.parseDouble(charSequence.toString()); ///entered product qty

                        /// check if the entered qty is more than stock

                        if (productQTy > product.getProductQuantity()) {

                            fragmentPreOrderBinding.sheetOrderQtyInput.setError("Only"+" "+product.getProductQuantity()+" "+"Kg"+" "+"Is available");
                            fragmentPreOrderBinding.orderConfirmBtnId.setVisibility(View.GONE);
                            fragmentPreOrderBinding.sheetTotalText.setText("Total:"+" "+"Rs."+" "+"0.00"); ///show the product 0

                            return;

                        }else{

                            fragmentPreOrderBinding.orderConfirmBtnId.setVisibility(View.VISIBLE);

                        }

                        /// check if the entered qty is more than stock

                        double productTotal = productQTy * product.getProductPricePerKilo();

                        fragmentPreOrderBinding.sheetTotalText.setText("Total:"+" "+"Rs."+" "+String.format("%.2f",productTotal)); ///show the product total

                    }else{

                        fragmentPreOrderBinding.sheetTotalText.setText("Total:"+" "+"Rs."+" "+"0.00"); ///show the product 0

                    }

                }catch (Exception exception) {

                    fragmentPreOrderBinding.sheetTotalText.setText("Total:"+" "+"Rs."+" "+"0.00"); ///show the product 0

                }

            }

        });

        /// when user insert qty auto calculate the total

        /// when order confirm click

        fragmentPreOrderBinding.orderConfirmBtnId.setOnClickListener(onCLick -> {

            Log.i("AgroSPotPayment", "PaymentButtonPressSuccess");

            Buyer currentLoginBuyer = UserManager.getInstance().getUser();

            String productQty = fragmentPreOrderBinding.sheetOrderQtyInput.getText().toString(); ///get the product qty

            if (productQty.isEmpty() || Double.parseDouble(productQty) <= 0) {

                fragmentPreOrderBinding.sheetOrderQtyInput.setError("Please enter a valid product quantity");

                return;

            }

            /// convert the data to double for payment

            double finalProductQty = Double.parseDouble(productQty);

            if (finalProductQty > Double.parseDouble(productQty)){ /// check if the entered qty is more than stock

                fragmentPreOrderBinding.sheetOrderQtyInput.setError("Cannot exceed available product stock!");

                return;

            }

            double finalProductTotal = finalProductQty * product.getProductPricePerKilo();

            bottomSheetDialog.dismiss();

            if (currentLoginBuyer != null) {

                /// if already login to account create the order object

                Log.i("AgroSPotPayment", "Login use in for payment");

                /// get the payment status

                PaymentStatus pendingStatus = new PaymentStatus();
                pendingStatus.setPaymentStatusId(String.valueOf(PaymentPendingStatus));
                pendingStatus.setPaymentStatusName("Pending");

                /// get the payment status

                Orders orders = new Orders();
                orders.setPkOrdersId(UUID.randomUUID().toString()); ///pk
                orders.setOrderId(verificationCodegenerator.generateCode()); ///generate the ordereId
                orders.setOrderedDate(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
                orders.setProduct(product); ///set the product
                orders.setBuyer(currentLoginBuyer);
                orders.setFarmer(product.getFarmer());
                orders.setOrderQuantity(finalProductQty);
                orders.setOrderTotal(finalProductTotal);
                orders.setPricePreKilo(product.getProductPricePerKilo());
                orders.setPaymentStatus(pendingStatus);

                /// create the order object

                MainActivity mainActivity = (MainActivity) this.context;

                mainActivity.prepareForPayment();

                new Handler(Looper.getMainLooper()).postDelayed(() -> {

                    Intent goToPaymentIntent = new Intent(this.context, PaymentActivity.class);

                    goToPaymentIntent.putExtra("order_data", orders);

                    goToPaymentIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

                    this.context.startActivity(goToPaymentIntent);

                    ((Activity) this.context).finish();

                }, 4500);


            }else{

                AlertHelper.showError(context, "Warning", "Please login before purchased product");

            }

        });

        bottomSheetDialog.show();

        /// when order confirm click

    }

    /// show the pre-order layout

    @Override
    public int getItemCount() {

        return productList.size();

    }

    public static class BuyerViewHolder extends RecyclerView.ViewHolder {
        ItemProductBinding binding;
        public BuyerViewHolder(ItemProductBinding binding) {

            super(binding.getRoot());

            this.binding = binding;

        }

    }

    /// for search method

    public void updateSearchProductList(List<Product> newProductList) {

        this.productList = newProductList;

        notifyDataSetChanged(); ///refresh the recycler view ui

    }

    /// for search method
}