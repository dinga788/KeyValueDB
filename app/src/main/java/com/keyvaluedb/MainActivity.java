package com.keyvaluedb;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {
    private EditText etKey, etValue;
    private TextView tvResult;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etKey = findViewById(R.id.etKey);
        etValue = findViewById(R.id.etValue);
        tvResult = findViewById(R.id.tvResult);

        db = new DatabaseHelper(this);
        try {
            db.copyDatabase();
        } catch (IOException e) {
            Toast.makeText(this, "Ошибка БД", Toast.LENGTH_SHORT).show();
        }

        findViewById(R.id.btnInsert).setOnClickListener(v -> insert());
        findViewById(R.id.btnSelect).setOnClickListener(v -> select());
        findViewById(R.id.btnUpdate).setOnClickListener(v -> update());
        findViewById(R.id.btnDelete).setOnClickListener(v -> delete());
    }

    private void insert() {
        String key = etKey.getText().toString().trim();
        String value = etValue.getText().toString().trim();
        if (key.isEmpty() || value.isEmpty()) {
            Toast.makeText(this, "Заполните поля", Toast.LENGTH_SHORT).show();
            return;
        }
        if (db.exists(key)) {
            showError("Ошибка", "Ключ уже существует!");
        } else {
            if (db.insert(key, value)) {
                Toast.makeText(this, "Добавлено!", Toast.LENGTH_SHORT).show();
                etKey.setText("");
                etValue.setText("");
            }
        }
    }

    private void select() {
        String key = etKey.getText().toString().trim();
        if (key.isEmpty()) {
            Toast.makeText(this, "Введите ключ", Toast.LENGTH_SHORT).show();
            return;
        }
        String value = db.getValue(key);
        if (value != null) {
            tvResult.setText("Результат: " + value);
            etValue.setText(value);
        } else {
            showError("Ошибка", "Ключ не найден!");
        }
    }

    private void update() {
        String key = etKey.getText().toString().trim();
        String newValue = etValue.getText().toString().trim();
        if (key.isEmpty() || newValue.isEmpty()) {
            Toast.makeText(this, "Заполните поля", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!db.exists(key)) {
            showError("Ошибка", "Ключ не найден!");
        } else {
            db.update(key, newValue);
            Toast.makeText(this, "Обновлено!", Toast.LENGTH_SHORT).show();
        }
    }

    private void delete() {
        String key = etKey.getText().toString().trim();
        if (key.isEmpty()) {
            Toast.makeText(this, "Введите ключ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!db.exists(key)) {
            showError("Ошибка", "Ключ не найден!");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Удаление")
                .setMessage("Удалить ключ \"" + key + "\"?")
                .setPositiveButton("Да", (d, w) -> {
                    db.delete(key);
                    Toast.makeText(this, "Удалено!", Toast.LENGTH_SHORT).show();
                    etKey.setText("");
                    etValue.setText("");
                    tvResult.setText("Результат: ");
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void showError(String title, String msg) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }
}