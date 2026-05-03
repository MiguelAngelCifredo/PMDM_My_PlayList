package dam.pmdm.myplaylist;

public class Musica {
    String titulo;
    String autor;
    int image;
    int audio;
    int ultimoProgreso;

    public Musica(String titulo, String autor, int image, int audio) {
        this.titulo = titulo;
        this.autor = autor;
        this.image = image;
        this.audio = audio;
    }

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
