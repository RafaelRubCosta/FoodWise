package com.foodwise.notification;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.foodwise.model.Food;
import com.foodwise.preferences.PreferenceManager;
import com.foodwise.receiver.NotificationReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlarmScheduler {

    // Agenda as notificações relacionadas à validade do alimento.
    public static void scheduleFoodAlarm(Context context, Food food) {
        try {
            int notifyDays = PreferenceManager.getNotifyDays(context);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date expirationDate = sdf.parse(food.getValidade());

            if (expirationDate == null) {
                return;
            }

            Calendar startCalendar = Calendar.getInstance();
            startCalendar.setTime(expirationDate);
            startCalendar.add(Calendar.DAY_OF_MONTH, -notifyDays);

            Calendar endCalendar = Calendar.getInstance();
            endCalendar.setTime(expirationDate);

            scheduleDailyAlarms(context, food, startCalendar, endCalendar, 8, 0);
            scheduleDailyAlarms(context, food, startCalendar, endCalendar, 16, 30);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Cria alarmes diários dentro do período configurado pelo usuário.
    private static void scheduleDailyAlarms(
            Context context,
            Food food,
            Calendar startCalendar,
            Calendar endCalendar,
            int hour,
            int minute
    ) {
        Calendar alarmCalendar = (Calendar) startCalendar.clone();

        alarmCalendar.set(Calendar.HOUR_OF_DAY, hour);
        alarmCalendar.set(Calendar.MINUTE, minute);
        alarmCalendar.set(Calendar.SECOND, 0);
        alarmCalendar.set(Calendar.MILLISECOND, 0);

        Calendar finalDate = (Calendar) endCalendar.clone();
        finalDate.set(Calendar.HOUR_OF_DAY, 23);
        finalDate.set(Calendar.MINUTE, 59);
        finalDate.set(Calendar.SECOND, 59);
        finalDate.set(Calendar.MILLISECOND, 999);

        while (!alarmCalendar.after(finalDate)) {

            if (alarmCalendar.getTimeInMillis() > System.currentTimeMillis()) {

                Intent intent = new Intent(context, NotificationReceiver.class);
                intent.putExtra("food_name", food.getNome());
                intent.putExtra("food_validade", food.getValidade());

                int requestCode = generateRequestCode(
                        food.getId(),
                        alarmCalendar.get(Calendar.YEAR),
                        alarmCalendar.get(Calendar.DAY_OF_YEAR),
                        hour,
                        minute
                );

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        context,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager =
                        (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

                if (alarmManager != null) {
                    alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            alarmCalendar.getTimeInMillis(),
                            pendingIntent
                    );
                }
            }

            alarmCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    // Gera um identificador único para cada alarme.
    private static int generateRequestCode(
            int foodId,
            int year,
            int dayOfYear,
            int hour,
            int minute
    ) {
        return Math.abs((foodId + "_" + year + "_" + dayOfYear + "_" + hour + "_" + minute).hashCode());
    }
    public static void cancelFoodAlarm(Context context, Food food) {
        try {
            int notifyDays = PreferenceManager.getNotifyDays(context);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date expirationDate = sdf.parse(food.getValidade());

            if (expirationDate == null) {
                return;
            }

            Calendar startCalendar = Calendar.getInstance();
            startCalendar.setTime(expirationDate);
            startCalendar.add(Calendar.DAY_OF_MONTH, -notifyDays);

            Calendar endCalendar = Calendar.getInstance();
            endCalendar.setTime(expirationDate);

            cancelDailyAlarms(context, food, startCalendar, endCalendar, 8, 0);
            cancelDailyAlarms(context, food, startCalendar, endCalendar, 16, 30);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Cancela alarmes previamente agendados para o alimento.
    private static void cancelDailyAlarms(
            Context context,
            Food food,
            Calendar startCalendar,
            Calendar endCalendar,
            int hour,
            int minute
    ) {
        Calendar alarmCalendar = (Calendar) startCalendar.clone();

        alarmCalendar.set(Calendar.HOUR_OF_DAY, hour);
        alarmCalendar.set(Calendar.MINUTE, minute);
        alarmCalendar.set(Calendar.SECOND, 0);
        alarmCalendar.set(Calendar.MILLISECOND, 0);

        Calendar finalDate = (Calendar) endCalendar.clone();
        finalDate.set(Calendar.HOUR_OF_DAY, 23);
        finalDate.set(Calendar.MINUTE, 59);
        finalDate.set(Calendar.SECOND, 59);
        finalDate.set(Calendar.MILLISECOND, 999);

        while (!alarmCalendar.after(finalDate)) {

            int requestCode = generateRequestCode(
                    food.getId(),
                    alarmCalendar.get(Calendar.YEAR),
                    alarmCalendar.get(Calendar.DAY_OF_YEAR),
                    hour,
                    minute
            );

            Intent intent = new Intent(context, NotificationReceiver.class);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager =
                    (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }

            alarmCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }
}