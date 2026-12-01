package com.example.dragonballapp;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;

import org.json.JSONObject;

public class Api {

    public static final String BASE_URL = "http://10.0.2.2:3000";

    public static final String URL_LOGIN = BASE_URL + "/login";
    public static final String URL_REGISTRO = BASE_URL + "/registro";
    public static final String URL_OPCIONES = BASE_URL + "/opciones";
    public static final String URL_SOLICITUDES = BASE_URL + "/solicitudes";
    public static final String URL_FIGURAS = BASE_URL + "/figuras";
    public static final String URL_COMPRAS = BASE_URL + "/compras";

    public static void configurar(Request<?> request) {
        boolean internet = BASE_URL.startsWith("https");
        int espera = internet ? 30000 : 8000;
        int reintentos = internet ? 1 : 0;
        request.setRetryPolicy(new DefaultRetryPolicy(espera, reintentos, 1.0f));
    }
    public static String mensajeError(VolleyError error) {
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                String cuerpo = new String(error.networkResponse.data, "UTF-8");
                JSONObject json = new JSONObject(cuerpo);
                String msg = json.optString("error", "");
                if (!msg.isEmpty()) {
                    return msg;
                }
            } catch (Exception ignorada) {

            }
        }
        return "No se pudo conectar con el servidor";
    }
}