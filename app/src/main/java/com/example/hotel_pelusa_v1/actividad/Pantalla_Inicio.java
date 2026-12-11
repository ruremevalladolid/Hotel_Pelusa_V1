package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.modelo.Validacion;
import com.example.hotel_pelusa_v1.repositorio.UsuarioRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public class Pantalla_Inicio extends AppCompatActivity {
    private MaterialButton btn_iniciar_sesion,btn_registrarse, btnCambiarIdioma;
    private TextInputEditText et_campo_user, et_campo_password;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_inicio);

         btn_iniciar_sesion= findViewById(R.id.boton_inicio_sesion);
         btn_registrarse= findViewById(R.id.boton_inicio_registrase);
         et_campo_user= findViewById(R.id.campo_user_name);
         et_campo_password= findViewById(R.id.campo_pasword);
        btnCambiarIdioma = findViewById(R.id.btn_cambiar_idioma);

        Usuario usuario = Usuario.getInstance();

        btn_iniciar_sesion.setOnClickListener(v -> {
            validar_login(v);
        });

        btn_registrarse.setOnClickListener(v->{
            Intent intent = new Intent(Pantalla_Inicio.this, Pantalla_Registro.class);
            startActivity(intent);

        });

        btnCambiarIdioma.setOnClickListener(v -> {
            LocaleListCompat localesActuales = AppCompatDelegate.getApplicationLocales();

            String idiomaActual = localesActuales.isEmpty() ?
                    Locale.getDefault().getLanguage() : localesActuales.get(0).getLanguage();

            if (idiomaActual.equals("en")) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es"));
            } else {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"));
            }
        });
    }

    private void validar_login(View v) {
        int errores = 0;
        StringBuilder msg = new StringBuilder();

        if (!Validacion.validarEmail(v, et_campo_user)) {
            errores++;
            msg.append("• Email inválido o vacío.\n");
        }

        if (!Validacion.validarPassword(v, et_campo_password)) {
            errores++;
            msg.append("• La contraseña debe tener al menos 4 caracteres.\n");
        }
        if (errores > 0 && !isFinishing()) {
            Validacion.mostrarErrores(this, msg);
            return;
        }

        String campo_user = et_campo_user.getText().toString().trim();
        String campo_pass = et_campo_password.getText().toString().trim();


        UsuarioRepository.login(this, campo_user, campo_pass, new UsuarioRepository.LoginCallback() {
            @Override
            public void onSuccess(Usuario usuario) {
                Usuario.setInstance(usuario);

                Log.d("LOGIN", "Entrando como: " + usuario.getTipo_usuario());

                Intent intent = usuario.obtenerPantalla(Pantalla_Inicio.this);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String mensaje) {
                Snackbar.make(v, mensaje, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}