package lk.lifesystemsinc.agrospotfarmer.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.activity.LoginActivity;
import lk.lifesystemsinc.agrospotfarmer.databinding.ItemWithdrawalRequestBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.manager.UserManager;
import lk.lifesystemsinc.agrospotfarmer.model.Farmer;
import lk.lifesystemsinc.agrospotfarmer.model.Withdrawals;

public class WithdrawalRequestAdapter extends RecyclerView.Adapter<WithdrawalRequestAdapter.WithdrawalsViewHolder> {

    private List<Withdrawals> withdrawalsList; ///define teh withdrawals list

    public WithdrawalRequestAdapter (List<Withdrawals> withdrawalsList) {

        this.withdrawalsList = withdrawalsList;

    }

    /// define the firebase

    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();

    /// define the firebase

    /// define the farmer

    Farmer currentFarmer = UserManager.getInstance().getCurrentUser();

    /// define the farmer

    @NonNull
    @Override
    public WithdrawalsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ItemWithdrawalRequestBinding itemWithdrawalRequestBinding = ItemWithdrawalRequestBinding.inflate(LayoutInflater.from(parent.getContext()),parent, false);

        return new WithdrawalsViewHolder(itemWithdrawalRequestBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull WithdrawalsViewHolder holder, int position) {

        Withdrawals withdrawals = withdrawalsList.get(position);

        holder.itemWithdrawalRequestBinding.withdrawalReqId.setText(withdrawals.getWithdrawalsRequestId());

        holder.itemWithdrawalRequestBinding.withdrawalReqDateId.setText(withdrawals.getWithdrawalReqDate());

        holder.itemWithdrawalRequestBinding.withdrawalAmountId.setText(String.format("%.2f", withdrawals.getWithdrawalAmount()));

        holder.itemWithdrawalRequestBinding.withdrawalStatusId.setText(withdrawals.getWithdrawalStatus().getWithdrawalStatusName());

        /// withdrawal request delete

        holder.itemWithdrawalRequestBinding.withdrawalDeleteBtnId.setOnClickListener(onDeleteWithdrawalReq -> {

            int currentPosition = holder.getBindingAdapterPosition(); ///get the real position on item

            if (currentPosition != RecyclerView.NO_POSITION) {

                deleteWithdrawalRequest(withdrawals, holder, currentPosition, onDeleteWithdrawalReq.getContext());

            }

        });

        /// withdrawal request delete

    }

    private void deleteWithdrawalRequest(Withdrawals withdrawals, WithdrawalsViewHolder holder, int position, Context context) {

       if (currentFarmer != null) {

           /// if farmer is in

            String withdrawakStatusId = withdrawals.getWithdrawalStatus().getWithdrawalStatusId();

            /// check the status in withdrawals

            if (withdrawakStatusId.equals("4")) {

                AlertHelper.showError(context, "Delete Fail", "You can't delete the holding withdrawal requests");

                return;

            }

            /// check the status in withdrawals

           /// if status ok

            firebaseFirestore.collection("withdrawals").document(withdrawals.getWithdrawalsId()).delete().addOnSuccessListener(onDelete -> {

                /// if ok delete

                AlertHelper.showSuccess(context, "Deleted", "Withdrawal requests delete!");

            }).addOnFailureListener(onFail -> {

                /// if the fail

                AlertHelper.showError(context, "Delete Fail", "Withdrawal requests delete fail!");

            });

           /// if status ok

           /// if farmer is in

       }else{

           /// if farmer null

           Intent goToSIgnin = new Intent(holder.itemView.getContext(), LoginActivity.class);
           goToSIgnin.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
           context.startActivity(goToSIgnin);

       }

    }

    @Override
    public int getItemCount() {

        return withdrawalsList != null ? withdrawalsList.size() : 0;

    }

    public static class WithdrawalsViewHolder extends RecyclerView.ViewHolder {

        ItemWithdrawalRequestBinding itemWithdrawalRequestBinding; ///use the item binding

        public WithdrawalsViewHolder (ItemWithdrawalRequestBinding itemWithdrawalRequestBinding) {

            super(itemWithdrawalRequestBinding.getRoot());

            this.itemWithdrawalRequestBinding = itemWithdrawalRequestBinding;

        }

    }

    /// for search

    public void SearchWithdrawalRequest(List<Withdrawals> withdrawalsList) {

        this.withdrawalsList = withdrawalsList;

        notifyDataSetChanged(); ///refresh teh recyclerview
    }

    /// for search

}
