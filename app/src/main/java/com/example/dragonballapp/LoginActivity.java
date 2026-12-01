package com.example.dragonballapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

public class LoginActivity extends AppCompatActivity {

    EditText edt_correo, edt_password;
    Button btn_login;
    TextView txt_ir_registro;
    RequestQueue queue;
    SessionManager sesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sesion = new SessionManager(this);
        if (sesion.estaLogueado()) {
            irAMain();
            return;
        }

        setContentView(R.layout.activity_login);

        edt_correo = findViewById(R.id.edt_correo);
        edt_password = findViewById(R.id.edt_password);
        btn_login = findViewById(R.id.btn_login);
        txt_ir_registro = findViewById(R.id.txt_ir_registro);
        queue = Volley.newRequestQueue(this);

        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                iniciarSesion();
            }
        });

        txt_ir_registro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, RegistroActivity.class));
            }
        });
    }

    private void iniciarSesion() {
        String correo = edt_correo.getText().toString().trim();
        String password = edt_password.getText().toString();

        if (correo.isEmpty()) {
            edt_correo.setError("Escribe tu correo");
            edt_correo.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            edt_password.setError("Escribe tu contraseña");
            edt_password.requestFocus();
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("correo", correo);
            body.put("password", password);
        } catch (JSONException e) {
            return;
        }

        btn_login.setEnabled(false);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, Api.URL_LOGIN, body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        btn_login.setEnabled(true);
                        JSONObject u = response.optJSONObject("usuario");
                        if (u == null) {
                            Toast.makeText(LoginActivity.this, "Respuesta inválida del servidor", Toast.LENGTH_LONG).show();
                            return;
                        }
                        sesion.guardar(u.optInt("id"), u.optString("nombre"),
                                u.optString("correo"), u.optString("fecha_nacimiento"));
                        irAMain();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                btn_login.setEnabled(true);
                Toast.makeText(LoginActivity.this, Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }

    private void irAMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
