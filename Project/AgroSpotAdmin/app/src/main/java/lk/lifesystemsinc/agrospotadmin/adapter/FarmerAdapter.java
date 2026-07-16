package lk.lifesystemsinc.agrospotadmin.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.databinding.ItemFarmersBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Buyer;
import lk.lifesystemsinc.agrospotadmin.model.Farmer;

public class FarmerAdapter extends RecyclerView.Adapter<FarmerAdapter.FarmerViewHolder> {

    /// define the binding
    private ItemFarmersBinding itemFarmersBinding;
    private List<Farmer> farmerList;
    private Context context;

    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();

    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();

    private List<String> orderStatusesForDelete = Arrays.asList("2");

    /// constructor

    public FarmerAdapter(List<Farmer> farmerList, Context context) {

        this.farmerList = farmerList;
        this.context = context;

    }

    /// constructor

    @NonNull
    @Override
    public FarmerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        itemFarmersBinding = ItemFarmersBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new FarmerViewHolder(itemFarmersBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull FarmerViewHolder holder, int position) {

        Farmer farmer = farmerList.get(position); ///get the farmer and set

        holder.itemFarmersBinding.farmerNameId.setText(farmer.getFarmerUserName());
        holder.itemFarmersBinding.farmerRegDateId.setText(farmer.getAgreedTimeStamp());
        holder.itemFarmersBinding.farmerEmailId.setText(farmer.getFarmerEmailAddress());
        holder.itemFarmersBinding.farmerMobileId.setText(farmer.getFarmerMobileNumber());

        /// for call

        holder.itemFarmersBinding.callFarmerBtnId.setOnClickListener(onClick -> {

            if (farmer != null && farmer.getFarmerMobileNumber() != null) {

                /// if farmer and number not null

                Intent callFarmer = new Intent(Intent.ACTION_DIAL);

                callFarmer.setData(Uri.parse("tel:" + farmer.getFarmerMobileNumber()));

                context.startActivity(callFarmer);

            }

        });

        /// for call

        /// for remove farmers

        holder.itemFarmersBinding.farmerRemoveBtnId.setOnClickListener(onClick -> {

            Log.i("AgroSpotdelete", "Press the remove btn");

            int currentPos = holder.getBindingAdapterPosition(); ///get the position

            if (currentPos != RecyclerView.NO_POSITION) {

                /// call buyer remove if have position

                Log.i("AgroSpotdelete", "call the load remove farmer");

                loadRemoveFarmer(farmerList.get(currentPos));

                /// call buyer remove if have position

            }

        });

        /// for remove farmers

    }

    /// delete

    private void loadRemoveFarmer(Farmer farmer) {

        Log.i("AgroSpotdelete", "laod the load remove farmer");

        if (currentAdmin == null) {

            /// if admin not login

            Log.i("AgroSpotdelete", "call the load remove, admin null");

            AlertHelper.showError(context, "Access Denied", "Please login to account!");

        }

        /// if admin in

        firebaseFirestore.collection("orders").whereEqualTo("farmer.farmerId", farmer.getFarmerId()).whereIn("orderStatus.orderStatusId", orderStatusesForDelete).get().addOnSuccessListener(onFind -> {

            Log.i("AgroSpotdelete", "call the load remove, check orders have or no");

            /// check if the buyer have orders

            if (onFind != null && !onFind.isEmpty()) {

                /// if have not delete

                Log.i("AgroSpotdelete", "call the load remove, orders have");

                AlertHelper.showError(context, "Can't Delete", "This farmer already have pending orders");

            } else {

                /// if no order delete call

                Log.i("AgroSpotdelete", "call the load remove, check orders and not orders");

                AlertHelper.showConfirmation(context, "Are you sure", "Are you sure you want to delete farmer" + " " + farmer.getFarmerUserName(), () -> {

                    deleteFarmer(farmer);

                });

            }

            /// if no

        }).addOnFailureListener(onFail -> {

            Log.i("AgroSpotdelete", "call the load remove, fail: ", onFail);

            AlertHelper.showError(context, "Error", "Failed to check farmer, Please try again later");

        });

        /// if admin in

    }

    private void deleteFarmer(Farmer farmer) {

        Log.i("AgroSpotdelete", "call the delete buyer");

        /// statrt teh delete

        firebaseFirestore.collection("farmer").document(farmer.getFarmerId()).delete().addOnSuccessListener(onDelete -> {

            Log.i("AgroSpotdelete", "call the delete farmer, farmer delete");

            AlertHelper.showSuccess(context,"Delete Complete", "Farmer delete successfully");

        }).addOnFailureListener(onFail -> {

            Log.i("AgroSpotdelete", "call the delete farmer, farmer delete fail: ", onFail);

            AlertHelper.showError(context, "Error", "Something went wrong, Please try again later");

        });

        /// statrt teh delete

    }

    /// delete

    @Override
    public int getItemCount() {

        return farmerList != null ? farmerList.size() : 0; ///if null show nothing not null show farmers

    }

    /// define the binding


    public static class FarmerViewHolder extends RecyclerView.ViewHolder {
        /// this remember view

        ItemFarmersBinding itemFarmersBinding;

        public FarmerViewHolder(ItemFarmersBinding itemFarmersBinding) {

            super(itemFarmersBinding.getRoot());

            this.itemFarmersBinding = itemFarmersBinding;

        }

    }

    /// for search

    public void updateSearchFarmerList(List<Farmer> farmerList) {

        this.farmerList = farmerList;

        notifyDataSetChanged();

    }

    /// for search

}
