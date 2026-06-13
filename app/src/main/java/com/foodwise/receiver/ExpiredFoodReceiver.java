package com.foodwise.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.foodwise.database.DatabaseHelper;
import com.foodwise.model.Food;
import com.foodwise.notification.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpiredFoodReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        DatabaseHelper databaseHelper =
                new DatabaseHelper(context);

        List<Food> foods =
                databaseHelper.getAllFoods();

        int expiredCount = 0;

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        Date today = new Date();

        for (Food food : foods) {

            try {

                Date expirationDate =
                        sdf.parse(food.getValidade());

                if (expirationDate != null &&
                        expirationDate.before(today)) {

                    expiredCount++;
                }

            } catch (Exception ignored) {
            }
        }

        if (expiredCount > 0) {

            NotificationHelper.showNotification(
                    context,
                    "⚠ Alimentos vencidos",
                    "Você possui " +
                            expiredCount +
                            " alimento(s) vencido(s)."
            );
        }
    }
}