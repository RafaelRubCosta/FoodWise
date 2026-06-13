package com.foodwise.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.foodwise.R;
import com.foodwise.model.Food;

import java.util.List;

import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.Calendar;

// Adapter responsável por exibir os alimentos na RecyclerView.
public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {
    private List<Food> foodList;
    private OnFoodActionListener listener;
    private boolean expiredList;

    public interface OnFoodActionListener {
        void onEdit(Food food);
        void onRemove(Food food);
    }

    public FoodAdapter(List<Food> foodList,
                       OnFoodActionListener listener,
                       boolean expiredList) {

        this.foodList = foodList;
        this.listener = listener;
        this.expiredList = expiredList;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);

        return new FoodViewHolder(view);
    }

    // Preenche os dados do item e aplica estilos conforme o status do alimento.
    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {

        Food food = foodList.get(position);
        if (expiredList) {
            holder.btnEdit.setVisibility(View.GONE);
        } else {
            holder.btnEdit.setVisibility(View.VISIBLE);
        }

        holder.tvFoodQuantity.setText(String.valueOf(food.getQuantidade()));
        holder.tvFoodExpiration.setText(food.getValidade());
        holder.tvFoodDays.setText(getDaysText(food.getValidade()));


        if (expiredList) {

            holder.tvFoodName.setText("⚠ " + food.getNome());

            holder.tvFoodName.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired)
            );

            holder.tvFoodExpiration.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired)
            );
            holder.layoutFoodInfo.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired_bg)
            );
            holder.tvFoodQuantity.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired)
            );
            holder.tvFoodDays.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired)
            );
        } else {
            holder.tvFoodName.setText(food.getNome());

            holder.tvFoodName.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid)
            );

            holder.tvFoodExpiration.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid)
            );
            holder.layoutFoodInfo.setBackgroundColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid_bg)
            );
            holder.tvFoodQuantity.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid)
            );
            holder.tvFoodDays.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid)
            );
        }
        if (expiredList) {
            holder.tvFoodExpiration.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_expired)
            );
        } else {
            holder.tvFoodExpiration.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.food_valid)
            );
        }
        holder.layoutFoodInfo.setOnClickListener(v -> {
            if (holder.layoutActions.getVisibility() == View.GONE) {
                holder.layoutActions.setVisibility(View.VISIBLE);
            } else {
                holder.layoutActions.setVisibility(View.GONE);
            }
        });
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(food);
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemove(food);
            }
        });

    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {

        TextView tvFoodName;
        TextView tvFoodQuantity;
        TextView tvFoodExpiration;
        TextView tvFoodDays;

        LinearLayout layoutFoodInfo;
        LinearLayout layoutActions;

        Button btnEdit;
        Button btnRemove;

        // ViewHolder responsável por armazenar as referências dos componentes visuais.
        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);

            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvFoodQuantity = itemView.findViewById(R.id.tvFoodQuantity);
            tvFoodExpiration = itemView.findViewById(R.id.tvFoodExpiration);
            tvFoodDays = itemView.findViewById(R.id.tvFoodDays);

            layoutFoodInfo = itemView.findViewById(R.id.layoutFoodInfo);
            layoutActions = itemView.findViewById(R.id.layoutActions);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnRemove = itemView.findViewById(R.id.btnRemove);


            tvFoodDays = itemView.findViewById(R.id.tvFoodDays);

        }
    }
    private String getDaysText(String validade) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            Date expirationDate = sdf.parse(validade);

            if (expirationDate == null) {
                return "";
            }

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            Calendar expiration = Calendar.getInstance();
            expiration.setTime(expirationDate);
            expiration.set(Calendar.HOUR_OF_DAY, 0);
            expiration.set(Calendar.MINUTE, 0);
            expiration.set(Calendar.SECOND, 0);
            expiration.set(Calendar.MILLISECOND, 0);

            long diffMillis = expiration.getTimeInMillis() - today.getTimeInMillis();
            long days = TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (days > 1) {
                return "Faltam " + days + " dia(s)";
            } else if (days == 1) {
                return "Vence amanhã";
            } else if (days == 0) {
                return "Vence hoje";
            } else {
                return "Vencido há " + Math.abs(days) + " dia(s)";
            }

        } catch (Exception e) {
            return "";
        }
    }
}
