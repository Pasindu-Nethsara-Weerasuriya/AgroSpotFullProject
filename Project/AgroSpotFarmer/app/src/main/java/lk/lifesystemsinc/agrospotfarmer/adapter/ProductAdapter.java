package lk.lifesystemsinc.agrospotfarmer.adapter;

import android.content.Context;
import android.os.Bundle;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.activity.MainActivity;
import lk.lifesystemsinc.agrospotfarmer.databinding.ActivityUpdateProductBinding;
import lk.lifesystemsinc.agrospotfarmer.databinding.ItemProductBinding;
import lk.lifesystemsinc.agrospotfarmer.fragment.HomeFragment;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.model.Product;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList; ///define the product list

    public ProductAdapter(List<Product> productList) { /// constructor for define data when create the adapter

        this.productList = productList;

    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { /// get the xml design to memory and create the Binding

        /// inflate the layout(show the truly)

        ItemProductBinding itemProductBinding = ItemProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new ProductViewHolder(itemProductBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        /// on bind view holder use to fill the every details in the cards we use this

        Product product = productList.get(position); ///get the product where in the position

        /// load the product image

        Glide.with(holder.itemView.getContext()).load(product.getImageUrl()).placeholder(R.drawable.img_carrot_image).into(holder.itemProductBinding.productImageId);

        /// load the product image

        holder.itemProductBinding.productNameId.setText(product.getProductName()); ///set the product name

        holder.itemProductBinding.productQuantityId.setText(String.format( "%.1f",product.getProductQuantity()));

        holder.itemProductBinding.productPriceId.setText(String.format("%.2f", product.getProductPricePerKilo()));

        holder.itemProductBinding.harvestingOnDateId.setText(product.getProductHarvestingDate());

        holder.itemProductBinding.availabilityShowId.setText(product.getProductStatus().getpStatusName());

        /// when click the buttons events

        //update btn

        holder.itemProductBinding.productUpdateBtnId.setOnClickListener(onUpdate -> {

            showUpdateBottomSheet(product, holder.itemView.getContext(), position);

        });

        //update btn

        /// when click the buttons events

        /// for product delete

        holder.itemProductBinding.productDeleteBtnId.setOnClickListener(onClick -> {

            new AlertDialog.Builder(onClick.getContext()).setTitle("Delete Product").setMessage("Are you sure you want to delete this product").setPositiveButton("Yes", (dialog, which) -> {

                if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) { /// get the photo from storage

                    StorageReference imgStorageReference = FirebaseStorage.getInstance().getReferenceFromUrl(product.getImageUrl());

                    imgStorageReference.delete().addOnSuccessListener(unused ->  {

                        deleteFirestoreDocument(product, position, onClick.getContext()); ///after photo delete delete the firestore data

                    }).addOnFailureListener(onFail -> {

                        deleteFirestoreDocument(product, position, onClick.getContext()); ///if photo not delete de;ete only data in firestore

                    });

                }else {

                    deleteFirestoreDocument(product, position, onClick.getContext());

                }

            }).setNegativeButton("No", null).show();

        });

        /// for product delete

        /// for when click map icon

        holder.itemProductBinding.productMapViewId.setOnClickListener(onClick -> {

            if (product.getHarvestingLocation() != null) {

                Bundle bundle = new Bundle();

                bundle.putDouble("lat", product.getHarvestingLocation().getLatitude());
                bundle.putDouble("lon", product.getHarvestingLocation().getLongitude());
                bundle.putString("productName", product.getProductName());
                bundle.putString("productQty",String.valueOf(product.getProductQuantity()));

                HomeFragment homeFragment = new HomeFragment();
                homeFragment.setArguments(bundle);

                if (onClick.getContext() instanceof MainActivity) {

                    ((MainActivity) onClick.getContext()).loadFragment(homeFragment);

                }

            }

        });

        /// for when click map icon

    }

    /// update product sheet

    private void showUpdateBottomSheet(Product product, Context context, int position) {

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);

        /// inflate the new XML file

        ActivityUpdateProductBinding activityUpdateProductBinding = ActivityUpdateProductBinding.inflate(LayoutInflater.from(context));

        bottomSheetDialog.setContentView(activityUpdateProductBinding.getRoot());

        /// inflate the new XML file

        TextWatcher totalCalculator = new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                try {

                    String ProductQuentity = activityUpdateProductBinding.updateProductProductQuantityId.getText().toString();

                    String ProductPrice = activityUpdateProductBinding.updateProductProductPricePreKiloId.getText().toString();

                    if (!ProductQuentity.isEmpty() && !ProductPrice.isEmpty()) {

                        double total = Double.parseDouble(ProductQuentity) * Double.parseDouble(ProductPrice);

                        activityUpdateProductBinding.updateProductProductTotalPriceId.setText(String.format("%.2f", total));

                    }

                } catch (Exception e) {

                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        };


        activityUpdateProductBinding.updateProductProductQuantityId.addTextChangedListener(totalCalculator);
        activityUpdateProductBinding.updateProductProductPricePreKiloId.addTextChangedListener(totalCalculator);

        activityUpdateProductBinding.updateProductProductNameId.setText(product.getProductName());
        activityUpdateProductBinding.updateProductProductQuantityId.setText(String.valueOf(product.getProductQuantity()));
        activityUpdateProductBinding.updateProductProductPricePreKiloId.setText(String.valueOf(product.getProductPricePerKilo()));
        activityUpdateProductBinding.updateProductProductTotalPriceId.setText(String.valueOf(product.getProductPriceTotal()));
        activityUpdateProductBinding.updateProductHarvestingDateEditTextId.setText(product.getProductHarvestingDate());

        Glide.with(context).load(product.getImageUrl()).into(activityUpdateProductBinding.UpdateproductImgIconId);

        activityUpdateProductBinding.updateProductBtnId.setOnClickListener(onUpdateClick -> {

            String newQty = activityUpdateProductBinding.updateProductProductQuantityId.getText().toString();
            String newProductPrice = activityUpdateProductBinding.updateProductProductPricePreKiloId.getText().toString();
            String newProductTotal = activityUpdateProductBinding.updateProductProductTotalPriceId.getText().toString();

            if (newQty.isEmpty()) {

                activityUpdateProductBinding.updateProductProductQuantityId.setError("Please fill the product quentity field");
                activityUpdateProductBinding.updateProductProductQuantityId.requestFocus();

                return;

            }

            if (newProductPrice.isEmpty()) {

                activityUpdateProductBinding.updateProductProductPricePreKiloId.setError("Please fill the product price field");
                activityUpdateProductBinding.updateProductProductPricePreKiloId.requestFocus();

                return;

            }

            if (newProductTotal.isEmpty()) {

                activityUpdateProductBinding.updateProductProductTotalPriceId.setError("Please fill the quantity and price per kilo fields");
                activityUpdateProductBinding.updateProductProductPricePreKiloId.requestFocus();

                return;

            }

            double newPPrice  = Double.parseDouble(newProductPrice);

            if (newPPrice <= 0) {

                activityUpdateProductBinding.updateProductProductPricePreKiloId.setError("Price must be grater than 0");
                activityUpdateProductBinding.updateProductProductPricePreKiloId.requestFocus();

                return;

            }

            double newPTotal = Double.parseDouble(newProductTotal);

            if (newPTotal <= 0) {

                activityUpdateProductBinding.updateProductProductTotalPriceId.setError("Total price must be grater than 0");
                activityUpdateProductBinding.updateProductProductPricePreKiloId.requestFocus();

                return;

            }

            /// update product call

            updateFireStoreProducts(product, newQty, newProductPrice, bottomSheetDialog,position, context);

            /// update product call

        });

        bottomSheetDialog.show();

    }

    private void updateFireStoreProducts(Product product, String newQty, String newProductPrice, BottomSheetDialog bottomSheetDialog, int position, Context context) {

        double finalPQty = Double.parseDouble(newQty);

        double finalPprice = Double.parseDouble(newProductPrice);

        double finalTotal = finalPQty * finalPprice;

        FirebaseFirestore.getInstance().collection("product").document(product.getProductId()).update("productPricePerKilo", finalPprice, "productPriceTotal", finalTotal,"productQuantity",finalPQty).addOnSuccessListener(onUpdate -> {

            product.setProductPricePerKilo(finalPprice);
            product.setProductPriceTotal(finalTotal);
            product.setProductQuantity(finalPQty);

            notifyItemChanged(position);

            bottomSheetDialog.dismiss();

            AlertHelper.showSuccess(context, "Updated", "Product update successfully");

        }).addOnFailureListener(OnFail -> {

            AlertHelper.showError(context, "Update Fail", "Product update fail");

            Log.i("update fail", "update fail", OnFail);

        });

    }

    /// update product sheet

    /// firestore delete data

    private void deleteFirestoreDocument(Product product, int position, Context context) {

        FirebaseFirestore.getInstance().collection("product").document(product.getProductId()).delete().addOnSuccessListener(onDelete -> {

            productList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, productList.size());

            AlertHelper.showSuccess(context, "Deleted", "Product delete successfully");

        });

    }

    /// firestore delete data

    @Override
    public int getItemCount() {

        /// update the how many items on the list

        return productList != null ? productList.size() : 0; ///if list not null show the pro or show nothing

    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder { /// this remember the every views

        ItemProductBinding itemProductBinding; ///use product bindings for get th product id, so didn't get the incorrect ids and avoid null point exception (id obj)

        public ProductViewHolder(ItemProductBinding itemProductBinding) {

            super(itemProductBinding.getRoot()); ///get the root

            this.itemProductBinding = itemProductBinding;

        }

    }

    /// for search method

    public void updateSearchProductList(List<Product> newProductList) {

        this.productList = newProductList;

        notifyDataSetChanged(); ///refresh the recycler view ui

    }

    /// for search method

}
