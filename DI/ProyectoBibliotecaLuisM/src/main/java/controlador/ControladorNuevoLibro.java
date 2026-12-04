/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import com.luism.proyectobibliotecaluism.vista.VistaNuevoLibro;
import com.luism.proyectobibliotecaluism.vista.VistaPrincipal;
import javafx.scene.control.Alert;
import modelo.Biblioteca;
import modelo.Libro;

/**
 *
 * @author luism
 */
public class ControladorNuevoLibro {

    private VistaPrincipal vistaPrincipal;
    private VistaNuevoLibro vistaNuevoLibro;
    private ControladorPrincipal controladorPrincipal;
    private Biblioteca modelo;

    /**
     * Contructor de la clase ControladorNuevoLibro
     *
     * @param vistaPrincipal representa la vista principal que lo va a usar
     * @param vistaNuevoLibro representa la vista modular del nuevo libro
     * @param modelo representa toda la información sobre los libros existentes
     * en la biblioteca
     * @param controladorPrincipal representa el controlador principal que se
     * comunica con este
     */
    public ControladorNuevoLibro(VistaPrincipal vistaPrincipal, VistaNuevoLibro vistaNuevoLibro, Biblioteca modelo, ControladorPrincipal controladorPrincipal) {
        this.vistaPrincipal = vistaPrincipal;
        this.vistaNuevoLibro = vistaNuevoLibro;
        this.modelo = modelo;
        this.controladorPrincipal = controladorPrincipal;
        configurarListeners();
    }

    /**
     * Añade un nuevo libro libro a partir de los elementos de la vista
     */
    public void añadirNuevoLibro() {
        String titulo = vistaNuevoLibro.getTextFieldTitulo().getText();
        String autor = vistaNuevoLibro.getTextFieldAutor().getText();
        int año = vistaNuevoLibro.getSpinnerAño().getValue();
        int numPaginas = vistaNuevoLibro.getSpinnerNumPaginas().getValue();
        String generoLiterario = vistaNuevoLibro.getComboBoxGenero().getEditor().getText();

        Alert aviso = new Alert(Alert.AlertType.WARNING);
        aviso.setTitle("Aviso");
        aviso.setContentText("Rellena el campo para añadir el nuevo libro.");

        if (titulo.trim().isEmpty()) {
            aviso.setHeaderText("AVISO: El titulo del libro esta vacío");
            aviso.showAndWait();
        } else if (autor.trim().isEmpty()) {
            aviso.setHeaderText("AVISO: El autor del libro esta vacío");
            aviso.showAndWait();
        } else if (generoLiterario.trim().isEmpty()) {
            aviso.setHeaderText("AVISO: El genero del libro esta vacío");
            aviso.showAndWait();
        } else {
            for (Libro libroAct : modelo.getLibros()) {
                if (titulo.equalsIgnoreCase(libroAct.getTitulo())) {
                    modelo.getLibros().remove(libroAct);
                    break;
                }
            }
            modelo.agregar(new Libro(titulo, autor, año, numPaginas, generoLiterario, true));
            comprobarSiNuevoGenero(generoLiterario);

            controladorPrincipal.actualizarLista();
            vistaNuevoLibro.close();
        }
    }

    /**
     * Prepara los listeners
     */
    private void configurarListeners() {
        vistaNuevoLibro.getBotonGuardar().setDefaultButton(true);
        vistaNuevoLibro.getBotonGuardar().setOnAction(e -> {
            añadirNuevoLibro();
        });

        vistaNuevoLibro.getBotonCancelar().setCancelButton(true);
    }

    /**
     * Comprueba si el género que le llega existe en el combobox de los géneros
     * literarios
     *
     * @param generoLiterario representa el nuevo genero que se quiere comprobar
     */
    public void comprobarSiNuevoGenero(String generoLiterario) {
        for (Object generoAct : vistaPrincipal.getComboBoxGenero().getItems()) {
            if (generoAct.toString().toLowerCase().equals(generoLiterario.toLowerCase())) {
                return;
            }
        }
        vistaPrincipal.getComboBoxGenero().getItems().add(generoLiterario);
    }

}
