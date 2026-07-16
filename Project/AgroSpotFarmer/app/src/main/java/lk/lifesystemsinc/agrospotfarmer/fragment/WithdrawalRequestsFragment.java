package lk.lifesystemsinc.agrospotfarmer.fragment;

import android.content.Intent;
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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.adapter.WithdrawalRequestAdapter;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentWithdrawalRequestsBinding;
import lk.lifesystemsinc.agrospotfarmer.manager.UserManager;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;
import lk.lifesystemsinc.agrospotfarmer.model.WithdrawalStatus;
import lk.lifesystemsinc.agrospotfarmer.model.Withdrawals;

public class WithdrawalRequestsFragment extends Fragment {

    /// initialize the firestore

    private FirebaseFirestore firebaseFirestore;

    /// initialize the firestore

    /// get teh current login farmer

    Farmer currentFarmer = UserManager.getInstance().getCurrentUser();

    /// get teh current login farmer

    /// get the binding

    private FragmentWithdrawalRequestsBinding fragmentWithdrawalRequestsBinding;

    /// get the binding

    private WithdrawalRequestAdapter withdrawalRequestAdapter;

    private List<Withdrawals> withdrawalsList;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentWithdrawalRequestsBinding = FragmentWithdrawalRequestsBinding.inflate(inflater,container,false);

        return fragmentWithdrawalRequestsBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseFirestore = FirebaseFirestore.getInstance();

        /// create a list for stire withreq

        withdrawalsList = new ArrayList<>();

        /// create a list for stire withreq

        fragmentWithdrawalRequestsBinding.WithdrawalsRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));

        withdrawalRequestAdapter = new WithdrawalRequestAdapter(withdrawalsList); ///create the new withdrawal list

        fragmentWithdrawalRequestsBinding.WithdrawalsRecyclerViewId.setAdapter(withdrawalRequestAdapter);

        /// load the requests

        loadWithdrawalsRequests();

        /// load the requests

        fragmentWithdrawalRequestsBinding.WithdrawalSearchInputfieldId.addTextChangedListener(new TextWatcher() {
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

    }

    private void loadWithdrawalsRequests() {

        if (currentFarmer != null){

            firebaseFirestore.collection("withdrawals").whereEqualTo("farmer.farmerId", currentFarmer.getFarmerId()).addSnapshotListener((value, error) -> {

               if (error != null) {

                   /// check if the erros have

                   Log.i("AgroSpotWallet", "loadWithdrawalsRequests", error);
                   return;

               }

               ///  if no error

                if (value != null) {

                    /// if have the requests

                    withdrawalsList.clear(); ///clear the previous list
                    withdrawalsList.addAll(value.toObjects(Withdrawals.class)); ///load new one
                    withdrawalRequestAdapter.notifyDataSetChanged();

                    Log.i("AgroSpotWallet", "withdrawal req loaded");

                }

               ///  if no error

            });

        }else{

            /// if current farmer is null

            Intent goToSignIn = new Intent(getContext(), Long.class);
            goToSignIn.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(goToSignIn);
            getActivity().finish();

        }


    }

    /// for search

    private void searchFilter (String searchText) {

        List<Withdrawals> filteredWithdrawals = new ArrayList<>();

        for (Withdrawals withdrawals : withdrawalsList) {

            if (withdrawals.getWithdrawalsRequestId().toLowerCase().contains(searchText.toLowerCase())) {

                filteredWithdrawals.add(withdrawals);

            }

        }

        withdrawalRequestAdapter.SearchWithdrawalRequest(filteredWithdrawals);

    }

    /// for search

}