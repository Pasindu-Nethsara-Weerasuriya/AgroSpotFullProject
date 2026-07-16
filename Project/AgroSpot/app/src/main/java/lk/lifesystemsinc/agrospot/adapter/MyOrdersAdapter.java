package lk.lifesystemsinc.agrospot.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import lk.lifesystemsinc.agrospot.R;
import lk.lifesystemsinc.agrospot.activity.MainActivity;
import lk.lifesystemsinc.agrospot.databinding.ItemMyOrdersBinding;
import lk.lifesystemsinc.agrospot.helpers.AlertHelper;
import lk.lifesystemsinc.agrospot.model.Orders;

public class MyOrdersAdapter extends RecyclerView.Adapter<MyOrdersAdapter.OrderViewHolder> {

    private List<Orders> ordersList;
    private Context context;

    public MyOrdersAdapter(List<Orders> ordersList, Context context) {

        this.ordersList = ordersList;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ItemMyOrdersBinding itemMyOrdersBinding = ItemMyOrdersBinding.inflate(LayoutInflater.from(context), parent, false);

        return new OrderViewHolder(itemMyOrdersBinding);

    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {

        Orders order = ordersList.get(position);

        holder.itemMyOrdersBinding.ordersProductNameId.setText(order.getProduct().getProductName());

        holder.itemMyOrdersBinding.ordersProductQuantityId.setText(String.format("%.2f",order.getOrderQuantity()));

        holder.itemMyOrdersBinding.ordersPaidProductPriceId.setText(String.format("%.2f", order.getOrderTotal()));

        holder.itemMyOrdersBinding.ordersProductPriceId.setText(String.format("%.2f", order.getPricePreKilo()));

        holder.itemMyOrdersBinding.orderHarvestingOnDateId.setText(order.getProduct().getProductHarvestingDate());

        /// get images using glide

        Glide.with(context).load(order.getProduct().getImageUrl()).into(holder.itemMyOrdersBinding.ordersProductImageId);

        /// get images using glide

        /// order status change logic
        if (order.getOrderStatus() != null) {

            String status = order.getOrderStatus().getOrderStatusName();

            if (status.equals("Approved")) { /// when order apporved

                holder.itemMyOrdersBinding.ordersAvailabilityShowId.setText("Order Handovered");

                holder.itemMyOrdersBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_green));

            } else if (status.equals("Declined")) { /// when declined

                holder.itemMyOrdersBinding.ordersAvailabilityShowId.setText("Order Declined");
                holder.itemMyOrdersBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_red));

            } else { /// didnt approved yet

                holder.itemMyOrdersBinding.ordersAvailabilityShowId.setText("Waiting Handover");

                holder.itemMyOrdersBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_muted_olive_green));
            }
        } else {

            /// if orders status null

            holder.itemMyOrdersBinding.ordersAvailabilityShowId.setText("Pending");

            holder.itemMyOrdersBinding.availabilityShowCardId.setCardBackgroundColor(context.getColor(R.color.primary_muted_olive_green));

        }

        /// order status change logic

        /// farmer calling method

        holder.itemMyOrdersBinding.productCallFarmerId.setOnClickListener(v -> {

            Intent intent = new Intent(Intent.ACTION_DIAL);

            intent.setData(Uri.parse("tel:" + order.getFarmer().getFarmerMobileNumber()));

            context.startActivity(intent);

        });

        /// farmer calling method

        /// open the map location on product

        holder.itemMyOrdersBinding.ordersMapViewId.setOnClickListener(onClick -> {

            /// get the product latitude and longitude

            double lat = order.getProduct().getHarvestingLocation().getLatitude();
            double lng = order.getProduct().getHarvestingLocation().getLongitude();

            String productName = order.getProduct().getProductName();

            if (lat != 0 && lng != 0) {

                if (context instanceof MainActivity) { /// go to the main activity and call the method sho map

                    ((MainActivity) context).showLocationOnMap(lat, lng, productName);

                }

            } else {

                Toast.makeText(context, "Location not available for this product", Toast.LENGTH_SHORT).show();
            }

        });

        /// open the map location on product

        ///  for delete

        if (order.getOrderStatus() != null && order.getOrderStatus().getOrderStatusName().equalsIgnoreCase("Approved")) {

            /// if order approved show the btn

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setVisibility(View.VISIBLE);

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setAlpha(1.0f);

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setClickable(true);

        } else if (order.getOrderStatus() != null && order.getOrderStatus().getOrderStatusName().equalsIgnoreCase("Declined")) {

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setVisibility(View.VISIBLE);

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setAlpha(1.0f);

            holder.itemMyOrdersBinding.ordersDeleteBtnId.setClickable(true);

        } else {

            /// if not approved, only disable
            holder.itemMyOrdersBinding.ordersDeleteBtnId.setVisibility(View.GONE);
        }

        holder.itemMyOrdersBinding.ordersDeleteBtnId.setOnClickListener(onCLick -> {

            showDeleteConfirmation(order, onCLick.getContext());

        });

        ///  for delete
    }

    /// for delete

    private void showDeleteConfirmation(Orders order, Context context) {

        AlertHelper.showConfirmation(context, "Remove Order", "Are you sure you want to remove this handovered order from your list?", () -> {

            deleteOrderFromFirestore(order.getPkOrdersId(), context);

        });

    }

    private void deleteOrderFromFirestore(String orderId, Context context) {

        /// delete when approved

        FirebaseFirestore.getInstance().collection("orders").document(orderId).delete().addOnSuccessListener(onSuccess-> {

            AlertHelper.showSuccess(context, "Removed", "Order removed from list");

        }).addOnFailureListener(exception -> {

            AlertHelper.showSuccess(context, "Warning", "Order removed failed, Please try again later");

            Log.i("Agrospot", "deleteOrderFromFirestorefail: ", exception);

        });
    }

    /// for delete

    @Override
    public int getItemCount() {

        return ordersList.size();

    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        ItemMyOrdersBinding itemMyOrdersBinding;

        public OrderViewHolder(ItemMyOrdersBinding itemMyOrdersBinding) {

            super(itemMyOrdersBinding.getRoot());

            this.itemMyOrdersBinding = itemMyOrdersBinding;

        }

    }
}
