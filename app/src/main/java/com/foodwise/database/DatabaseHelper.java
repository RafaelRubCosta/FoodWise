package com.foodwise.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import com.foodwise.model.Food;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

// Classe responsável pelo gerenciamento do banco de dados SQLite.
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "foodwise.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_FOODS = "foods";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOME = "nome";
    public static final String COLUMN_QUANTIDADE = "quantidade";
    public static final String COLUMN_VALIDADE = "validade";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableFoods =
                "CREATE TABLE " + TABLE_FOODS + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_NOME + " TEXT NOT NULL, " +
                        COLUMN_QUANTIDADE + " INTEGER NOT NULL, " +
                        COLUMN_VALIDADE + " TEXT NOT NULL" +
                        ");";

        db.execSQL(createTableFoods);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOODS);
        onCreate(db);
    }

    // Insere um novo alimento no banco de dados.
    public long insertFood(Food food) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NOME, food.getNome());
        values.put(COLUMN_QUANTIDADE, food.getQuantidade());
        values.put(COLUMN_VALIDADE, food.getValidade());

        long result = db.insert(TABLE_FOODS, null, values);

        db.close();

        return result;
    }

    // Retorna todos os alimentos cadastrados.
    public List<Food> getAllFoods() {
        List<Food> foodList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_FOODS,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOME));
                int quantidade = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTIDADE));
                String validade = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VALIDADE));

                Food food = new Food(id, nome, quantidade, validade);
                foodList.add(food);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return foodList;
    }

    // Atualiza os dados de um alimento existente.
    public int updateFood(Food food) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NOME, food.getNome());
        values.put(COLUMN_QUANTIDADE, food.getQuantidade());
        values.put(COLUMN_VALIDADE, food.getValidade());

        int result = db.update(
                TABLE_FOODS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(food.getId())}
        );

        db.close();

        return result;
    }

    // Remove um alimento do banco de dados.
    public int deleteFood(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_FOODS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }

}
