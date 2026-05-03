package dam.pmdm.myplaylist;

import android.content.res.Configuration;
import android.os.Bundle;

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

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        List<Musica> myPlayList = new ArrayList<>();
        createPlayList(myPlayList);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new PlayListAdapter(myPlayList));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recyclerView != null && recyclerView.getAdapter() != null) {
            ((PlayListAdapter) recyclerView.getAdapter()).release();
        }
    }

    @Override
    public void onConfigurationChanged(@NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Detectamos el giro de pantalla y así cambiar el tipo de Layout del RecyclerView
        // Se ha añadido para la activity en el Manifest:   android:configChanges="orientation|screenSize"
        // Esto le dice al sistema: "No cierres mi App cuando cambie la orientación o el tamaño de pantalla, yo me encargo".
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        }
        if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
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