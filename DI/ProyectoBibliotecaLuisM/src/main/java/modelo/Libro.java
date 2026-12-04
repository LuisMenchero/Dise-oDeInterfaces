/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.Year;

/**
 *
 * @author luism
 */
/**
 * Un libro del catálogo.
 */
public class Libro {

    private final String titulo;
    private final String autor;
    private final int anio;
    private final int paginas;
    private final String genero;
    private boolean disponible;

    /**
     * Constructor de la clase Libro
     *
     * @param titulo representa el titulo del libro
     * @param autor representa al nombre del escritor del libro
     * @param anio representa el año de publicación del libro
     * @param paginas representa el número de páginas del libro
     * @param genero representa el género literario al que pertenece el libro
     * @param disponible representa si esta disponible o prestado el libro
     */
    public Libro(String titulo, String autor, int anio, int paginas,
            String genero, boolean disponible) {
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.paginas = paginas;
        this.genero = genero;
        this.disponible = disponible;
    }

    // GETTERS Y SETTERS
    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public int getAnio() {
        return anio;
    }

    public int getPaginas() {
        return paginas;
    }

    public String getGenero() {
        return genero;
    }

    public boolean isDisponible() {
        return disponible;
    }
            

    /**
     * @return false si el libro ya estaba prestado (no cambia nada)
     */
    public boolean prestar() {
        if (!disponible) {
            return false;
        }
        disponible = false;
        return true;
    }

    /**
     * @return false si el libro ya estaba disponible (no cambia nada)
     */
    public boolean devolver() {
        if (disponible) {
            return false;
        }
        disponible = true;
        return true;
    }

    /**
     * @return años desde su publicación
     */
    public int antiguedad() {
        return Year.now().getValue() - anio;
    }

    @Override
    public String toString() {          // es lo que muestra la ListView
        return titulo + " — " + autor + " (" + anio + ")";
    }
}
