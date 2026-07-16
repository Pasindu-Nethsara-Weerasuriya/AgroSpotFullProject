package lk.lifesystemsinc.agrospotadmin.adapter;

import android.content.Context;
import android.content.Intent;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.activity.LoginActivity;
import lk.lifesystemsinc.agrospotadmin.databinding.ActivitySeeSellerSellingsBinding;
import lk.lifesystemsinc.agrospotadmin.databinding.ItemWithdrawalRequestsBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.FarmerWallet;
import lk.lifesystemsinc.agrospotadmin.model.Withdrawals;

public class TransactionsAdapter extends RecyclerView.Adapter<TransactionsAdapter.TransactionViewHolder> {

    /// define

    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();
    private List<Withdrawals> withdrawalsList;
    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();
    private Context context;
    private static final String DeclinedWithdrawalsStatusId = "3";
    private static final String DeclinedWithdrawalsStatusName = "Declined";

    /// define

    public TransactionsAdapter (List<Withdrawals> withdrawalsList, Context context) {

        this.withdrawalsList = withdrawalsList;
        this.context = context;

    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

       ItemWithdrawalRequestsBinding itemWithdrawalRequestsBinding = ItemWithdrawalRequestsBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new TransactionViewHolder(itemWithdrawalRequestsBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {

        Withdrawals withdrawals = withdrawalsList.get(position);

        holder.itemWithdrawalRequestsBinding.withdrawalReqId.setText(withdrawals.getWithdrawalsRequestId());
        holder.itemWithdrawalRequestsBinding.withdrawalReqDateId.setText(withdrawals.getWithdrawalReqDate());
        holder.itemWithdrawalRequestsBinding.withdrawalSellerNameId.setText(withdrawals.getFarmer().getFarmerUserName());
        holder.itemWithdrawalRequestsBinding.withdrawalSellerEmailId.setText(withdrawals.getFarmer().getFarmerEmailAddress());
        holder.itemWithdrawalRequestsBinding.withdrawalReqAmountId.setText(String.format("%.2f", withdrawals.getWithdrawalAmount()));
        holder.itemWithdrawalRequestsBinding.withdrawalStatusId.setText(withdrawals.getWithdrawalStatus().getWithdrawalStatusName());

        holder.itemWithdrawalRequestsBinding.withdrawalSellerSellingsId.setOnClickListener(onClick -> {

            /// show the bottom sheet

            showSelleingsBottomSheet(withdrawals, onClick.getContext(), position);

            /// show the bottom sheet

        });

        /// approve the requests

        holder.itemWithdrawalRequestsBinding.withdrawalApproveId.setOnClickListener(onClick -> {

            approveWithdrawalRequest(withdrawals, onClick.getContext(), position);

        });

        /// approve the requests

        /// cancelrequests

        holder.itemWithdrawalRequestsBinding.withdrawalCancelId.setOnClickListener(onClick -> {

            cancelWithdrawalRquest(withdrawals,onClick.getContext(), position);

        });

        /// cancelrequests

        /// remove requests

        holder.itemWithdrawalRequestsBinding.withdrawalDeleteBtnId.setOnClickListener(onClick -> {

            cancelWithdrawalRquest(withdrawals,onClick.getContext(), position);

        });

        /// remove requests

    }

    /// cancel request

    private void cancelWithdrawalRquest(Withdrawals withdrawals, Context context, int position) {

        if (currentAdmin != null) {

            /// if admin in

            AlertHelper.showConfirmation(context, "Cancel Confiremation", "Are you sure you want to cancel"+" "+withdrawals.getWithdrawalsRequestId()+" "+"requests", () -> {

                /// if confirm

                firebaseFirestore.collection("withdrawals").document(withdrawals.getWithdrawalsId()).update("withdrawalStatus.withdrawalStatusId", DeclinedWithdrawalsStatusId, "withdrawalStatus.withdrawalStatusName", DeclinedWithdrawalsStatusName).addOnSuccessListener(onSuccess -> {

                    AlertHelper.showSuccess(context, "Cancel Successfully", "Withdrawal Request successfully cancel");
                    notifyItemChanged(position);

                }).addOnFailureListener(onFail -> {

                    AlertHelper.showSuccess(context, "Error", "Failed to cancel withdrawal request");

                    Log.i("AgroSportWithdrawalError", "error", onFail);

                });

                /// if confirm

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

    /// cancel request

    /// requests approve

    private void approveWithdrawalRequest(Withdrawals withdrawals, Context context, int position) {

        if (currentAdmin != null) {

            /// if admin in, get the confirm and do it

            AlertHelper.showConfirmation(context, "Approve withdrawal!", "Are you surecyou want to approve LKR "+ withdrawals.getWithdrawalAmount(), () -> {

                String farmerId = withdrawals.getFarmer().getFarmerId();
                double deductionAmount = withdrawals.getWithdrawalAmount();

                firebaseFirestore.collection("farmerWallet").whereEqualTo("farmer.farmerId", farmerId).get().addOnSuccessListener(onSuccess -> {

                    if (!onSuccess.isEmpty()) {

                        /// if not empty

                        String walletDocId = onSuccess.getDocuments().get(0).getId();
                        FarmerWallet farmerWallet = onSuccess.toObjects(FarmerWallet.class).get(0);

                        if (farmerWallet.getTotalSellings() >= deductionAmount) {

                            /// check if the farmer has money more than deduct amount

                            firebaseFirestore.runTransaction(transaction ->  {

                                transaction.update(firebaseFirestore.collection("withdrawals")
                                        .document(withdrawals.getWithdrawalsId()),"withdrawalStatus.withdrawalStatusId", "2", "withdrawalStatus.withdrawalStatusName", "Approved");

                                double newWalletTotalBalance = farmerWallet.getTotalSellings() - deductionAmount;

                                transaction.update(firebaseFirestore.collection("farmerWallet").document(walletDocId), "totalSellings", newWalletTotalBalance);

                                return null;

                            }).addOnSuccessListener(success -> {

                                AlertHelper.showSuccess(context, "Success", "Withdrawal approved and balance updated!");
                                notifyItemChanged(position);

                            }).addOnFailureListener(onFail -> {

                                AlertHelper.showError(context, "Error", "Transaction failed: " + onFail.getMessage());

                            });

                        }else {

                            AlertHelper.showError(context, "Insufficient Funds", "Farmer didn't have enough funds for approved");

                        }

                    }

                }).addOnFailureListener(fail -> {

                    AlertHelper.showError(context, "Error", "Cant load the wallet data, Please try again later" + fail.getMessage());

                });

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

    /// requests approve

    /// see the sellers sellings

    private void showSelleingsBottomSheet(Withdrawals withdrawals, Context context, int position) {

        String farmerId = withdrawals.getFarmer().getFarmerId(); ///get the farmer id from withdrawals

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);

        ActivitySeeSellerSellingsBinding activitySeeSellerSellingsBinding = ActivitySeeSellerSellingsBinding.inflate(LayoutInflater.from(context));
        bottomSheetDialog.setContentView(activitySeeSellerSellingsBinding.getRoot());

        /// get the farmer wallet details

        firebaseFirestore.collection("farmerWallet").whereEqualTo("farmer.farmerId", farmerId).addSnapshotListener((onSuccess, error) -> {

            if (error != null) {

                AlertHelper.showError(context, "Data loading error", "Cant load the farmer wallet details, please try again later");

            }

            /// if no error

            if (onSuccess != null && !onSuccess.isEmpty()) {

                /// if not null and empty not

                FarmerWallet farmerWallet = onSuccess.toObjects(FarmerWallet.class).get(0);

                activitySeeSellerSellingsBinding.sellingsSellerNameId.setText(farmerWallet.getFarmer().getFarmerUserName());
                activitySeeSellerSellingsBinding.sellingsTodaySellsId.setText(String.format("%.2f", farmerWallet.getTodaySellings()));
                activitySeeSellerSellingsBinding.sellingsTotalSellsId.setText(String.format("%.2f", farmerWallet.getTotalSellings()));

                bottomSheetDialog.show();

            }

            /// if no error

        });

        /// get the farmer wallet details

    }

    /// see the sellers sellings

    @Override
    public int getItemCount() {

        return withdrawalsList != null ? withdrawalsList.size() : 0;

    }

    /// for search

    public void SearchTransactions(List<Withdrawals> withdrawalsList) {

        this.withdrawalsList = withdrawalsList;

        notifyDataSetChanged(); ///refresh teh recyclerview
    }

    /// for search

    public static class TransactionViewHolder extends RecyclerView.ViewHolder{

        ItemWithdrawalRequestsBinding itemWithdrawalRequestsBinding;

        public TransactionViewHolder(ItemWithdrawalRequestsBinding itemWithdrawalRequestsBinding) {

            super(itemWithdrawalRequestsBinding.getRoot());
            this.itemWithdrawalRequestsBinding = itemWithdrawalRequestsBinding;

        }

    }

}
