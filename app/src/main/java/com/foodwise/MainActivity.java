package com.foodwise;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodwise.adapter.FoodAdapter;
import com.foodwise.database.DatabaseHelper;
import com.foodwise.model.Food;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.widget.TextView;

import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import com.foodwise.preferences.PreferenceManager;

import androidx.appcompat.app.AppCompatDelegate;

import com.foodwise.notification.NotificationHelper;

import com.foodwise.notification.AlarmScheduler;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.app.DatePickerDialog;
import java.util.Calendar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.ImageButton;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvValidFoods;
    private RecyclerView rvExpiredFoods;

    private FoodAdapter validAdapter;
    private FoodAdapter expiredAdapter;

    private DatabaseHelper databaseHelper;

    private List<Food> validFoods;
    private List<Food> expiredFoods;
    private FloatingActionButton btnAddFood;;

    private TextView tvEmptyValid;
    private TextView tvEmptyExpired;
    private ImageButton btnOptions;;

    private TextView tvEmValidade;
    private TextView tvVencido;

    private boolean validExpanded = true;
    private boolean expiredExpanded = true;

    private static final int REQUEST_NOTIFICATION_PERMISSION = 100;
    private TextView tvExpiredWarning;

    // Inicializa os componentes da interface e configura os eventos da tela principal.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (PreferenceManager.isDarkThemeEnabled(this)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        setContentView(R.layout.activity_main);
        NotificationHelper.createNotificationChannel(this);
        requestNotificationPermission();

        rvValidFoods = findViewById(R.id.rvValidFoods);
        rvExpiredFoods = findViewById(R.id.rvExpiredFoods);
        btnAddFood = findViewById(R.id.btnAddFood);
        tvEmptyValid = findViewById(R.id.tvEmptyValid);
        tvEmptyExpired = findViewById(R.id.tvEmptyExpired);
        tvEmValidade = findViewById(R.id.tvEmValidade);
        tvVencido = findViewById(R.id.tvVencido);
        tvExpiredWarning = findViewById(R.id.tvExpiredWarning);

        btnAddFood.setOnClickListener(v -> showAddFoodDialog());

        databaseHelper = new DatabaseHelper(this);

        validFoods = new ArrayList<>();
        expiredFoods = new ArrayList<>();

        setupRecyclerViews();
        loadFoods();
        tvEmptyValid.setVisibility(
                validExpanded && validFoods.isEmpty() ? View.VISIBLE : View.GONE
        );

        tvEmptyExpired.setVisibility(
                expiredExpanded && expiredFoods.isEmpty() ? View.VISIBLE : View.GONE
        );

        btnOptions = findViewById(R.id.btnOptions);

        btnOptions.setOnClickListener(v -> showSettingsDialog());

    }

    private void setupRecyclerViews() {
        validAdapter = new FoodAdapter(validFoods, new FoodAdapter.OnFoodActionListener() {
            @Override
            public void onEdit(Food food) {
                showEditFoodDialog(food);
            }

            @Override
            public void onRemove(Food food) {
                confirmRemoveFood(food);
            }
        }, false);

        expiredAdapter = new FoodAdapter(expiredFoods, new FoodAdapter.OnFoodActionListener() {
            @Override
            public void onEdit(Food food) {

            }

            @Override
            public void onRemove(Food food) {
                confirmRemoveFood(food);
            }
        }, true);

        rvValidFoods.setLayoutManager(new LinearLayoutManager(this));
        rvExpiredFoods.setLayoutManager(new LinearLayoutManager(this));

        rvValidFoods.setAdapter(validAdapter);
        rvExpiredFoods.setAdapter(expiredAdapter);
    }

    // Carrega os alimentos cadastrados e separa entre válidos e vencidos.
    private void loadFoods() {
        validFoods.clear();
        expiredFoods.clear();

        List<Food> allFoods = databaseHelper.getAllFoods();

        for (Food food : allFoods) {
            if (isExpired(food.getValidade())) {
                expiredFoods.add(food);
            } else {
                validFoods.add(food);
            }
        }

        validAdapter.notifyDataSetChanged();
        expiredAdapter.notifyDataSetChanged();
        updateExpiredWarning();

        tvEmptyValid.setVisibility(validFoods.isEmpty() ? View.VISIBLE : View.GONE);
        tvEmptyExpired.setVisibility(expiredFoods.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Verifica se a data de validade já foi ultrapassada.
    private boolean isExpired(String validade) {

        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            Date expirationDate = sdf.parse(validade);

            if (expirationDate == null) {
                return false;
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

            return expiration.before(today);

        } catch (ParseException e) {
            return false;
        }
    }
    // Exibe o formulário para cadastro de um novo alimento.
    private void showAddFoodDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_food, null);

        EditText etFoodName = view.findViewById(R.id.etFoodName);
        EditText etFoodQuantity = view.findViewById(R.id.etFoodQuantity);
        EditText etFoodExpiration = view.findViewById(R.id.etFoodExpiration);

        setupDatePicker(etFoodExpiration);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Adicionar alimento");
        builder.setView(view);

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());

        builder.setPositiveButton("Salvar", null);

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            btnSave.setOnClickListener(v -> {
                String nome = etFoodName.getText().toString().trim();
                String quantidadeText = etFoodQuantity.getText().toString().trim();
                String validade = etFoodExpiration.getText().toString().trim();

                if (nome.isEmpty() || quantidadeText.isEmpty() || validade.isEmpty()) {
                    Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (nome.length() < 2) {
                    Toast.makeText(
                            this,
                            "Nome muito curto",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                int quantidade;

                try {
                    quantidade = Integer.parseInt(quantidadeText);
                } catch (NumberFormatException e) {
                    Toast.makeText(
                            this,
                            "Quantidade inválida",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                if (quantidade <= 0) {
                    Toast.makeText(
                            this,
                            "A quantidade deve ser maior que zero",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                Food food = new Food(nome, quantidade, validade);

                long daysRemaining = getDaysUntilExpiration(validade);

                int notifyDays = PreferenceManager.getNotifyDays(this);

                if (daysRemaining <= notifyDays && daysRemaining >= 0) {

                    Toast.makeText(
                            this,
                            "⚠ Produto próximo da validade (" +
                                    daysRemaining + " dia(s))",
                            Toast.LENGTH_LONG
                    ).show();
                }

                long result = databaseHelper.insertFood(food);

                if (result != -1) {
                    food.setId((int) result);
                    AlarmScheduler.scheduleFoodAlarm(this, food);

                    Toast.makeText(this, "Alimento salvo com sucesso", Toast.LENGTH_SHORT).show();
                    loadFoods();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erro ao salvar alimento", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }
    // Exibe o formulário para edição de um alimento existente.
    private void showEditFoodDialog(Food food) {
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_food, null);

        EditText etFoodName = view.findViewById(R.id.etFoodName);
        EditText etFoodQuantity = view.findViewById(R.id.etFoodQuantity);
        EditText etFoodExpiration = view.findViewById(R.id.etFoodExpiration);

        setupDatePicker(
                etFoodExpiration,
                food.getValidade()
        );

        etFoodName.setText(food.getNome());
        etFoodQuantity.setText(String.valueOf(food.getQuantidade()));
        etFoodExpiration.setText(food.getValidade());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar alimento");
        builder.setView(view);

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.setPositiveButton("Salvar", null);
        builder.setNeutralButton("Excluir tudo", null);

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button btnDelete = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);

            btnDelete.setOnClickListener(v -> {
                confirmRemoveFood(food);
                dialog.dismiss();
            });
            btnSave.setOnClickListener(v -> {
                String nome = etFoodName.getText().toString().trim();
                String quantidadeText = etFoodQuantity.getText().toString().trim();
                String validade = etFoodExpiration.getText().toString().trim();

                if (nome.isEmpty() || quantidadeText.isEmpty() || validade.isEmpty()) {
                    Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (nome.length() < 2) {
                    Toast.makeText(
                            this,
                            "Nome muito curto",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                int quantidade;

                try {
                    quantidade = Integer.parseInt(quantidadeText);
                } catch (NumberFormatException e) {
                    Toast.makeText(
                            this,
                            "Quantidade inválida",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                if (quantidade <= 0) {
                    Toast.makeText(
                            this,
                            "A quantidade deve ser maior que zero",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                food.setNome(nome);
                food.setQuantidade(quantidade);
                food.setValidade(validade);

                int result = databaseHelper.updateFood(food);

                if (result > 0) {
                    AlarmScheduler.scheduleFoodAlarm(this, food);

                    Toast.makeText(this, "Alimento atualizado", Toast.LENGTH_SHORT).show();
                    loadFoods();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erro ao atualizar", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }
    private void confirmRemoveFood(Food food) {
        new AlertDialog.Builder(this)
                .setTitle("Remover alimento")
                .setMessage("Deseja remover \"" + food.getNome() + "\"?")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Remover", (dialog, which) -> {
                    AlarmScheduler.cancelFoodAlarm(this, food);
                    databaseHelper.deleteFood(food.getId());
                    loadFoods();
                    Toast.makeText(this, "Alimento removido", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
    private void showSettingsDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_settings, null);

        CheckBox cbDarkTheme = view.findViewById(R.id.cbDarkTheme);
        Spinner spinnerNotifyDays = view.findViewById(R.id.spinnerNotifyDays);
        cbDarkTheme.setChecked(PreferenceManager.isDarkThemeEnabled(this));

        String[] days = new String[30];

        for (int i = 0; i < 30; i++) {
            days[i] = (i + 1) + " dia(s) antes";
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                days
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNotifyDays.setAdapter(adapter);
        int savedDays = PreferenceManager.getNotifyDays(this);
        spinnerNotifyDays.setSelection(savedDays - 1);

        new AlertDialog.Builder(this)
                .setTitle("Opções")
                .setView(view)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    boolean darkTheme = cbDarkTheme.isChecked();
                    int notifyDays = spinnerNotifyDays.getSelectedItemPosition() + 1;

                    PreferenceManager.saveDarkTheme(this, darkTheme);
                    PreferenceManager.saveNotifyDays(this, notifyDays);

                    rescheduleAllFoodAlarms();

                    if (darkTheme) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    }

                    Toast.makeText(
                            this,
                            "Configuração salva: " + notifyDays + " dia(s) antes",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .setNegativeButton("Voltar", (dialog, which) -> dialog.dismiss())
                .show();
    }
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION
                );
            }
        }
    }
    private void setupDatePicker(EditText editText) {

        editText.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {

                        String date = String.format(
                                "%02d/%02d/%04d",
                                selectedDay,
                                selectedMonth + 1,
                                selectedYear
                        );

                        editText.setText(date);

                    },
                    year,
                    month,
                    day
            );
            dialog.getDatePicker().setMinDate(System.currentTimeMillis());
            dialog.show();
        });
    }
    private void toggleValidSection() {
        validExpanded = !validExpanded;

        rvValidFoods.setVisibility(validExpanded ? View.VISIBLE : View.GONE);
        tvEmptyValid.setVisibility(
                validExpanded && validFoods.isEmpty() ? View.VISIBLE : View.GONE
        );
    }

    private void toggleExpiredSection() {
        expiredExpanded = !expiredExpanded;

        rvExpiredFoods.setVisibility(expiredExpanded ? View.VISIBLE : View.GONE);
        tvEmptyExpired.setVisibility(
                expiredExpanded && expiredFoods.isEmpty() ? View.VISIBLE : View.GONE
        );
    }
    private void rescheduleAllFoodAlarms() {
        List<Food> allFoods = databaseHelper.getAllFoods();

        for (Food food : allFoods) {
            AlarmScheduler.cancelFoodAlarm(this, food);
            AlarmScheduler.scheduleFoodAlarm(this, food);
        }
    }
    private void setupDatePicker(EditText editText, String currentDate) {

        editText.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            try {
                SimpleDateFormat sdf =
                        new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                Date date = sdf.parse(currentDate);

                if (date != null) {
                    calendar.setTime(date);
                }

            } catch (Exception ignored) {
            }

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {

                        String selectedDate = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
                                day,
                                month + 1,
                                year
                        );

                        editText.setText(selectedDate);

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });
    }
    private long getDaysUntilExpiration(String validade) {

        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

            Date expirationDate = sdf.parse(validade);

            if (expirationDate == null) {
                return Long.MAX_VALUE;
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

            long diff =
                    expiration.getTimeInMillis() - today.getTimeInMillis();

            return diff / (1000 * 60 * 60 * 24);

        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    // Atualiza o aviso visual indicando a quantidade de alimentos vencidos.
    private void updateExpiredWarning() {

        int expiredCount = expiredFoods.size();

        if (expiredCount == 0) {

            tvExpiredWarning.setText("✅ Nenhum alimento vencido");

            tvExpiredWarning.setTextColor(
                    ContextCompat.getColor(this, R.color.food_valid)
            );

        } else {

            tvExpiredWarning.setText(
                    "⚠ Você possui " +
                            expiredCount +
                            " alimento(s) vencido(s)"
            );

            tvExpiredWarning.setTextColor(
                    ContextCompat.getColor(this, R.color.food_expired)
            );
        }
    }
}