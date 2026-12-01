package com.example.dragonballapp;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "sesion_usuario";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void guardar(int id, String nombre, String correo, String fechaNacimiento) {
        prefs.edit()
                .putInt("id", id)
                .putString("nombre", nombre)
                .putString("correo", correo)
                .putString("fecha_nacimiento", fechaNacimiento)
                .putBoolean("logueado", true)
                .apply();
    }

    public boolean estaLogueado() { return prefs.getBoolean("logueado", false); }
    public int getId() { return prefs.getInt("id", 0); }
    public String getNombre() { return prefs.getString("nombre", ""); }
    public String getCorreo() { return prefs.getString("correo", ""); }
    public String getFechaNacimiento() { return prefs.getString("fecha_nacimiento", ""); }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}
