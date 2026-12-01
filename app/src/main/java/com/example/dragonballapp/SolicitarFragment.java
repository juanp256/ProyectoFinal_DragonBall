package com.example.dragonballapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class SolicitarFragment extends Fragment {

    static final String PLACEHOLDER = "Selecciona una opción";

    Spinner spinner_opciones;
    Button btn_solicitar;
    ArrayList<String> opciones = new ArrayList<>();
    ArrayAdapter<String> adaptador;
    RequestQueue queue;

    // ---- Comprar figuras ----
    static final String PLACEHOLDER_FIGURA = "Selecciona una figura";
    Spinner spinner_figuras;
    EditText edt_cantidad;
    TextView txt_total;
    Button btn_comprar;
    ArrayList<String> nombresFiguras = new ArrayList<>();
    ArrayList<Integer> idsFiguras = new ArrayList<>();
    ArrayList<Integer> preciosFiguras = new ArrayList<>();
    ArrayAdapter<String> adaptadorFiguras;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_solicitar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spinner_opciones = view.findViewById(R.id.spinner_opciones);
        btn_solicitar = view.findViewById(R.id.btn_solicitar);
        queue = Volley.newRequestQueue(requireContext());

        opciones.add(PLACEHOLDER);
        adaptador = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, opciones);
        adaptador.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner_opciones.setAdapter(adaptador);

        cargarOpciones();
        iniciarFiguras(view);

        btn_solicitar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                solicitar();
            }
        });
    }

    private void cargarOpciones() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, Api.URL_OPCIONES, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (!isAdded()) return;
                        JSONArray arr = response.optJSONArray("opciones");
                        if (arr == null) return;
                        for (int i = 0; i < arr.length(); i++) {
                            opciones.add(arr.optString(i));
                        }
                        adaptador.notifyDataSetChanged();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }

    private void solicitar() {
        if (spinner_opciones.getSelectedItemPosition() <= 0) {
            Toast.makeText(requireContext(), "Debes seleccionar una opción", Toast.LENGTH_SHORT).show();
            return;
        }
        String opcion = (String) spinner_opciones.getSelectedItem();
        SessionManager sesion = new SessionManager(requireContext());

        JSONObject body = new JSONObject();
        try {
            body.put("usuario_id", sesion.getId());
            body.put("opcion", opcion);
        } catch (JSONException e) {
            return;
        }

        btn_solicitar.setEnabled(false);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, Api.URL_SOLICITUDES, body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (!isAdded()) return;
                        btn_solicitar.setEnabled(true);
                        spinner_opciones.setSelection(0);
                        Toast.makeText(requireContext(), "Solicitud enviada con éxito", Toast.LENGTH_LONG).show();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (!isAdded()) return;
                btn_solicitar.setEnabled(true);
                Toast.makeText(requireContext(), Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }

    // =================== COMPRAR FIGURAS ===================

    private void iniciarFiguras(View view) {
        spinner_figuras = view.findViewById(R.id.spinner_figuras);
        edt_cantidad = view.findViewById(R.id.edt_cantidad);
        txt_total = view.findViewById(R.id.txt_total);
        btn_comprar = view.findViewById(R.id.btn_comprar);

        nombresFiguras.add(PLACEHOLDER_FIGURA);
        idsFiguras.add(0);
        preciosFiguras.add(0);
        adaptadorFiguras = new ArrayAdapter<>(requireContext(), R.layout.spinner_item, nombresFiguras);
        adaptadorFiguras.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner_figuras.setAdapter(adaptadorFiguras);

        spinner_figuras.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                actualizarTotal();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        edt_cantidad.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                actualizarTotal();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btn_comprar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                comprar();
            }
        });

        cargarFiguras();
    }

    private String dinero(int valor) {
        return "$" + NumberFormat.getIntegerInstance(new Locale("es", "CO")).format(valor);
    }

    private int leerCantidad() {
        try {
            return Integer.parseInt(edt_cantidad.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void actualizarTotal() {
        int pos = spinner_figuras.getSelectedItemPosition();
        int cantidad = leerCantidad();
        if (pos <= 0 || cantidad < 1) {
            txt_total.setText("Total: $0");
        } else {
            txt_total.setText("Total: " + dinero(preciosFiguras.get(pos) * cantidad));
        }
    }

    private void cargarFiguras() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, Api.URL_FIGURAS, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (!isAdded()) return;
                        JSONArray arr = response.optJSONArray("figuras");
                        if (arr == null) return;
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject f = arr.optJSONObject(i);
                            if (f == null) continue;
                            int precio = f.optInt("precio");
                            idsFiguras.add(f.optInt("id"));
                            preciosFiguras.add(precio);
                            nombresFiguras.add(f.optString("nombre") + " - " + dinero(precio));
                        }
                        adaptadorFiguras.notifyDataSetChanged();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }

    private void comprar() {
        int pos = spinner_figuras.getSelectedItemPosition();
        if (pos <= 0) {
            Toast.makeText(requireContext(), "Debes seleccionar una figura", Toast.LENGTH_SHORT).show();
            return;
        }
        int cantidad = leerCantidad();
        if (cantidad < 1 || cantidad > 10) {
            edt_cantidad.setError("Cantidad entre 1 y 10");
            edt_cantidad.requestFocus();
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("usuario_id", new SessionManager(requireContext()).getId());
            body.put("figura_id", idsFiguras.get(pos));
            body.put("cantidad", cantidad);
        } catch (JSONException e) {
            return;
        }

        btn_comprar.setEnabled(false);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, Api.URL_COMPRAS, body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if (!isAdded()) return;
                        btn_comprar.setEnabled(true);
                        spinner_figuras.setSelection(0);
                        edt_cantidad.setText("1");
                        Toast.makeText(requireContext(), "¡Compra realizada con éxito!", Toast.LENGTH_LONG).show();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (!isAdded()) return;
                btn_comprar.setEnabled(true);
                Toast.makeText(requireContext(), Api.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
        Api.configurar(request);
        queue.add(request);
    }
}