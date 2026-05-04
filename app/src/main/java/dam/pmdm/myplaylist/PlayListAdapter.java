package dam.pmdm.myplaylist;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PlayListAdapter extends RecyclerView.Adapter<PlayListAdapter.ViewHolder> {

    public interface OnMusicaClickListener {
        void onMusicaClick(Musica musica, int posicion);
    }

    private final List<Musica> dataSet;
    private final OnMusicaClickListener listener;

    // Almacena la posición de la canción que está sonando
    private int selectedPosition = RecyclerView.NO_POSITION;

    public PlayListAdapter(@NonNull List<Musica> dataSet, OnMusicaClickListener listener) {
        this.dataSet = dataSet;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_musica, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Musica musica = dataSet.get(position);

        holder.txtTitulo.setText(musica.getTitulo());
        holder.txtAutor.setText(musica.getAutor());
        holder.imgMusica.setImageResource(musica.getImage());

        // Lógica de resaltado visual
        if (selectedPosition == position) {
            holder.itemView.setBackgroundColor(Color.parseColor("#D1D1D1")); // Color resaltado
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT); // Sin resaltar
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                // Actualizamos la posición localmente antes de avisar a la Activity
                setSelectedPosition(position);
                listener.onMusicaClick(musica, position);
            }
        });
    }

    /**
     * Actualiza la posición seleccionada y refresca la lista.
     */
    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;

        // Notificamos cambios solo en las filas afectadas para optimizar rendimiento
        notifyItemChanged(previousPosition);
        notifyItemChanged(selectedPosition);
    }

    @Override
    public int getItemCount() {
        return dataSet.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMusica;
        TextView txtTitulo, txtAutor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMusica = itemView.findViewById(R.id.imgMusica);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
        }
    }
}