/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luism.proyectobibliotecaluism.vista;

import controlador.ControladorNuevoLibro;
import controlador.ControladorPrincipal;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import modelo.Biblioteca;

/**
 *
 * @author luism
 */
public class VistaNuevoLibro extends Stage {

    private TextField textFieldTitulo;
    private TextField textFieldAutor;
    private Spinner<Integer> spinnerAño;
    private Spinner<Integer> spinnerNumPaginas;
    private ComboBox<String> comboBoxGenero;
    private Button botonGuardar;
    private Button botonCancelar;

    /**
     * Constructor de la clase VistaNuevoLibro que coloca todos los elementos de
     * esta vista modular
     *
     * @param propietario representa la ventana que ha llamado crear esta
     * ventana modular
     * @param vistaPrincipal representa la vista que ha llamado crear esta
     * ventana modular
     * @param modelo representa toda la información sobre los libros existentes
     * en la biblioteca
     * @param controladorPrincipal representa el controlador que usa la ventana
     * principal
     */
    public VistaNuevoLibro(Window propietario, VistaPrincipal vistaPrincipal, Biblioteca modelo, ControladorPrincipal controladorPrincipal) {
        textFieldTitulo = new TextField();
        textFieldTitulo.setPromptText("Introduce el título");

        textFieldAutor = new TextField();
        textFieldAutor.setPromptText("Nombre y apellidos");

        spinnerAño = new Spinner<>(1000, 2026, 2026);
        spinnerAño.setEditable(true);

        spinnerNumPaginas = new Spinner<>(1, 10000, 200);
        spinnerNumPaginas.setEditable(true);

        comboBoxGenero = new ComboBox<>();
        comboBoxGenero.getItems().addAll("novela", "teatro", "narrativo", "fantasía épica", "novela de fantasía", "ciencia ficción", "no ficción");
        comboBoxGenero.setEditable(true);
        comboBoxGenero.setPromptText("Selecciona o escribe un género");

        botonGuardar = new Button("Guardar");

        botonCancelar = new Button("Cancelar");
        botonCancelar.setOnAction(e -> close());

        GridPane panelPrincipal = new GridPane();
        panelPrincipal.setHgap(10);
        panelPrincipal.setVgap(12);
        panelPrincipal.setPadding(new Insets(20));

        panelPrincipal.add(new Label("Título:"), 0, 0);
        panelPrincipal.add(textFieldTitulo, 1, 0);

        panelPrincipal.add(new Label("Autor:"), 0, 1);
        panelPrincipal.add(textFieldAutor, 1, 1);

        panelPrincipal.add(new Label("Año:"), 0, 2);
        panelPrincipal.add(spinnerAño, 1, 2);

        panelPrincipal.add(new Label("Páginas:"), 0, 3);
        panelPrincipal.add(spinnerNumPaginas, 1, 3);

        panelPrincipal.add(new Label("Género:"), 0, 4);
        panelPrincipal.add(comboBoxGenero, 1, 4);

        HBox panelBotones = new HBox(10, botonCancelar, botonGuardar);
        panelBotones.setAlignment(Pos.CENTER_RIGHT);
        panelPrincipal.add(panelBotones, 0, 5, 2, 1);

        ControladorNuevoLibro controladorNuevoLibro = new ControladorNuevoLibro(vistaPrincipal, this, modelo, controladorPrincipal);

        Scene escena = new Scene(panelPrincipal, 400, 300);
        this.setScene(escena);

        setTitle("Nuevo libro");
        initOwner(propietario);
        initModality(Modality.WINDOW_MODAL);
        setResizable(false);
    }

    // GETTERS Y SETTERS
    public TextField getTextFieldTitulo() {
        return textFieldTitulo;
    }

    public TextField getTextFieldAutor() {
        return textFieldAutor;
    }

    public Spinner<Integer> getSpinnerAño() {
        return spinnerAño;
    }

    public Spinner<Integer> getSpinnerNumPaginas() {
        return spinnerNumPaginas;
    }

    public ComboBox<String> getComboBoxGenero() {
        return comboBoxGenero;
    }

    public Button getBotonGuardar() {
        return botonGuardar;
    }

    public Button getBotonCancelar() {
        return botonCancelar;
    }

}
