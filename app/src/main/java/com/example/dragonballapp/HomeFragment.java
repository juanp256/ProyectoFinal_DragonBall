package com.example.dragonballapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    public static final String url_api = "https://dragonball-api.com/api/characters?limit=50";

    RecyclerView recycler_personajes;
    EditText edt_buscar;
    ProgressBar progress_carga;
    TextView txt_vacio;
    PersonajeAdapter adapter;
    ArrayList<Personaje> lista = new ArrayList<>();
    RequestQueue queue;
    boolean cargado = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recycler_personajes = view.findViewById(R.id.recycler_personajes);
        edt_buscar = view.findViewById(R.id.edt_buscar);
        progress_carga = view.findViewById(R.id.progress_carga);
        txt_vacio = view.findViewById(R.id.txt_vacio);

        recycler_personajes.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new PersonajeAdapter(requireContext(), lista);
        recycler_personajes.setAdapter(adapter);

        queue = Volley.newRequestQueue(requireContext());

        edt_buscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
                actualizarVacio();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        txt_vacio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!cargado) {
                    cargarPersonajes();
                }
            }
        });

        cargarPersonajes();
    }

    private void actualizarVacio() {
        if (!cargado) return;
        if (adapter.getItemCount() == 0) {
            txt_vacio.setText("No se encontraron personajes");
            txt_vacio.setVisibility(View.VISIBLE);
        } else {
            txt_vacio.setVisibility(View.GONE);
        }
    }

    private void cargarPersonajes() {
        progress_carga.setVisibility(View.VISIBLE);
        txt_vacio.setVisibility(View.GONE);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url_api, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (!isAdded()) return;
                        progress_carga.setVisibility(View.GONE);
                        try {
                            JSONArray items = response.getJSONArray("items");
                            ArrayList<Personaje> nuevos = new ArrayList<>();
                            for (int i = 0; i < items.length(); i++) {
                                JSONObject objeto = items.getJSONObject(i);

                                String nombre = objeto.optString("name");
                                String imagen = objeto.optString("image");
                                String raza = objeto.optString("race", "Desconocida");
                                String ki = objeto.optString("ki", "Desconocido");
                                String descripcion = objeto.optString("description", "Sin descripción");
                                String maxKi = objeto.optString("maxKi", "Desconocido");
                                String afiliacion = objeto.optString("affiliation", "Desconocida");

                                nuevos.add(new Personaje(nombre, imagen, raza, ki, descripcion, maxKi, afiliacion));
                            }
                            cargado = true;
                            adapter.setDatos(nuevos);
                            adapter.filtrar(edt_buscar.getText().toString());
                            actualizarVacio();
                        } catch (JSONException e) {
                            Toast.makeText(requireContext(), "Error al leer los datos", Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (!isAdded()) return;
                progress_carga.setVisibility(View.GONE);
                cargado = false;
                txt_vacio.setText("No se pudo cargar los personajes.\nToca aquí para reintentar");
                txt_vacio.setVisibility(View.VISIBLE);
            }
        });

        Api.configurar(request);
        queue.add(request);
    }
}
