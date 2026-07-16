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

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.adapter.OrdersAdapter;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentOrdersBinding;
import lk.lifesystemsinc.agrospotfarmer.model.Buyer;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;
import lk.lifesystemsinc.agrospotfarmer.model.Orders;
import lk.lifesystemsinc.agrospotfarmer.model.Product;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding fragmentOrdersBinding;
    /// define the fragment

    private OrdersAdapter ordersAdapter;

    private List<Orders> ordersList;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentOrdersBinding = FragmentOrdersBinding.inflate(inflater, container, false);

        return fragmentOrdersBinding.getRoot(); ///get the parent layout and set

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        fragmentOrdersBinding.OrdersProductRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));

        loadOrdersFromFirestore();

        ordersAdapter = new OrdersAdapter(ordersList); ///create the new ordere list

        fragmentOrdersBinding.OrdersProductRecyclerViewId.setAdapter(ordersAdapter); ///set the adapter to recycler view

        ///for search

        fragmentOrdersBinding.OrdersSearchInputfieldId.addTextChangedListener(new TextWatcher() {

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

        ///for search


    }

    /// search filter

    private void searchFilter(String searchText) {

        List<Orders> filteredOrdersList = new ArrayList<>();

        for (Orders orders : ordersList) {

            if (orders.getOrderId().toLowerCase().contains(searchText.toLowerCase())) {

                filteredOrdersList.add(orders);

            }

        }

        ordersAdapter.SearchOrdersList(filteredOrdersList);

    }

    /// search filter

    private void loadOrdersFromFirestore() {

        String currentFarmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance().collection("orders").whereEqualTo("farmer.farmerId", currentFarmerId).whereEqualTo("paymentStatus.paymentStatusName", "Paid")
                .whereEqualTo("orderStatus.orderStatusName", "Pending").addSnapshotListener((value, error) -> {

            if (error != null) {

                Log.e("AgroSpotLog", "Listen failed.", error);

                return;

            }

            if (value != null) {

                ordersList = new ArrayList<>();

                ordersList.addAll(value.toObjects(Orders.class));

                ordersAdapter = new OrdersAdapter(ordersList);

                fragmentOrdersBinding.OrdersProductRecyclerViewId.setAdapter(ordersAdapter);

            }

        });
    }
}