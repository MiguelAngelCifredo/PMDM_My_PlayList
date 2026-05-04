package dam.pmdm.myplaylist;

import android.annotation.SuppressLint;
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

    private final List<Musica> dataSet;
    private Context context;
    private MediaPlayer mediaPlayer;
    private int playingPosition = -1;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;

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
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Musica musica = dataSet.get(position);

        holder.txtTitulo.setText(musica.getTitulo());
        holder.txtAutor.setText(musica.getAutor());
        holder.imgMusica.setImageResource(musica.getImage());

        holder.seekBar.setOnSeekBarChangeListener(null);

        // Al restaurar el progreso, es seguro usar 'position' porque ocurre al instante
        if (playingPosition == position && mediaPlayer != null) {
            holder.seekBar.setMax(mediaPlayer.getDuration());
        } else {
            holder.seekBar.setMax(1000000);
        }
        holder.seekBar.setProgress(musica.getUltimoProgreso());

        // --- CORRECCIÓN PARA LOS LISTENERS ---

        holder.btnPlay.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            if (currentPos != playingPosition) {
                stopCurrent();
                startNew(holder, currentPos);
            } else if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                startUpdater(holder.seekBar, currentPos);
            }
        });

        holder.btnPause.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            if (mediaPlayer != null && playingPosition == currentPos) {
                mediaPlayer.pause();
                stopUpdater();
                dataSet.get(currentPos).setUltimoProgreso(mediaPlayer.getCurrentPosition());
            }
        });

        holder.btnStop.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            if (playingPosition == currentPos) {
                stopCurrent(); // Detenemos la música y el hilo
                holder.seekBar.setProgress(0);
                dataSet.get(currentPos).setUltimoProgreso(0);
            }
        });

        holder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    int currentPos = holder.getBindingAdapterPosition();
                    if (currentPos == RecyclerView.NO_POSITION) return;

                    dataSet.get(currentPos).setUltimoProgreso(progress);
                    if (mediaPlayer != null && playingPosition == currentPos) {
                        mediaPlayer.seekTo(progress);
                    }
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        if (playingPosition == position && mediaPlayer != null && mediaPlayer.isPlaying()) {
            startUpdater(holder.seekBar, position);
        }
    }
    private void stopCurrent() {
        stopUpdater(); // Detenemos el hilo de inmediato
        if (mediaPlayer != null) {
            if (playingPosition != -1) {
                int lastPos = mediaPlayer.getCurrentPosition();
                dataSet.get(playingPosition).setUltimoProgreso(lastPos);

                int oldPos = playingPosition;
                playingPosition = -1;
                notifyItemChanged(oldPos);
            }
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void startNew(ViewHolder holder, int pos) {
        playingPosition = pos;
        Musica m = dataSet.get(pos);

        mediaPlayer = MediaPlayer.create(context, m.getAudio());
        mediaPlayer.seekTo(m.getUltimoProgreso());
        mediaPlayer.start();

        holder.seekBar.setMax(mediaPlayer.getDuration());
        startUpdater(holder.seekBar, pos);
    }

    private void startUpdater(SeekBar seekBar, int position) {
        stopUpdater();
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                // Verificamos que la posición no haya cambiado mientras el hilo esperaba
                if (mediaPlayer != null && mediaPlayer.isPlaying() && playingPosition == position) {
                    int current = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(current);
                    // Actualizamos el modelo de datos para que el giro de pantalla sea preciso
                    dataSet.get(position).setUltimoProgreso(current);
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(progressRunnable);
    }

    private void stopUpdater() {
        if (progressRunnable != null) {
            handler.removeCallbacks(progressRunnable);
        }
    }

    public void release() {
        stopCurrent();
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