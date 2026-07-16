package lk.lifesystemsinc.agrospotfarmer.fragment;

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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.adapter.ProductAdapter;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentProductsBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.model.Product;
import lk.lifesystemsinc.agrospotfarmer.model.ProductStatus;

public class ProductsFragment extends Fragment {

    private static final String ActiveProductStatusId = "1";

    /// define teh binding

    private FragmentProductsBinding fragmentProductsBinding;

    /// define teh binding

    private ProductAdapter productAdapter;

    private List<Product> productList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentProductsBinding = FragmentProductsBinding.inflate(inflater,container,false); ///inflate mean xml(layout) file convert to the actual view object

        return fragmentProductsBinding.getRoot(); ///get the parent layout and set

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(productList);

        fragmentProductsBinding.productRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext())); ///set the layout manager to recycler view(because vertical list)
        fragmentProductsBinding.productRecyclerViewId.setAdapter(productAdapter);

        loadProductDataFromFireStore();

        productAdapter = new ProductAdapter(productList); ///create the new product adapter
        fragmentProductsBinding.productRecyclerViewId.setAdapter(productAdapter); ///and set the adapter to recycler view

        /// for search product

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

        /// for search product

    }

    /// product search filter

    private void searchFilter(String searchText) {

        List<Product> filterProductsList = new ArrayList<>();

        for (Product product : productList) {

            if (product.getProductName().toLowerCase().contains(searchText.toLowerCase())) {

                filterProductsList.add(product);

            }

        }

        productAdapter.updateSearchProductList(filterProductsList);

    }

    /// product search filter

    private void loadProductDataFromFireStore() {

        String currentLoginFarmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("product").whereEqualTo("farmer.farmerId", currentLoginFarmerId).whereEqualTo("productStatus.pStatusId",ActiveProductStatusId).get().addOnSuccessListener(QueryOnSuccess -> {

            if (!QueryOnSuccess.isEmpty()){

                for (QueryDocumentSnapshot queryDocumentSnapshot : QueryOnSuccess) { /// convert every document to the Product object and add to list

                    Product product = queryDocumentSnapshot.toObject(Product.class);

                    productList.add(product);

                }

                productAdapter.notifyDataSetChanged();

            }

        }).addOnFailureListener(onFail -> {

            AlertHelper.showError(getContext(), "Loading Fail", "Product loading fail");

            Log.e("FirestoreError", "Error loading products", onFail);

        });

    }
}