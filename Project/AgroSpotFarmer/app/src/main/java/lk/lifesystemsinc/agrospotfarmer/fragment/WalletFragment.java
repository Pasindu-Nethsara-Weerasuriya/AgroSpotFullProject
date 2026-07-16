package lk.lifesystemsinc.agrospotfarmer.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.codesGenerator.verificationCodegenerator;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentWalletBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.manager.UserManager;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;
import lk.lifesystemsinc.agrospotfarmer.model.FarmerWallet;
import lk.lifesystemsinc.agrospotfarmer.model.WithdrawalStatus;
import lk.lifesystemsinc.agrospotfarmer.model.Withdrawals;

public class WalletFragment extends Fragment {

    private static final String withdrawalPendingId = "1";

    private FragmentWalletBinding fragmentWalletBinding;

    private List<String> withdrawalStatusCheckList = Arrays.asList("1","4");

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

    }

    private ListenerRegistration walletListener; ///listner

    private FirebaseFirestore firebaseFirestore;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseFirestore = FirebaseFirestore.getInstance();

        /// load data method call

        loadWalletData(view.getContext());

        /// load data method call

        /// for confirm the withdrawals amount and send req

        fragmentWalletBinding.withdrawaleConfirmWithdrawleAmountBtnId.setOnClickListener(onClick -> {

            Farmer currentFarmer = UserManager.getInstance().getCurrentUser();

            /// check if the farmer bank details are update

            if (currentFarmer.getFarmerBankAccountNumber() ==  null || currentFarmer.getFarmerBankAccountNumber().isEmpty() || currentFarmer.getFarmerBankAccountName() == null || currentFarmer.getFarmerBankAccountName().isEmpty()

            || currentFarmer.getFarmerAccountBank() == null || currentFarmer.getFarmerAccountBank().isEmpty()){

                /// if empty

                new AlertDialog.Builder(getContext()).setTitle("Bank Details Required").setMessage("Please update your bank details in profile section").setPositiveButton("Go To Profile", (dialog, which) -> {

                    getParentFragmentManager().beginTransaction().replace(R.id.fragment_container_id, new ProfileFragment()).addToBackStack(null).commit();

                }).setNegativeButton("Cancel", null).show();

                return;

            }

            /// check if the farmer bank details are update

            /// get teh withdrawal amount

            String withdrawalAmount = fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.getText().toString();

            /// get teh withdrawal amount

            /// validations

            if (withdrawalAmount.isEmpty()) {

                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.setError("Enter the amount want to withdrawal");
                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.requestFocus();
                return;

            }

            /// convert the withdrawal amount to double if not empty

            double currentBalance = Double.parseDouble(fragmentWalletBinding.walletTotalSellingPriceId.getText().toString()); ///get the current balance

            double requestedWithdrawalAmount = Double.parseDouble(withdrawalAmount);

            /// convert the withdrawal amount to double if not empty

            if (requestedWithdrawalAmount <= 0) {

                /// if less than 0 or 0

                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.setError("Amount must be grater than 0");
                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.requestFocus();
                return;

            } else if (requestedWithdrawalAmount > currentBalance) {

                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.setError("withdrawal amount cant be more than total selling");
                fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.requestFocus();
                return;

            }else {

                /// if all ok, send the request

                sendWithdrawalrequest(requestedWithdrawalAmount, onClick.getContext());

            }

            /// validations

        });

        /// for confirm the withdrawals amount and send req

        fragmentWalletBinding.withdrawalSeeWithdrawalesBtnId.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                Fragment WithdrawalsRequestFragment = new WithdrawalRequestsFragment();

                getParentFragmentManager().beginTransaction().replace(R.id.fragment_container_id, WithdrawalsRequestFragment).addToBackStack(null).commit();

            }

        });

    }

    /// request the withdrawal

    private void sendWithdrawalrequest(double requestedWithdrawalAmount, Context context) {

        firebaseFirestore = FirebaseFirestore.getInstance();

        /// get teh farmer

        Farmer currentFarmer = UserManager.getInstance().getCurrentUser();

        /// get teh farmer

        firebaseFirestore.collection("withdrawals").whereEqualTo("farmer.farmerId", currentFarmer.getFarmerId()).whereIn("withdrawalStatus.withdrawalStatusId", withdrawalStatusCheckList).get().addOnSuccessListener(onSuccessSnapshot -> {

            if (!onSuccessSnapshot.isEmpty()){

                /// if request not empty

                AlertHelper.showError(context, "Request Cancel", "You already have a pending withdrawal request!");

            }else{

                processedToSaveWithdrawal(requestedWithdrawalAmount, currentFarmer, context);

            }

        }).addOnFailureListener(onError -> {

            AlertHelper.showError(context, "Error", "Error checking existing requests");

            Log.i("AgroSpotWallet", "Error checking existing requests", onError);

        });

    }

    private void processedToSaveWithdrawal(double requestedWithdrawalAmount, Farmer currentFarmer, Context context) {

        /// get the withdrawal req

        WithdrawalStatus pendinWithdrawalStatus = new WithdrawalStatus();
        pendinWithdrawalStatus.setWithdrawalStatusId(withdrawalPendingId);
        pendinWithdrawalStatus.setWithdrawalStatusName("Pending");

        /// get the withdrawal req

        String withdrawalReqId = verificationCodegenerator.generateCode();

        /// create a new withdrawal obj

        Withdrawals withdrawals = new Withdrawals();

        withdrawals.setWithdrawalsId(UUID.randomUUID().toString());
        withdrawals.setWithdrawalsRequestId(withdrawalReqId);
        withdrawals.setWithdrawalReqDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        withdrawals.setWithdrawalAmount(requestedWithdrawalAmount);
        withdrawals.setWithdrawalStatus(pendinWithdrawalStatus);
        withdrawals.setFarmer(currentFarmer);

        /// create a new withdrawal obj

        /// save data tp firestore

        firebaseFirestore.collection("withdrawals").document(withdrawals.getWithdrawalsId()).set(withdrawals).addOnSuccessListener(onSuccess -> {

            Log.i("AgroSpotWallet", "sendWithdrawalrequest");

            AlertHelper.showSuccess(context, "Send Request", "Request sent! Admin will verify soon");

            fragmentWalletBinding.withdrawalWithdrawleAmountTxtId.setText(""); ///empty the fields

        }).addOnFailureListener(onFail -> {

            Log.i("AgroSpotWallet", "withdrawal req error", onFail);

            AlertHelper.showError(context, "Request Failed", "Request sent fail!Try again later");

        });

        /// save data tp firestore

    }

    /// request the withdrawal

    /// load data method

    private void loadWalletData(Context context) {

        if (UserManager.getInstance().getCurrentUser() != null) {

            /// if use not null

            /// get the farmer id

            String farmerId = UserManager.getInstance().getCurrentUser().getFarmerId();

            /// get the farmer id

            /// create the realtime listner for wallet

            DocumentReference walletRef = firebaseFirestore.collection("farmerWallet").document(farmerId);

            walletListener = walletRef.addSnapshotListener((walletSnapSHot, error) -> {

                if (error != null) {

                    /// check if have error

                    Log.i("AgroSpotWallet", "Listner faild error found", error);

                    return;

                }

                /// if no error found

                if (walletSnapSHot != null && walletSnapSHot.exists()) {

                    /// if no error check if there is wallet name farmerWallets and if its exists

                    FarmerWallet farmerWallet = walletSnapSHot.toObject(FarmerWallet.class); ///assign

                    if (farmerWallet != null) {

                        /// if farmer wallet not null update ui

                        fragmentWalletBinding.walletTodaySellingPriceId.setText(String.format(Locale.getDefault(), "%.2f", farmerWallet.getTodaySellings())); ///to day sellings
                        fragmentWalletBinding.walletTotalSellingPriceId.setText(String.format(Locale.getDefault(), "%.2f", farmerWallet.getTotalSellings())); /// total sellings

                    }

                }else{

                    /// if farmer have no wallet

                    fragmentWalletBinding.walletTodaySellingPriceId.setText("0.00"); ///today sellings
                    fragmentWalletBinding.walletTotalSellingPriceId.setText("0.00"); /// total sellings

                }

                /// if no error found

            });

            /// create the realtime listner for wallet


        }else{

            /// if user null

        }

    }

    /// load data method

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        fragmentWalletBinding = FragmentWalletBinding.inflate(inflater, container,false);

        return fragmentWalletBinding.getRoot();

    }

    @Override
    public void onDestroyView() { /// for stop memory leak

        super.onDestroyView();

        if (walletListener != null) {

            walletListener.remove();

        }

        fragmentWalletBinding = null;


    }
}