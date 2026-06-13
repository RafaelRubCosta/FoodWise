package com.foodwise.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.foodwise.notification.NotificationHelper;

public class NotificationReceiver extends BroadcastReceiver {

    // Recebe o disparo do alarme e exibe a notificação ao usuário.
    @Override
    public void onReceive(Context context, Intent intent) {

        String foodName = intent.getStringExtra("food_name");
        String foodValidade = intent.getStringExtra("food_validade");

        if (foodName == null) {
            foodName = "Alimento";
        }

        if (foodValidade == null) {
            foodValidade = "breve";
        }

        NotificationHelper.showNotification(
                context,
                "Alimento próximo ao vencimento",
                foodName + " vence em " + foodValidade + "."
        );
    }
}