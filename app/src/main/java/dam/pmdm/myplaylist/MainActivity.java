package dam.pmdm.myplaylist;

import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements PlayListAdapter.OnMusicaClickListener {

    private RecyclerView recyclerView;
    private MediaPlayer mediaPlayer;
    private SeekBar mainSeekBar;
    private TextView txtCancionActual;
    private ImageButton btnPlay, btnPause, btnStop;

    private List<Musica> myPlayList;
    private int currentPlayingIndex = -1;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Configuración de padding para EdgeToEdge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar vistas del panel de control
        mainSeekBar = findViewById(R.id.mainSeekBar);
        txtCancionActual = findViewById(R.id.txtCancionActual);
        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);

        // Inicializar lista y RecyclerView
        myPlayList = new ArrayList<>();
        createPlayList(myPlayList);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Pasamos 'this' como listener porque MainActivity implementa OnMusicaClickListener
        recyclerView.setAdapter(new PlayListAdapter(myPlayList, this));

        setupControles();
    }

    // Método que se ejecuta cuando el usuario toca una canción en la lista
    @Override
    public void onMusicaClick(Musica musica, int posicion) {
        if (currentPlayingIndex != posicion) {
            prepararYReproducir(musica, posicion);
        }
    }

    private void prepararYReproducir(Musica musica, int posicion) {
        detenerReproduccion(); // Limpiar lo anterior si existe

        currentPlayingIndex = posicion;
        txtCancionActual.setText(musica.getTitulo() + " - " + musica.getAutor());

        mediaPlayer = MediaPlayer.create(this, musica.getAudio());
        mainSeekBar.setMax(mediaPlayer.getDuration());

        // Recuperamos el último progreso si lo tuviera
        mediaPlayer.seekTo(musica.getUltimoProgreso());
        mediaPlayer.start();

        iniciarHiloProgreso();
    }

    private void setupControles() {
        btnPlay.setOnClickListener(v -> {
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                iniciarHiloProgreso();
            }
        });

        btnPause.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                handler.removeCallbacks(updateTask);
                // Guardamos el progreso en el modelo
                myPlayList.get(currentPlayingIndex).setUltimoProgreso(mediaPlayer.getCurrentPosition());
            }
        });

        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                detenerReproduccion();
                mainSeekBar.setProgress(0);
                txtCancionActual.setText("Selecciona una canción");
                // Al hacer stop, reseteamos el progreso del modelo a 0
                if (currentPlayingIndex != -1) {
                    myPlayList.get(currentPlayingIndex).setUltimoProgreso(0);
                    currentPlayingIndex = -1;
                }
            }
        });

        mainSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void iniciarHiloProgreso() {
        handler.removeCallbacks(updateTask);
        updateTask = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    int pos = mediaPlayer.getCurrentPosition();
                    mainSeekBar.setProgress(pos);
                    myPlayList.get(currentPlayingIndex).setUltimoProgreso(pos);
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(updateTask);
    }

    private void detenerReproduccion() {
        handler.removeCallbacks(updateTask);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerReproduccion();
    }

    @Override
    public void onConfigurationChanged(@NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }
    }

    private void createPlayList(List<Musica> myPlayList) {
        myPlayList.add(new Musica("Tocata y fuga en Re menor", "Johann Sebastian Bach", R.drawable.bach, R.raw.tocata));
        myPlayList.add(new Musica("Marcha Turca", "Wolfgang Amadeus Mozart", R.drawable.mozart, R.raw.marcha_turca));
        myPlayList.add(new Musica("Novena sinfonía Mov.1", "Ludwig van Beethoven", R.drawable.beethoven, R.raw.sinfonia_9_1er_mov));
        myPlayList.add(new Musica("Tocata y fuga en Re menor", "Johann Sebastian Bach", R.drawable.bach, R.raw.tocata));
        myPlayList.add(new Musica("Marcha Turca", "Wolfgang Amadeus Mozart", R.drawable.mozart, R.raw.marcha_turca));
        myPlayList.add(new Musica("Tocata y fuga en Re menor", "Johann Sebastian Bach", R.drawable.bach, R.raw.tocata));
        myPlayList.add(new Musica("Tocata y fuga en Re menor", "Johann Sebastian Bach", R.drawable.bach, R.raw.tocata));
        myPlayList.add(new Musica("Marcha Turca", "Wolfgang Amadeus Mozart", R.drawable.mozart, R.raw.marcha_turca));
        myPlayList.add(new Musica("Marcha Turca", "Wolfgang Amadeus Mozart", R.drawable.mozart, R.raw.marcha_turca));
        myPlayList.add(new Musica("Marcha Turca", "Wolfgang Amadeus Mozart", R.drawable.mozart, R.raw.marcha_turca));
        myPlayList.add(new Musica("Novena sinfonía Mov.1", "Ludwig van Beethoven", R.drawable.beethoven, R.raw.sinfonia_9_1er_mov));
        myPlayList.add(new Musica("Tocata y fuga en Re menor", "Johann Sebastian Bach", R.drawable.bach, R.raw.tocata));
    }
}