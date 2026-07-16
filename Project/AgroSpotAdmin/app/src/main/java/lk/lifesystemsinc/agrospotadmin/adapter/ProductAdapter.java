package lk.lifesystemsinc.agrospotadmin.adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.activity.MainActivity;
import lk.lifesystemsinc.agrospotadmin.databinding.ItemProductsBinding;
import lk.lifesystemsinc.agrospotadmin.fragment.HomeFragment;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Product;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    /// define the var
    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();
    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();
    private List<Product> productList;
    private Context context;
    private ItemProductsBinding itemProductsBinding;

    private boolean productStatus = true;

    private static final String productAvailableStatusId = "1";
    private static final String productAvailableStatusName = "Available";
    private static final String productNotAvailableStatusId = "2";
    private static final String productNotAvailableStatusName = "NotAvailable";
    private List<String> productOrderePendingId = Arrays.asList("2");

    /// define the var

    public ProductAdapter(List<Product> productList, Context context) {

        this.productList = productList;
        this.context = context;

    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { /// get the xml design from memory and create the binding

        itemProductsBinding = ItemProductsBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new ProductViewHolder(itemProductsBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        Product product = productList.get(position);

        Glide.with(holder.itemView.getContext()).load(product.getImageUrl()).placeholder(R.drawable.img_carrot_image).into(itemProductsBinding.productImageId);

        holder.itemProductsBinding.sellerNameId.setText(product.getFarmer().getFarmerUserName());
        holder.itemProductsBinding.productNameId.setText(product.getProductName());
        holder.itemProductsBinding.productQuantityId.setText(String.format("%.2f", product.getProductQuantity()));
        holder.itemProductsBinding.productPriceId.setText(String.format("%.2f", product.getProductPricePerKilo()));
        holder.itemProductsBinding.harvestingOnDateId.setText(product.getProductHarvestingDate());

        /// for block unblock

        String currentProductStatus = product.getProductStatus().getpStatusName();

        if (currentProductStatus.equals("Available")) {

            holder.itemProductsBinding.productBlockUbStatusNameId.setText("Block");
            holder.itemProductsBinding.productBlockUnblockBtnId.setCardBackgroundColor(context.getColor(R.color.primary_blue_green));
            holder.itemProductsBinding.availabilityShowId.setText("Available");
            holder.itemProductsBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_dark_teal));
            productStatus = true;

        } else {

            holder.itemProductsBinding.productBlockUbStatusNameId.setText("Unblock");
            holder.itemProductsBinding.productBlockUnblockBtnId.setCardBackgroundColor(context.getColor(R.color.primary_red));
            holder.itemProductsBinding.availabilityShowId.setText("Not Available");
            holder.itemProductsBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_red));
            productStatus = false;

        }

        holder.itemProductsBinding.productBlockUnblockBtnId.setOnClickListener(onClick -> {

            /// for change status

            changeProductAvailability(product, context);

            /// for change status

        });

        /// for block unblock

        /// for delete product

        holder.itemProductsBinding.productDeleteBtnId.setOnClickListener(onClick -> {

            /// delete product
            deleteConfirm(product, context);
            /// delete product

        });

        /// for delete product

        /// for location

        holder.itemProductsBinding.productMapViewId.setOnClickListener(onClick -> {

            double lat = product.getHarvestingLocation().getLatitude();

            double lon = product.getHarvestingLocation().getLongitude();

            String name = product.getProductName();

            String qty = String.format("%.2f", product.getProductQuantity());

            Bundle bundle = new Bundle();

            bundle.putDouble("lat", lat);
            bundle.putDouble("lon", lon);
            bundle.putString("productName", name);
            bundle.putString("productQty", qty);

            HomeFragment homeFragment = new HomeFragment();

            homeFragment.setArguments(bundle);

            if (context instanceof MainActivity) {

                ((MainActivity) context).loadFragment(homeFragment);

            }

        });

        /// for location

    }

    /// product status change

    private void changeProductAvailability(Product product, Context context) {

        if (currentAdmin != null) {

            /// if admin login

            if (productStatus == true) {

                /// if product available

                AlertHelper.showConfirmation(context, "Change Product Status", "Are you sure you want to block" + " " + product.getProductName(), () -> {

                    firebaseFirestore.collection("product").document(product.getProductId()).update("productStatus.pStatusId", productNotAvailableStatusId, "productStatus.pStatusName", productNotAvailableStatusName).addOnSuccessListener(onSuccess -> {

                        AlertHelper.showSuccess(context, "Updated", "Product status changed successfully");

                        productStatus = false;

                    }).addOnFailureListener(onFail -> {

                        AlertHelper.showSuccess(context, "Error", "Product status changed Error" + " " + onFail.getMessage());

                    });

                });

            } else {

                AlertHelper.showConfirmation(context, "Change Product Status", "Are you sure you want to unblock" + " " + product.getProductName(), () -> {

                    firebaseFirestore.collection("product").document(product.getProductId()).update("productStatus.pStatusId", productAvailableStatusId, "productStatus.pStatusName", productAvailableStatusName).addOnSuccessListener(onSuccess -> {

                        AlertHelper.showSuccess(context, "Updated", "Product status changed successfully");

                        productStatus = true;

                    }).addOnFailureListener(onFail -> {

                        AlertHelper.showSuccess(context, "Error", "Product status changed Error" + " " + onFail.getMessage());

                    });

                });

            }

        } else {

            /// if not login
            AlertHelper.showError(context, "Access Denied", "Please login to account");

            Intent goToLogin = new Intent(context, LoginActivity.class);
            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(goToLogin);

        }

    }

    /// product status change

    /// delete product

    private void deleteConfirm(Product product, Context context) {

        if (currentAdmin != null) {

            /// if admin in

            firebaseFirestore.collection("orders").whereEqualTo("product.productId", product.getProductId()).whereIn("orderStatus.orderStatusId", productOrderePendingId).get().addOnSuccessListener(onSuccess -> {

                /// if onSuccess

                if (onSuccess != null && !onSuccess.isEmpty()) {

                    /// if product have pending orders

                    AlertHelper.showError(context, "Warning", "Product have orders, Deleting product is cancel");

                }else{

                    /// if product dont have pending orders

                    AlertHelper.showConfirmation(context,"Delete Confirm", "Are you sure you want to delete"+" "+product.getProductName(), () -> {

                        deleteProduct(product,context); ///call the deleteProduct

                    });

                }

            }).addOnFailureListener(onFail -> {

                /// if not found

                AlertHelper.showError(context, "Error", "Product delete error");
                Log.i("Product error", "delete error", onFail);

            });

        }else{

            /// if not login
            AlertHelper.showError(context, "Access Denied", "Please login to account");

            Intent goToLogin = new Intent(context, LoginActivity.class);
            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(goToLogin);

        }

    }

    private void deleteProduct(Product product, Context context) {

        if (currentAdmin != null) {

            /// if admin login, start delete

            firebaseFirestore.collection("product").document(product.getProductId()).delete().addOnSuccessListener(deleteSuccess -> {

                if (deleteSuccess != null) {

                    AlertHelper.showSuccess(context, "Delete", "Product"+" "+product.getProductName()+" "+"delete successfully");

                }else{

                    AlertHelper.showSuccess(context, "Delete", "Product"+" "+product.getProductName()+" "+"delete successfully");

                }

            }).addOnFailureListener(onFail -> {

                AlertHelper.showError(context, "Error", "Product delete error");
                Log.i("Product error", "delete error", onFail);

            });

        }else{

            /// if not login
            AlertHelper.showError(context, "Access Denied", "Please login to account");

            Intent goToLogin = new Intent(context, LoginActivity.class);
            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(goToLogin);

        }

    }

    /// delete product

    @Override
    public int getItemCount() {

        return productList != null ? productList.size() : 0;

    }

    public void updateProductSearch(List<Product> productList) {

        this.productList = productList;

        notifyDataSetChanged();

    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        private ItemProductsBinding itemProductsBinding;

        public ProductViewHolder(ItemProductsBinding itemProductsBinding) {

            super(itemProductsBinding.getRoot());
            this.itemProductsBinding = itemProductsBinding;

        }


    }

}
