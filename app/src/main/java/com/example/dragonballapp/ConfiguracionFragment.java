package com.example.dragonballapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class ConfiguracionFragment extends Fragment {

    TextView txt_avatar, txt_cfg_nombre, txt_cfg_correo, txt_cfg_fecha;
    Button btn_cerrar_sesion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_configuracion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        txt_avatar = view.findViewById(R.id.txt_avatar);
        txt_cfg_nombre = view.findViewById(R.id.txt_cfg_nombre);
        txt_cfg_correo = view.findViewById(R.id.txt_cfg_correo);
        txt_cfg_fecha = view.findViewById(R.id.txt_cfg_fecha);
        btn_cerrar_sesion = view.findViewById(R.id.btn_cerrar_sesion);

        final SessionManager sesion = new SessionManager(requireContext());
        String nombre = sesion.getNombre();

        txt_avatar.setText(nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase());
        txt_cfg_nombre.setText(nombre);
        txt_cfg_correo.setText(sesion.getCorreo());
        txt_cfg_fecha.setText(sesion.getFechaNacimiento());

        btn_cerrar_sesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Seguro que quieres salir?")
                        .setPositiveButton("Sí, salir", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                sesion.cerrarSesion();
                                Intent i = new Intent(requireContext(), LoginActivity.class);
                                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(i);
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
    }
}
