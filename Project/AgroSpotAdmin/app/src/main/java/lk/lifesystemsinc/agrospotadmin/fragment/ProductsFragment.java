package lk.lifesystemsinc.agrospotadmin.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.R;
import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.adapter.ProductAdapter;
import lk.lifesystemsinc.agrospotadmin.databinding.FragmentProductsBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Product;

public class ProductsFragment extends Fragment {

    /// define the var

    private FirebaseFirestore firebaseFirestore= FirebaseFirestore.getInstance();
    private List<Product> productList;
    private ProductAdapter  productAdapter;
    private FragmentProductsBinding fragmentProductsBinding;
    private Context context;
    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();

    /// define the var

    public ProductsFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentProductsBinding = FragmentProductsBinding.inflate(inflater,container,false);

        return fragmentProductsBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(productList, getContext());

        /// set the data to recycler view

        fragmentProductsBinding.productRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentProductsBinding.productRecyclerViewId.setAdapter(productAdapter);

        /// laod the products

        loadProducts();

        /// laod the products

        /// for search

        fragmentProductsBinding.searchInputfieldId.addTextChangedListener(new TextWatcher() {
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

    private void loadProducts() {

        if (currentAdmin != null) {

            /// check if the current admin is login and load product

            /// if not null

            firebaseFirestore.collection("product").addSnapshotListener((onSuccess, error) -> {

                if (error != null) {

                    /// if error

                    AlertHelper.showError(context, "Product loading fail", "Product loading fail, Please try again later");

                }

                /// if no error

                if (onSuccess != null && !onSuccess.isEmpty()) {

                    /// if success

                    productList.clear();
                    productList.addAll(onSuccess.toObjects(Product.class));
                    productAdapter.notifyDataSetChanged();

                }

            });

            /// if not null

        }else{

            /// if not login
            AlertHelper.showError(context,"Access Denied", "Please login to account");

            Intent  goToLogin = new Intent(context, LoginActivity.class);
            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(goToLogin);

        }

    }

    /// search filter

    private void searchFilter(String searchText) {

        List<Product> filteredProductList = new ArrayList<>();

        for (Product product : productList) {

            if (product.getFarmer().getFarmerUserName().toLowerCase().contains(searchText.toLowerCase()) || product.getProductName().toLowerCase().contains(searchText)) {

                filteredProductList.add(product);

            }

        }

        productAdapter.updateProductSearch(filteredProductList);

    }

    /// search filter
}