package lk.lifesystemsinc.agrospotadmin.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;

import lk.lifesystemsinc.agrospotadmin.databinding.ItemUsersBinding;
import lk.lifesystemsinc.agrospotadmin.helper.AlertHelper;
import lk.lifesystemsinc.agrospotadmin.manager.UserManager;
import lk.lifesystemsinc.agrospotadmin.model.Admin;
import lk.lifesystemsinc.agrospotadmin.model.Buyer;
import lk.lifesystemsinc.agrospotadmin.model.OrderStatus;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    /// define the var
    private List<Buyer> buyerList;

    private Context context;

    private Admin currentAdmin = UserManager.getInstance().getCurrentUser();

    private FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();

    private List<String> orderStatusesForDelete = Arrays.asList("2");

    /// define the var

    public UserAdapter(List<Buyer> buyerList, Context context) { /// constructor

        this.buyerList = buyerList;

        this.context = context;

    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        /// get the xml design from memory and create binding

        ItemUsersBinding itemUsersBinding = ItemUsersBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new UserViewHolder(itemUsersBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {

        Buyer buyer = buyerList.get(position); ///get the buyers

        holder.itemUsersBinding.userNameId.setText(buyer.getUserName());
        holder.itemUsersBinding.userRegDateId.setText(buyer.getAgreedTimeStamp());
        holder.itemUsersBinding.userEmailId.setText(buyer.getEmailAddress());
        holder.itemUsersBinding.userMobileId.setText(buyer.getMobileNumber());

        holder.itemUsersBinding.callUserBtnId.setOnClickListener(callFarmer -> { /// call the farmer

            if (buyer != null && buyer.getMobileNumber() != null) {

                Intent callBuyer = new Intent(Intent.ACTION_DIAL);

                callBuyer.setData(Uri.parse("tel:" + buyer.getMobileNumber()));

                context.startActivity(callBuyer);

            }

        });

        /// for remove users

        holder.itemUsersBinding.userRemoveBtnId.setOnClickListener(onClick -> {

            Log.i("AgroSpotdelete", "Press the remove btn");

            int currentPos = holder.getBindingAdapterPosition(); ///get the position

            if (currentPos != RecyclerView.NO_POSITION) {

                /// call buyer remove if have position

                Log.i("AgroSpotdelete", "call the load remove");

                loadRemoveBuyer(buyerList.get(currentPos));

                /// call buyer remove if have position

            }

        });

        /// for remove users

    }

    /// delete buyer

    private void loadRemoveBuyer(Buyer buyer) {

        Log.i("AgroSpotdelete", "laod the load remove");

        if (currentAdmin ==  null) {

            /// if admin not login

            Log.i("AgroSpotdelete", "call the load remove, admin null");

            AlertHelper.showError(context, "Access Denied", "Please login to account!");

        }

        /// if admin in

        firebaseFirestore.collection("orders").whereEqualTo("buyer.buyerId", buyer.getBuyerId()).whereIn("orderStatus.orderStatusId", orderStatusesForDelete) .get().addOnSuccessListener(onFind -> {

            Log.i("AgroSpotdelete", "call the load remove, check orders have or no");

            /// check if the buyer have orders

            if (onFind != null && !onFind.isEmpty()) {

                /// if have not delete

                Log.i("AgroSpotdelete", "call the load remove, orders have");

                AlertHelper.showError(context, "Cant Delete", "This user already placed a pending order");

            }else {

                /// if no order delete call

                Log.i("AgroSpotdelete", "call the load remove, check orders and not orders");

                AlertHelper.showConfirmation(context,"Are you sure","Are you sure you want to delete buyer"+" "+buyer.getUserName(), () -> {

                    deleteBuyer(buyer);

                });

            }

            /// if no

        }).addOnFailureListener(onFail -> {

            Log.i("AgroSpotdelete", "call the load remove, fail: ",onFail);

            AlertHelper.showError(context, "Error", "Failed to check buyer, Please try again later");

        });

        /// if admin in

    }

    private void deleteBuyer(Buyer buyer) {

        Log.i("AgroSpotdelete", "call the delete buyer");

        /// statrt teh delete

        firebaseFirestore.collection("buyer").document(buyer.getBuyerId()).delete().addOnSuccessListener(onDelete -> {

            Log.i("AgroSpotdelete", "call the delete buyer, buyer delete");

            AlertHelper.showSuccess(context,"Delete Complete", "Buyer delete successfully");

        }).addOnFailureListener(onFail -> {

            Log.i("AgroSpotdelete", "call the delete buyer, buyer delete fail: ", onFail);

            AlertHelper.showError(context, "Error", "Something went wrong, Please try again later");

        });

        /// statrt teh delete

    }

    /// delete buyer

    @Override
    public int getItemCount() {

        return buyerList != null ? buyerList.size() : 0;

    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        /// this remember the every items

        ItemUsersBinding itemUsersBinding;

        public UserViewHolder(ItemUsersBinding itemUsersBinding) {

            super(itemUsersBinding.getRoot());
            this.itemUsersBinding = itemUsersBinding;

        }

    }

    /// for search

    public void updateSearchUserList(List<Buyer> buyerList) {

        this.buyerList = buyerList;

        notifyDataSetChanged();

    }

    /// for search

}
