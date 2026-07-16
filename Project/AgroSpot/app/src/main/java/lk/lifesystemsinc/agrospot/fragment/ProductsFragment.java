package lk.lifesystemsinc.agrospot.fragment;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospot.adapter.BuyerProductAdapter;
import lk.lifesystemsinc.agrospot.databinding.FragmentProductsBinding;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.model.Product;

public class ProductsFragment extends Fragment {

    /// define teh binding

    private FragmentProductsBinding fragmentProductsBinding;

    /// define teh binding

    private BuyerProductAdapter productAdapter;

    private List<Product> productList;

    private Context context;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NotNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentProductsBinding = FragmentProductsBinding.inflate(inflater, container, false); ///inflate mean xml(layout) file convert to the actual view object

        return fragmentProductsBinding.getRoot(); ///get the parent layout and set

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        productList = new ArrayList<>();

        productAdapter = new BuyerProductAdapter(productList, getContext());

        fragmentProductsBinding.productRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext())); ///set the layout manager to recycler view(because vertical list)

        fragmentProductsBinding.productRecyclerViewId.setAdapter(productAdapter);

        loadProductDataFromFireStore();

        productAdapter = new BuyerProductAdapter(productList, getContext()); ///create the new product adapter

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

    /// product loading

    private void loadProductDataFromFireStore() {

        FirebaseFirestore.getInstance().collection("product").whereEqualTo("productStatus.pStatusName","Available").addSnapshotListener((onSuccess, error) -> {

            if (error != null) {

                //if error

                AlertHelper.showError(context, "Product loading fail", "Product loading fail, Please try again later");

            }

            /// if no error

            if (onSuccess != null){

                /// if ok

                productList.clear();
                productList.addAll(onSuccess.toObjects(Product.class));
                productAdapter.notifyDataSetChanged();

            }

            /// if no error

        });

    }

    /// product loading

}