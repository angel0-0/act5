package com.angel.act5;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory;
    private TextView tvDate, tvTime;
    private EditText etDescription;
    private ImageButton ibPickTime, ibPickDate, ibAdd, ibClear;
    private ListView lvItems;
    private Calendar selected;
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        etDescription = findViewById(R.id.etDescription);
        ibPickTime = findViewById(R.id.ibPickTime);
        ibPickDate = findViewById(R.id.ibPickDate);
        ibAdd = findViewById(R.id.ibAdd);
        ibClear = findViewById(R.id.ibClear);
        lvItems = findViewById(R.id.lvItems);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.categorias, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lvItems.setAdapter(listAdapter);

        selected = Calendar.getInstance();
        updateDateTimeLabels();

        ibPickDate.setOnClickListener(v -> showDatePickerDialog());
        ibPickTime.setOnClickListener(v -> showTimePickerDialog());
        ibAdd.setOnClickListener(v -> addItemToList());
        ibClear.setOnClickListener(v -> showClearAllConfirmationDialog());

        lvItems.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteConfirmationDialog(position);
            return true; // Indica que el evento ha sido consumido
        });
    }

    private void updateDateTimeLabels() {
        tvDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(selected.getTime()));
        tvTime.setText(new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(selected.getTime()));
    }

    private void showDatePickerDialog() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, monthOfYear, dayOfMonth) -> {
            selected.set(Calendar.YEAR, year);
            selected.set(Calendar.MONTH, monthOfYear);
            selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeLabels();
        };

        new DatePickerDialog(MainActivity.this, dateSetListener,
                selected.get(Calendar.YEAR),
                selected.get(Calendar.MONTH),
                selected.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePickerDialog() {
        TimePickerDialog.OnTimeSetListener timeSetListener = (view, hourOfDay, minute) -> {
            selected.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selected.set(Calendar.MINUTE, minute);
            updateDateTimeLabels();
        };

        new TimePickerDialog(MainActivity.this, timeSetListener,
                selected.get(Calendar.HOUR_OF_DAY),
                selected.get(Calendar.MINUTE), true).show(); // true for 24-hour view
    }

    private void addItemToList() {
        String category = spinnerCategory.getSelectedItem().toString();
        String date = tvDate.getText().toString();
        String time = tvTime.getText().toString();
        String description = etDescription.getText().toString().trim();

        if (description.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_descripcion_vacia), Toast.LENGTH_SHORT).show();
            return;
        }

        String itemDetails = category + " - " + date + " " + time + "\n" + description;
        items.add(itemDetails);
        listAdapter.notifyDataSetChanged();
        etDescription.setText(""); // Limpiar el campo de descripción
        Toast.makeText(this, getString(R.string.toast_agregado), Toast.LENGTH_SHORT).show();
    }

    private void showDeleteConfirmationDialog(final int position) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_eliminar))
                .setMessage(getString(R.string.dialog_message_eliminar_elemento))
                .setPositiveButton(getString(R.string.dialog_button_si), (dialog, which) -> {
                    items.remove(position);
                    listAdapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, getString(R.string.toast_elemento_eliminado), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.dialog_button_no), null)
                .show();
    }

    private void showClearAllConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_limpiar_todo))
                .setMessage(getString(R.string.dialog_message_limpiar_todo))
                .setPositiveButton(getString(R.string.dialog_button_si), (dialog, which) -> {
                    items.clear();
                    listAdapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, getString(R.string.toast_lista_limpiada), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.dialog_button_no), null)
                .show();
    }
}