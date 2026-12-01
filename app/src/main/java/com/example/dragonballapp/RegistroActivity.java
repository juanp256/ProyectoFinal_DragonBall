package com.example.dragonballapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegistroActivity extends AppCompatActivity {

    EditText edt_nombre, edt_correo, edt_password, edt_fecha;
    Button btn_registrar;
    TextView txt_volver_login;
    RequestQueue queue;
    final Calendar calendario = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        edt_nombre = findViewById(R.id.edt_nombre);
        edt_correo = findViewById(R.id.edt_correo);
        edt_password = findViewById(R.id.edt_password);
        edt_fecha = findViewById(R.id.edt_fecha);
        btn_registrar = findViewById(R.id.btn_registrar);
        txt_volver_login = findViewById(R.id.txt_volver_login);
        queue = Volley.newRequestQueue(this);

        edt_fecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarCalendario();
            }
        });

        btn_registrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registrar();
            }
        });

        txt_volver_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void mostrarCalendario() {
        DatePickerDialog dialogo = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker picker, int year, int month, int day) {
                calendario.set(year, month, day);
                SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                edt_fecha.setText(formato.format(calendario.getTime()));
                edt_fecha.setError(null);
            }
        }, calendario.get(Calendar.YEAR) - 18, calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));
        dialogo.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialogo.show();
    }

    private void registrar() {
        String nombre = edt_nombre.getText().toString().trim();
        String correo = edt_correo.getText().toString().trim();
        String password = edt_password.getText().toString();
        String fecha = edt_fecha.getText().toString().trim();

        if (nombre.isEmpty()) {
            edt_nombre.setError("Escribe tu nombre");
            edt_nombre.requestFocus();
            return;
        }
        if (!nombre.matches("^\\p{L}[\\p{L} .'-]*$")) {
            edt_nombre.setError("El nombre solo puede contener letras");
            edt_nombre.requestFocus();
            return;
        }
        if (correo.isEmpty()) {
            edt_correo.setError("Escribe tu correo");
            edt_correo.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edt_correo.setError("El correo no es válido");
            edt_correo.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            edt_password.setError("Escribe una contraseña");
            edt_password.requestFocus();
            return;
        }
        if (password.length() < 6) {
            edt_password.setError("Mínimo 6 caracteres");
            edt_password.requestFocus();
            return;
        }
        if (fecha.isEmpty()) {
            edt_fecha.setError("Selecciona tu fecha de nacimiento");
            Toast.makeText(this, "Selecciona tu fecha de nacimiento", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("nombre", nombre);
            body.put("correo", correo);
            body.put("password", password);
            body.put("fecha_nacimiento", fecha);
        } catch (JSONException e) {
            return;
        }

        btn_registrar.setEnabled(false);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, Api.URL_REGISTRO, body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(RegistroActivity.this, "Registro exitoso. Inicia sesión", Toast.LENGTH_LONG).show();
                        finish();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                btn_registrar.setEnabled(true);
                Toast.makeText(RegistroActivity.this, Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }
}
