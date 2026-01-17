package com.jeremiascortes.mybutton;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.jeremiascortes.jeremiasbutton.JeremiasButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Encontrar el botón por su ID
        JeremiasButton miBoton = findViewById(R.id.jeremiasBtn);

        // 2. Asignar el Listener (lo que pasa al hacer click)
        miBoton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Aquí pones tu lógica
                Toast.makeText(MainActivity.this, "¡Has pulsado el botón de Jeremias!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}