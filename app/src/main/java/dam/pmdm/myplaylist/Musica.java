package dam.pmdm.myplaylist;

/**
 * Clase que representa una pista de audio en la aplicación.
 * Almacena información sobre el contenido multimedia y su estado de reproducción.
 */
public class Musica {

    // Atributos privados para seguir el principio de encapsulamiento
    private String titulo;
    private String autor;
    private int image; // Referencia al recurso drawable (R.drawable.nombre)
    private int audio; // Referencia al recurso raw (R.raw.nombre)
    private int ultimoProgreso; // Almacena el milisegundo exacto donde se detuvo

    // Constructor principal
    public Musica(String titulo, String autor, int image, int audio) {
        this.titulo = titulo;
        this.autor = autor;
        this.image = image;
        this.audio = audio;
        this.ultimoProgreso = 0; // Inicializamos a cero por defecto
    }

    // Métodos Getter y Setter
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getImage() { return image; }
    public void setImage(int image) { this.image = image; }

    public int getAudio() { return audio; }
    public void setAudio(int audio) { this.audio = audio; }

    public int getUltimoProgreso() { return ultimoProgreso; }
    public void setUltimoProgreso(int ultimoProgreso) { this.ultimoProgreso = ultimoProgreso; }
}