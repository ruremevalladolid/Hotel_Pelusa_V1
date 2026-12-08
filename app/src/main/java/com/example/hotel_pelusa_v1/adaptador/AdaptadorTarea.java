package com.example.hotel_pelusa_v1.adaptador;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Tarea;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.EmpleadoRepository;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textview.MaterialTextView;

import java.util.List;

public class AdaptadorTarea extends RecyclerView.Adapter<AdaptadorTarea.TareaViewHolder> {

    private Context context;
    private List<Tarea> listaTareas;
    private String rolUsuario;

    public AdaptadorTarea(Context context, List<Tarea> listaTareas, String rolUsuario) {
        this.context = context;
        this.listaTareas = listaTareas;
        this.rolUsuario = rolUsuario;
    }

    // Infla el diseño
    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    // Vincula los datos a la vista
    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = listaTareas.get(position);

        holder.txtTipo.setText("Tipo: " + tarea.getTipoServicio());
        holder.txtEstado.setText(tarea.getEstado());

        String habitacion = (tarea.getNumeroHabitacion() == null) ? "" : tarea.getNumeroHabitacion();
        holder.txtUbicacion.setText(tarea.getPlanta() + " - Habitación " + habitacion);

        holder.txtDetalle.setText("Zona: " + tarea.getZona());
        holder.txtAsignada.setText("Asignada a: " + tarea.getAsignadaA());

        if (tarea.getTipoServicio().equalsIgnoreCase("Limpieza")) {
            holder.imgIcono.setImageResource(R.drawable.ic_limpieza);
        } else {
            holder.imgIcono.setImageResource(R.drawable.ic_mantenimiento);
        }

        if (tarea.getEstado().equalsIgnoreCase("Pendiente")) {
            holder.txtEstado.setTextColor(context.getColor(android.R.color.holo_red_dark));
            holder.txtEstado.setBackgroundColor(context.getColor(android.R.color.transparent)); // O un color suave si quieres
        } else {
            holder.txtEstado.setTextColor(context.getColor(android.R.color.holo_green_dark));
        }

        // logica del botón
        if (tarea.getEstado().equalsIgnoreCase("Asignada")) {
            holder.btnAccion.setVisibility(View.GONE);
        } else {
            holder.btnAccion.setVisibility(View.VISIBLE);

            if (rolUsuario.equalsIgnoreCase("Gerente")) {
                holder.btnAccion.setText("ASIGNAR");
                holder.btnAccion.setOnClickListener(v -> asignarTarea(tarea));
            } else {
                holder.btnAccion.setText("AUTO_ASIGNAR");
                holder.btnAccion.setOnClickListener(v -> autoasignarTarea(tarea));
            }
        }
    }

    @Override
    public int getItemCount() {
        return listaTareas.size();
    }


    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        MaterialTextView txtTipo, txtEstado, txtUbicacion, txtDetalle, txtAsignada;
        MaterialButton btnAccion;
        ShapeableImageView imgIcono;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTipo = itemView.findViewById(R.id.txt_tipo_tarea);
            txtEstado = itemView.findViewById(R.id.txt_estado_tarea);
            txtUbicacion = itemView.findViewById(R.id.txt_ubicacion_tarea);
            txtDetalle = itemView.findViewById(R.id.txt_detalle_tarea);
            txtAsignada = itemView.findViewById(R.id.txt_asignada_a);
            btnAccion = itemView.findViewById(R.id.btn_accion_tarea);
            imgIcono = itemView.findViewById(R.id.img_icono_tarea);
        }
    }

    private void asignarTarea(Tarea tarea) {
        if (!tarea.getAsignadaA().equalsIgnoreCase("Sin asignar")) {
            mostrarDialogo(context.getString(R.string.aviso), context.getString(R.string.tarea_ya_asignada));
            return;
        }

        String tipo = tarea.getTipoServicio();
        String[] empleadosPorRol = EmpleadoRepository.getNombresPorRol(tipo);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getString(R.string.asignar_tarea_a));
        builder.setItems(empleadosPorRol, (dialog, which) -> {
            String empleadoSeleccionado = empleadosPorRol[which];

            if (!TareaRepository.puedeAutoAsignarse(empleadoSeleccionado, tipo)) {
                mostrarDialogo(context.getString(R.string.limite_alcanzado), context.getString(R.string.empleado_max_tareas));
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle(context.getString(R.string.confirmar_asignacion))
                    .setMessage(context.getString(R.string.pregunta_asignar_tarea_a) + empleadoSeleccionado + "?")
                    .setPositiveButton(context.getString(R.string.si), (d, w) -> {
                        TareaRepository.asignarTarea(tarea.getId(), empleadoSeleccionado, new TareaRepository.TareaCallback() {
                            @Override
                            public void onSuccess(String mensaje) {
                                tarea.setAsignadaA(empleadoSeleccionado);
                                tarea.setEstado("Asignada");
                                notifyDataSetChanged(); // Refresca la lista
                                mostrarDialogo(context.getString(R.string.exito), context.getString(R.string.tarea_asignada_a) + empleadoSeleccionado);
                            }
                            @Override
                            public void onError(String error) {
                                mostrarDialogo(context.getString(R.string.error_titulo), error);
                            }
                        });
                    })
                    .setNegativeButton(context.getString(R.string.no), null)
                    .show();
        });
        builder.show();
    }

    private void autoasignarTarea(Tarea tarea) {
        String empleado = Usuario.getInstance().getNombre() + " " + Usuario.getInstance().getApellidos();
        String tipo = rolUsuario;

        if (!TareaRepository.puedeAutoAsignarse(empleado, tipo)) {
            mostrarDialogo(context.getString(R.string.limite_alcanzado), context.getString(R.string.max_tareas_auto));
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.confirmar))
                .setMessage(context.getString(R.string.deseas_autoasignarte_tarea))
                .setPositiveButton(context.getString(R.string.si), (d, w) -> {
                    TareaRepository.asignarTarea(tarea.getId(), empleado, new TareaRepository.TareaCallback() {
                        @Override
                        public void onSuccess(String mensaje) {
                            tarea.setAsignadaA(empleado);
                            tarea.setEstado("Asignada");
                            notifyDataSetChanged();
                            mostrarDialogo(context.getString(R.string.exito), context.getString(R.string.tarea_autoasignada));
                        }
                        @Override
                        public void onError(String error) {
                            mostrarDialogo(context.getString(R.string.error_titulo), error);
                        }
                    });
                })
                .setNegativeButton(context.getString(R.string.no), null)
                .show();
    }

    private void mostrarDialogo(String titulo, String mensaje) {
        new AlertDialog.Builder(context)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton(context.getString(R.string.ok), null)
                .show();
    }
}