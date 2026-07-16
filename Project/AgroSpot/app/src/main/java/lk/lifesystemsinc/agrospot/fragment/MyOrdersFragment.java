package lk.lifesystemsinc.agrospot.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.adapter.MyOrdersAdapter;
import lk.lifesystemsinc.agrospot.databinding.FragmentMyOrdersBinding;
import lk.lifesystemsinc.agrospot.model.Orders;

public class MyOrdersFragment extends Fragment {

    /// get teh bindings and adapter and list

    private FragmentMyOrdersBinding fragmentMyOrdersBinding;

    private MyOrdersAdapter myOrdersAdapter;

    private List<Orders> ordersList = new ArrayList<>();

    /// get teh bindings and adapter and list

    public MyOrdersFragment() {

        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentMyOrdersBinding = FragmentMyOrdersBinding.inflate(inflater, container, false);

        return fragmentMyOrdersBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        fragmentMyOrdersBinding.ordersRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));

        loadMyOrders();

    }

    private void loadMyOrders() {

        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid(); ///get the currenmt login userid

        FirebaseFirestore.getInstance().collection("orders").whereEqualTo("buyer.buyerId", currentUserId).whereEqualTo("paymentStatus.paymentStatusName", "Paid").addSnapshotListener((value, error) -> {

            if (error != null) {

                android.util.Log.e("AgroSpotLog", "Listen failed.", error);

                return;

            }

            if (value != null) {

                ordersList.clear(); ///clear duplcates from list

                /// convert data to obj
                ordersList.addAll(value.toObjects(Orders.class));

                if (myOrdersAdapter == null) {

                    myOrdersAdapter = new MyOrdersAdapter(ordersList, getContext());

                    fragmentMyOrdersBinding.ordersRecyclerViewId.setAdapter(myOrdersAdapter);

                } else {

                    myOrdersAdapter.notifyDataSetChanged();
                }

                android.util.Log.d("AgroSpotLog", "Orders updated in real time");

            }
        });
    }

}