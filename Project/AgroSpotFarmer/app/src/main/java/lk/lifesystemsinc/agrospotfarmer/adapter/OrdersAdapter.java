package lk.lifesystemsinc.agrospotfarmer.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;

import lk.lifesystemsinc.agrospotfarmer.R;
import lk.lifesystemsinc.agrospotfarmer.databinding.FragmentOrdersBinding;
import lk.lifesystemsinc.agrospotfarmer.databinding.ItemOrderBinding;
import lk.lifesystemsinc.agrospotfarmer.helper.AlertHelper;
import lk.lifesystemsinc.agrospotfarmer.model.OrderStatus;
import lk.lifesystemsinc.agrospotfarmer.model.Orders;
import lk.lifesystemsinc.agrospotfarmer.services.AccessTokenUtils;
import lk.lifesystemsinc.agrospotfarmer.services.FcmApiService;
import lk.lifesystemsinc.agrospotfarmer.services.RetrofitClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrdersViewHolder> {

    private static final int orderApprovedStatus = 1;

    private static final int orderDeclineStatus = 3;

    private List<Orders> ordersList;

    /// define the orders list

    public OrdersAdapter(List<Orders> ordersList) { /// constructor for define data when create the adapter

        this.ordersList = ordersList;

    }

    @NonNull
    @Override
    public OrdersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { /// get the xml design to memory and create the Binding

        ///inflate the layout

        ItemOrderBinding itemOrderBinding = ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        return new OrdersViewHolder(itemOrderBinding);

    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onBindViewHolder(@NonNull OrdersViewHolder holder, int position) {

        /// on bind view holder use to fill the every details in the cards we use this

        Orders orders = ordersList.get(position); ///get the product where in the position

        holder.itemOrderBinding.ordersOrderedDateId.setText(orders.getOrderedDate());

        holder.itemOrderBinding.orderInvoiceIdId.setText(orders.getOrderId());

        holder.itemOrderBinding.ordersOrderIdId.setText(orders.getOrderId());

        holder.itemOrderBinding.ordersProductNameId.setText(orders.getProduct().getProductName());

        holder.itemOrderBinding.ordersBuyerNameTxtId.setText(orders.getBuyer().getUserName());

        holder.itemOrderBinding.ordersSellerNameId.setText(orders.getFarmer().getFarmerUserName());

        holder.itemOrderBinding.ordersQuantityTxtId.setText(String.format("%.1f", orders.getOrderQuantity()));

        holder.itemOrderBinding.ordersTotalPriceId.setText(String.format("%.2f", orders.getOrderTotal()));

        holder.itemOrderBinding.ordersPricePerKiloId.setText("LKR" + " " + orders.getPricePreKilo());

        if (orders.getOrderStatus() != null && orders.getOrderStatus().getOrderStatusName().equals("Approved")) {

            /// if order handover approved

            holder.itemOrderBinding.ordersConfirmHandoverBtnId.setVisibility(View.GONE);///hide teh btn

        } else {

            /// if order handover not approved yet

            holder.itemOrderBinding.ordersConfirmHandoverBtnId.setVisibility(View.VISIBLE);///hide teh btn

        }

        /// update the handover

        holder.itemOrderBinding.ordersConfirmHandoverBtnId.setOnClickListener(onHandoverConfirm -> { /// handovre updated

            /// update the orderstatus
            OrderStatus approvedStatus = new OrderStatus();

            approvedStatus.setOrderStatusId(String.valueOf(orderApprovedStatus));

            approvedStatus.setOrderStatusName("Approved");

            FirebaseFirestore.getInstance().collection("orders").document(orders.getPkOrdersId()).update("orderStatus", approvedStatus).addOnSuccessListener(aVoid -> {


                if (orders.getBuyer().getFcmToken() != null) { /// when status update send the notification to buyer

                    triggerNotificationToBuyer(holder.itemView.getContext(),orders.getBuyer().getFcmToken(),"Order Approved!","Farmer has approved your order for " + orders.getProduct().getProductName());

                }

                AlertHelper.showSuccess(onHandoverConfirm.getContext(), "Order Handover", "Order Handover confirm");

            });

        });

        /// update the handover

        /// delete(declined) the order

        holder.itemOrderBinding.ordersDeleteBtnId.setOnClickListener(onCLick -> {

            AlertHelper.showConfirmation(onCLick.getContext(), "Decline Order", "Are you sure you want to decline this order?", () -> {

                /// update the declined status in order

                OrderStatus declinedStatus = new OrderStatus();

                declinedStatus.setOrderStatusId(String.valueOf(orderDeclineStatus));

                declinedStatus.setOrderStatusName("Declined");

                FirebaseFirestore.getInstance().collection("orders").document(orders.getPkOrdersId()).update("orderStatus", declinedStatus).addOnSuccessListener(aVoid -> {

                    /// after update success on fs send notification to buyer

                    if (orders.getBuyer().getFcmToken() != null) {

                        triggerNotificationToBuyer(holder.itemView.getContext(),orders.getBuyer().getFcmToken(), "Order Declined!", "Farmer has declined your order for " + orders.getProduct().getProductName());

                    }

                    Snackbar.make(onCLick,"Order Declined and Buyer Notified!",Snackbar.LENGTH_SHORT).setBackgroundTint(holder.itemView.getContext().getColor(R.color.primary_green)).show();

                }).addOnFailureListener(exception -> {

                    Snackbar.make(onCLick,"Error"+" "+exception.getMessage(),Snackbar.LENGTH_SHORT).setBackgroundTint(holder.itemView.getContext().getColor(R.color.primary_red)).show();

                });

            });

        });

        /// delete(declined) the order

    }

    /// send the notificatipon

    private void triggerNotificationToBuyer(Context context, String buyerToken, String title, String message) {

        new Thread(() -> {

            String accessToken = AccessTokenUtils.getAccessToken(context); ///get the access tokn

            if (accessToken != null) {

                String authHeader = "Bearer " + accessToken;

                /// title and body
                JsonObject notification = new JsonObject();
                notification.addProperty("title", title);
                notification.addProperty("body", message);

                /// message obj token and nityfy
                JsonObject messageDetails = new JsonObject();
                messageDetails.addProperty("token", buyerToken);
                messageDetails.add("notification", notification);

                /// root obj
                JsonObject rootObject = new JsonObject();
                rootObject.add("message", messageDetails);

                /// send server through retrofit

                FcmApiService apiService = RetrofitClient.getClient().create(FcmApiService.class);

                apiService.sendNotofication(authHeader, rootObject).enqueue(new retrofit2.Callback<ResponseBody>() {

                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                        if (response.isSuccessful()) {

                            Log.d("FCM_LOG", "Notification Sent Successfully via v1");

                        } else {

                            Log.e("FCM_LOG", "Response Error: " + response.code() + " - " + response.message());

                        }

                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable throwable) {

                        Log.e("FCM_LOG", "Network Failure: " + throwable.getMessage());

                    }

                });

            } else {

                Log.e("FCM_LOG", "Failed to get Access Token! Check your service-account.json");

            }

        }).start();

    }

    /// send the notificatipon

    @Override
    public int getItemCount() {

        /// update the item on the list

        return ordersList != null ? ordersList.size() : 0;

    }

    public static class OrdersViewHolder extends RecyclerView.ViewHolder {
        /// this remember the every view

        ItemOrderBinding itemOrderBinding;

        /// use order binding to get the ids

        public OrdersViewHolder(ItemOrderBinding itemOrderBinding) {

            super(itemOrderBinding.getRoot()); /// get the root

            this.itemOrderBinding = itemOrderBinding;

        }

    }

    /// for search method

    public void SearchOrdersList(List<Orders> ordersList) {

        this.ordersList = ordersList;

        notifyDataSetChanged(); /// refresh the recycler view

    }

    /// for search method

}
