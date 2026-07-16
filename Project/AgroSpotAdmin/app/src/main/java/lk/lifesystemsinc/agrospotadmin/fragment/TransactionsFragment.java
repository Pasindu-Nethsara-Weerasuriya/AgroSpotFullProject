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
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.adapter.TransactionsAdapter;
import lk.lifesystemsinc.agrospotadmin.databinding.FragmentTransactionsBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Withdrawals;

public class TransactionsFragment extends Fragment {

    /// define the var
    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();
    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();
    private List<Withdrawals> withdrawalsList;
    private FragmentTransactionsBinding fragmentTransactionsBinding;
    private TransactionsAdapter transactionsAdapter;
    private Context context;

    public static final String WithdrawalStatuspendingId = "1";
    public static final String WithdrawalStatuspendingName = "Pending";

    /// define the var

    public TransactionsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentTransactionsBinding = FragmentTransactionsBinding.inflate(inflater,container,false);

        return fragmentTransactionsBinding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        withdrawalsList = new ArrayList<>();
        transactionsAdapter = new TransactionsAdapter(withdrawalsList,context);

        fragmentTransactionsBinding.transactionRecyclerViewId.setLayoutManager(new LinearLayoutManager(getContext()));
        fragmentTransactionsBinding.transactionRecyclerViewId.setAdapter(transactionsAdapter); ///set the layout

        /// load the transactions

        loadTransactions();

        /// load the transactions

        /// for search

        fragmentTransactionsBinding.searchInputfieldId.addTextChangedListener(new TextWatcher() {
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

    /// load transactions

    private void loadTransactions() {

        Log.i("Transaction", "loadTransaction call");

        if (currentAdmin != null) {

            /// if admin in, load the transactiobs from withdrawals

            Log.i("Transaction", "Admin in");

            firebaseFirestore.collection("withdrawals").whereEqualTo("withdrawalStatus.withdrawalStatusId",WithdrawalStatuspendingId).addSnapshotListener((onSuccess, error) -> {

                if (error != null) {

                    /// if error

                    Log.i("Transaction", "error call", error);

                    AlertHelper.showError(context, "Warning", "Transactions loading fail, Try again later");

                }

                if (onSuccess != null && !onSuccess.isEmpty()) {

                    Log.i("Transaction", "data loading");
                    /// if data have
                    withdrawalsList.clear();
                    withdrawalsList.addAll(onSuccess.toObjects(Withdrawals.class));
                    transactionsAdapter.notifyDataSetChanged();

                }

            });

        }else{

            /// if not login
            Log.i("Transaction", "admin no");
            AlertHelper.showError(context, "Access Denied", "Please login to account");

            Intent goToLogin = new Intent(context, LoginActivity.class);
            goToLogin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(goToLogin);

        }

    }

    /// load transactions

    /// foer search

    private void searchFilter(String searchText){

        List<Withdrawals> filteredWithdrawalsList = new ArrayList<>();

        for (Withdrawals withdrawals : withdrawalsList) {

            if (withdrawals.getWithdrawalsRequestId().toLowerCase().contains(searchText) || withdrawals.getFarmer().getFarmerUserName().toLowerCase().contains(searchText)) {

                filteredWithdrawalsList.add(withdrawals);

            }

        }

        transactionsAdapter.SearchTransactions(filteredWithdrawalsList);

    }

    /// foer search

}