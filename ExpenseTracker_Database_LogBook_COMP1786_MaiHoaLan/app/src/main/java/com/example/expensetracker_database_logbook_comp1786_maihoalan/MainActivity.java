package com.example.expensetracker_database_logbook_comp1786_maihoalan;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView rvExpenses;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Create Database
        dbHelper = new DatabaseHelper(this);

        rvExpenses = findViewById(R.id.rv_expenses);
        fabAdd = findViewById(R.id.fab_add);

        // get data list from SQLite Database
        expenseList = dbHelper.getAllExpenses();

        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseList, (expense, position) -> {
            showExpenseDialog(expense, position);
        });
        rvExpenses.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showExpenseDialog(null, -1));
    }

    private void showExpenseDialog(Expense expenseToEdit, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_expense, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.et_name);
        EditText etAmount = view.findViewById(R.id.et_amount);
        EditText etDate = view.findViewById(R.id.et_date);
        Spinner spCategory = view.findViewById(R.id.sp_category);

        String[] categories = {"Food", "Transportation", "Utilities", "Entertainment", "Other"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spCategory.setAdapter(spinnerAdapter);

        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view1, year, month, dayOfMonth) -> {
                String formattedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                etDate.setText(formattedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        if (expenseToEdit != null) {
            builder.setTitle("Edit Expense");
            etName.setText(expenseToEdit.getName());
            etAmount.setText(String.valueOf(expenseToEdit.getAmount()));
            etDate.setText(expenseToEdit.getDate());

            if (expenseToEdit.getCategory() != null) {
                int spinnerPosition = spinnerAdapter.getPosition(expenseToEdit.getCategory());
                spCategory.setSelection(spinnerPosition);
            }

            builder.setNeutralButton("Delete", (dialog, which) -> {
                dbHelper.deleteExpense(expenseToEdit.getId());
                refreshList();
                Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
            });
        } else {
            builder.setTitle("Add New Expense");
        }

        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString(); // Get selected category


            if (name.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show();
                return;
            }

            if (expenseToEdit != null) {
                expenseToEdit.setName(name);
                expenseToEdit.setAmount(amount);
                expenseToEdit.setDate(date);
                expenseToEdit.setCategory(category);
                dbHelper.updateExpense(expenseToEdit);
                Toast.makeText(this, "Expense updated", Toast.LENGTH_SHORT).show();
            } else {
                Expense newExpense = new Expense(name, amount, date, category);
                dbHelper.addExpense(newExpense);
                Toast.makeText(this, "Expense added", Toast.LENGTH_SHORT).show();
            }

            refreshList();
            dialog.dismiss();
        });
    }

    private void refreshList() {
        expenseList.clear();
        expenseList.addAll(dbHelper.getAllExpenses());
        adapter.notifyDataSetChanged();
    }
}