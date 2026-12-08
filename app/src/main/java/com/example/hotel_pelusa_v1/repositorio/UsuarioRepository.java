package com.example.hotel_pelusa_v1.repositorio;

import android.content.Context;
import android.util.Log;


import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
public class UsuarioRepository {
    private static final List<Usuario> listaUsuariosCache = new ArrayList<>();

    private static final DatabaseReference dbUsuarios =
            FirebaseDatabase.getInstance().getReference("usuarios");
/*Inteerfaz interna para el manejo de los datos con
* Firebase que es asincrono Defino 2 metodos
* exito y error!*/
        public interface LoginCallback {
        void onSuccess(Usuario usuario);
        void onError(String mensaje);
    }


    public static void inicializarListener() {
        dbUsuarios.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaUsuariosCache.clear();
                for (DataSnapshot userSnap : snapshot.getChildren()) {

                    String email     = userSnap.child("email").getValue(String.class);
                    String pass      = userSnap.child("pass").getValue(String.class);
                    String nombre    = userSnap.child("nombre").getValue(String.class);
                    String apellidos = userSnap.child("apellidos").getValue(String.class);
                    String tipo      = userSnap.child("tipo_usuario").getValue(String.class);
                    String tlf       = userSnap.child("telefono").getValue(String.class);


                    Usuario u = new Usuario(email, pass, tipo, nombre, apellidos, tlf);
                    listaUsuariosCache.add(u);
                }
                Log.d("REPO_USER", "Usuarios cacheados: " + listaUsuariosCache.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("REPO_USER", "Error firebase: " + error.getMessage());
            }
        });
    }

  /*
  * login contra la cache de Firebase (ya cargada desde Presentacion)
  * */
    public static void login(Context ctx, String email, String pass, LoginCallback callback) {

        Usuario usuarioFirebase = null;

        for (Usuario u : listaUsuariosCache) {
            if (u.getEmail().equals(email) && u.getPass().equals(pass)) {
                usuarioFirebase = u;
                break;
            }
        }

        if (usuarioFirebase == null) {
            callback.onError("Usuario o contraseña incorrectos");
            return;
        }

        callback.onSuccess(usuarioFirebase);
    }

    /*
     * registro: Firebase es la unica fuente de datos, con push() para
     * generar un id unico valido.
     * */
    public static void registrarUsuario(Context ctx, Usuario usuario, LoginCallback callback) {

        // Validar duplicados en caché local (por email)
        for (Usuario u : listaUsuariosCache) {
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                callback.onError("El email ya está registrado");
                return;
            }
        }

        dbUsuarios.push().setValue(usuario)
                .addOnSuccessListener(unused -> callback.onSuccess(usuario))
                .addOnFailureListener(e ->
                        callback.onError("Error al conectar con la nube: " + e.getMessage())
                );
    }
}
