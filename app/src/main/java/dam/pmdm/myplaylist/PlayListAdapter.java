package dam.pmdm.myplaylist;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlayListAdapter extends RecyclerView.Adapter<PlayListAdapter.ViewHolder> {

    private MediaPlayer reproductor;
    private Context context;
    private final List<Musica> dataSet;

    private int playingPosition = -1;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable updateTask;

    public PlayListAdapter(@NonNull List<Musica> dataSet) {
        this.dataSet = dataSet;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_musica, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Musica musica = dataSet.get(position);

        holder.txtTitulo.setText(musica.getTitulo());
        holder.txtAutor.setText(musica.getAutor());
        holder.imgMusica.setImageResource(musica.getImage());
        holder.seekBar.setOnSeekBarChangeListener(null);

        // Restaurar progreso y máximo
        if (playingPosition == position && reproductor != null) {
            holder.seekBar.setMax(reproductor.getDuration());
        } else {
            holder.seekBar.setMax(1000000); // Valor genérico alto si no hay duración cargada
        }
        holder.seekBar.setProgress(musica.getUltimoProgreso());

        holder.btnPlay.setOnClickListener(v -> {
            if (playingPosition != position) {
                detenerYCancionAnterior();
                iniciarNuevaCancion(holder, position);
            } else if (reproductor != null && !reproductor.isPlaying()) {
                reproductor.start();
                iniciarHiloProgreso(holder.seekBar, position);
            }
        });

        holder.btnPause.setOnClickListener(v -> {
            if (reproductor != null && playingPosition == position) {
                reproductor.pause();
                musica.setUltimoProgreso(reproductor.getCurrentPosition());
                mHandler.removeCallbacks(updateTask);
            }
        });

        holder.btnStop.setOnClickListener(v -> {
            if (playingPosition == position) {
                pararReproduccionActual();
                musica.setUltimoProgreso(0);
                holder.seekBar.setProgress(0);
            }
        });

        holder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    musica.setUltimoProgreso(progress);
                    if (reproductor != null && playingPosition == holder.getBindingAdapterPosition()) {
                        reproductor.seekTo(progress);
                    }
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Reanudar hilo si el ítem que se visualiza es el que suena
        if (playingPosition == position && reproductor != null && reproductor.isPlaying()) {
            iniciarHiloProgreso(holder.seekBar, position);
        }
    }

    private void detenerYCancionAnterior() {
        if (reproductor != null) {
            if (playingPosition != -1) {
                // Detenemos inmediatamente cualquier actualización del hilo
                mHandler.removeCallbacks(updateTask);

                // Guardamos la posición exacta actual
                int posicionFinal = reproductor.getCurrentPosition();
                dataSet.get(playingPosition).setUltimoProgreso(posicionFinal);

                // Notificamos el cambio para que la celda se redibuje y quede estática
                int anterior = playingPosition;
                playingPosition = -1; // Marcamos que ya no hay nada sonando
                notifyItemChanged(anterior);
            }

            reproductor.stop();
            reproductor.release();
            reproductor = null;
        }
    }

    private void iniciarNuevaCancion(ViewHolder holder, int position) {
        playingPosition = position;
        Musica m = dataSet.get(position);
        reproductor = MediaPlayer.create(context, m.getAudio());
        reproductor.seekTo(m.getUltimoProgreso());
        reproductor.start();
        holder.seekBar.setMax(reproductor.getDuration());
        iniciarHiloProgreso(holder.seekBar, position);
    }

    private void pararReproduccionActual() {
        if (reproductor != null) {
            reproductor.stop();
            reproductor.release();
            reproductor = null;
            playingPosition = -1;
        }
    }

    private void iniciarHiloProgreso(SeekBar seekBar, int position) {
        mHandler.removeCallbacks(updateTask);
        updateTask = new Runnable() {
            @Override
            public void run() {
                if (reproductor != null && playingPosition == position && reproductor.isPlaying()) {
                    int currentPos = reproductor.getCurrentPosition();
                    seekBar.setProgress(currentPos);
                    dataSet.get(position).setUltimoProgreso(currentPos);
                    mHandler.postDelayed(this, 1000);
                }
            }
        };
        mHandler.post(updateTask);
    }

    public void release() {
        if (updateTask != null) {
            mHandler.removeCallbacks(updateTask);
        }
        if (reproductor != null) {
            if (reproductor.isPlaying()) reproductor.stop();
            reproductor.release();
            reproductor = null;
        }
        playingPosition = -1;
    }

    @Override
    public int getItemCount() { return dataSet.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMusica, btnPlay, btnPause, btnStop;
        TextView txtTitulo, txtAutor;
        SeekBar seekBar;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMusica = itemView.findViewById(R.id.imgMusica);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtAutor = itemView.findViewById(R.id.txtAutor);
            btnPlay = itemView.findViewById(R.id.btnPlay);
            btnPause = itemView.findViewById(R.id.btnPause);
            btnStop = itemView.findViewById(R.id.btnStop);
            seekBar = itemView.findViewById(R.id.seekBar);
        }
    }
}