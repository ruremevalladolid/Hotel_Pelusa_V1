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


        /*
        * defino los datos xml,
        * */
         btn_iniciar_sesion= findViewById(R.id.boton_inicio_sesion);
         btn_registrarse= findViewById(R.id.boton_inicio_registrase);
         et_campo_user= findViewById(R.id.campo_user_name);
         et_campo_password= findViewById(R.id.campo_pasword);
        btnCambiarIdioma = findViewById(R.id.btn_cambiar_idioma);

        // creo la instancia de el model usuario.
        Usuario usuario = Usuario.getInstance();


        /*
        * pongo a la escucha el boton iniciar- sesion */

        btn_iniciar_sesion.setOnClickListener(v -> {
            validar_login(v);
        });



        btn_registrarse.setOnClickListener(v->{
            Intent intent = new Intent(Pantalla_Inicio.this, Pantalla_Registro.class);
            startActivity(intent);

        });

        btnCambiarIdioma.setOnClickListener(v -> {
            // 1. Obtenemos el idioma actual de la app
            LocaleListCompat localesActuales = AppCompatDelegate.getApplicationLocales();

            // Si está vacío, cogemos el del sistema, si no, cogemos el que esté aplicado
            String idiomaActual = localesActuales.isEmpty() ?
                    Locale.getDefault().getLanguage() : localesActuales.get(0).getLanguage();

            // 2. Alternamos el idioma
            if (idiomaActual.equals("en")) {
                // Si estaba en inglés, lo pasamos a español
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es"));
            } else {
                // Si estaba en español , lo pasamos a inglés
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"));
            }
        });
    }
/* Método para validar campos user y pass, si están
*     bien, cumplen con los parámetros mínimos
* se comprueba si existe en UsuarioData.*/

    private void validar_login(View v) {
        int errores = 0;
        StringBuilder msg = new StringBuilder();

        // Paso 1-  Validar usuario/email
        if (!Validacion.validarEmail(v, et_campo_user)) {
            errores++;
            msg.append("• Email inválido o vacío.\n");
        }

        // Paso 2- Validar contraseña
        if (!Validacion.validarPassword(v, et_campo_password)) {
            errores++;
            msg.append("• La contraseña debe tener al menos 4 caracteres.\n");
        }

        // Paso 3-  Mostrar errores si los hay
        if (errores > 0 && !isFinishing()) {
            Validacion.mostrarErrores(this, msg);
            return;
        }

        // Paso 4- Intentar login solo si pasa las validaciones
        String campo_user = et_campo_user.getText().toString().trim();
        String campo_pass = et_campo_password.getText().toString().trim();


        UsuarioRepository.login(this, campo_user, campo_pass, new UsuarioRepository.LoginCallback() {
            @Override
            public void onSuccess(Usuario usuario) {
                Usuario.setInstance(usuario); // Guardamos sesión

                Log.d("LOGIN", "Entrando como: " + usuario.getTipo_usuario());

                // Redirigir según tipo
                Intent intent = usuario.obtenerPantalla(Pantalla_Inicio.this);
                startActivity(intent);
                finish(); // Cerramos login para que no vuelva atrás
            }

            @Override
            public void onError(String mensaje) {
                Snackbar.make(v, mensaje, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}