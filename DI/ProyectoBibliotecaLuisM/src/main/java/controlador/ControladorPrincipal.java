/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import com.luism.proyectobibliotecaluism.vista.VistaNuevoLibro;
import com.luism.proyectobibliotecaluism.vista.VistaPrincipal;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.RadioButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import modelo.Biblioteca;
import modelo.Libro;

/**
 *
 * @author luism
 */
public class ControladorPrincipal {

    private Stage stage;
    private VistaPrincipal vistaPrincipal;
    private Biblioteca modelo;
    private ObservableList<Libro> listaOriginal;
    private final FilteredList<Libro> filtrados;

    /**
     * Contructor de la clase ControladorPrincipal
     *
     * @param modelo representa toda la información sobre los libros existentes
     * en la biblioteca
     * @param vistaPrincipal representa la vista principal que lo va a usar
     * @param stage
     */
    public ControladorPrincipal(Biblioteca modelo, VistaPrincipal vistaPrincipal, Stage stage) {
        this.modelo = modelo;
        this.vistaPrincipal = vistaPrincipal;
        this.stage = stage;
        this.listaOriginal = FXCollections.observableArrayList(modelo.getLibros());
        this.filtrados = new FilteredList<>(listaOriginal, libro -> true);
        configurarListaYListeners();
    }

    /**
     * Prepara los listeners y la lista
     */
    private void configurarListaYListeners() {
        vistaPrincipal.getListViewLibros().setItems(filtrados);
        vistaPrincipal.mostrarContador(filtrados.size(), listaOriginal.size());

        var propiedadSeleccion = vistaPrincipal.getListViewLibros().getSelectionModel().selectedItemProperty();

        vistaPrincipal.getMenuItemLibro1().disableProperty().bind(
            Bindings.createBooleanBinding(() -> {
                Libro seleccionado = propiedadSeleccion.get();
                return seleccionado == null || !seleccionado.isDisponible();
            }, propiedadSeleccion)
        );

        vistaPrincipal.getMenuItemLibro2().disableProperty().bind(
            Bindings.createBooleanBinding(() -> {
                Libro seleccionado = propiedadSeleccion.get();
                return seleccionado == null || seleccionado.isDisponible();
            }, propiedadSeleccion)
        );

        vistaPrincipal.getMenuItemLibro1().setOnAction(e -> {
            Libro libroSeleccionado = propiedadSeleccion.get();
            if (libroSeleccionado != null) {
                libroSeleccionado.prestar();
                vistaPrincipal.getListViewLibros().getSelectionModel().clearSelection(); // Esto dispara el bind automáticamente
                mostrarMensaje("Libro prestado.");
            }
        });

        vistaPrincipal.getMenuItemLibro2().setOnAction(e -> {
            Libro libroSeleccionado = propiedadSeleccion.get();
            if (libroSeleccionado != null) {
                libroSeleccionado.devolver();
                vistaPrincipal.getListViewLibros().getSelectionModel().clearSelection(); // Esto dispara el bind automáticamente
                mostrarMensaje("Libro devuelto.");
            }
        });

        vistaPrincipal.getTextFieldFiltro().textProperty().addListener((obs, viejo, nuevo) -> {
            actualizarLista();
            mostrarMensaje("Busqueda por texto.");
        });

        vistaPrincipal.getComboBoxGenero().valueProperty().addListener((obs, viejo, nuevo) -> {
            actualizarLista();
            if (nuevo.equals("todos")) {
                mostrarMensaje("Mostrados libros de todos los géneros.");
            } else {
                mostrarMensaje("Filtrado por genero: " + nuevo + ".");
            }
        });

        vistaPrincipal.getGrupoFiltros().selectedToggleProperty().addListener((obs, viejo, nuevo) -> {
            actualizarLista();
            RadioButton seleccion = (RadioButton) nuevo;
            if (seleccion.getText().trim().equalsIgnoreCase("Todos")) {
                mostrarMensaje("Mostrados libros tanto prestados como disponibles.");
            } else {
                mostrarMensaje("Filtrado por" + seleccion.getText().toLowerCase() + ".");
            }
        });

        propiedadSeleccion.addListener((obs, libroAnterior, libroSeleccionado) -> {
            mostrarFichaLibro(libroSeleccionado);
            if (libroSeleccionado != null) {
                mostrarMensaje("Libro seleccionado.");
            }

            vistaPrincipal.getListViewLibros().getContextMenu().setOnAction(e -> {
                eliminarLibroLista(libroSeleccionado);
            });
        });

        
        vistaPrincipal.getListViewLibros().setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && event.getButton() == MouseButton.PRIMARY) {
                Libro seleccionado = propiedadSeleccion.get();
                if (seleccionado != null) {
                    VistaNuevoLibro ventanaNuevoLibro = new VistaNuevoLibro(stage, vistaPrincipal, modelo, this);
                    ventanaNuevoLibro.getTextFieldAutor().setText(seleccionado.getAutor());
                    ventanaNuevoLibro.getTextFieldTitulo().setText(seleccionado.getTitulo());
                    ventanaNuevoLibro.getComboBoxGenero().getSelectionModel().select(seleccionado.getGenero());
                    ventanaNuevoLibro.getSpinnerAño().getValueFactory().setValue(seleccionado.getAnio());
                    ventanaNuevoLibro.getSpinnerNumPaginas().getValueFactory().setValue(seleccionado.getPaginas());

                    mostrarMensaje("Modificación de libro.");
                    ventanaNuevoLibro.showAndWait();
                    mostrarMensaje("Libro modificado.");
                }
            }
        });

        vistaPrincipal.getMenuItemArchivo1().setOnAction(e -> {
            VistaNuevoLibro ventanaNuevoLibro = new VistaNuevoLibro(stage, vistaPrincipal, modelo, this);
            mostrarMensaje("Añadir nuevo libro.");
            ventanaNuevoLibro.showAndWait();
            mostrarMensaje("Nuevo libro añadido.");
        });

        vistaPrincipal.getMenuItemArchivo1().setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN));

        vistaPrincipal.getMenuItemArchivo2().setOnAction(e -> {
            Alert confirmacionSalir = new Alert(AlertType.CONFIRMATION);
            confirmacionSalir.setTitle("Confirmación");
            confirmacionSalir.setHeaderText("¿Esta seguro que quiere salir?");
            confirmacionSalir.setContentText("Se saldrá del programa.");

            boolean confirmado = confirmacionSalir.showAndWait().map(respuesta -> respuesta == ButtonType.OK).orElse(false);

            if (confirmado) {
                Platform.exit();
            }
        });
        vistaPrincipal.getMenuItemArchivo2().setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.SHORTCUT_DOWN));

        vistaPrincipal.getMenuItemAyuda1().setOnAction(e -> {
            Alert informacion = new Alert(AlertType.INFORMATION);
            informacion.setTitle("Acerca de");
            informacion.setHeaderText("Acerca del programa");
            informacion.setContentText("Este es el Proyecto de la Biblioteca de 2º de DAM.\nHecho por Luis Mechero.");
            mostrarMensaje("Información -Acerca de-");
            informacion.showAndWait();
        });
    }

    /**
     * Actualiza el textview dependiendo de los filtros y los libros existentes
     */
    public void actualizarLista() {
        filtrados.setPredicate(this::cumpleFiltros);   // búsqueda + género + disponibilidad
        listaOriginal.clear();
        listaOriginal.addAll(modelo.getLibros());
        vistaPrincipal.mostrarContador(filtrados.size(), modelo.getLibros().size());
    }

    /**
     * Comprueba que filtros cumple un determinado libro y devuelve una
     * confirmación
     *
     * @param libro representa un libro que queremos comprobar con los filtros
     * seleccionados
     * @return
     */
    private boolean cumpleFiltros(Libro libro) {
        String textoBusqueda = vistaPrincipal.getTextFieldFiltro().getText();
        if (textoBusqueda != null && !textoBusqueda.isBlank()) {
            String filtro = textoBusqueda.toLowerCase();
            boolean coincideTitulo = libro.getTitulo().toLowerCase().contains(filtro);
            boolean coincideAutor = libro.getAutor().toLowerCase().contains(filtro);
            if (!coincideTitulo && !coincideAutor) {
                return false;
            }
        }

        Object generoSeleccionado = vistaPrincipal.getComboBoxGenero().getValue();
        if (generoSeleccionado != null && !generoSeleccionado.toString().equalsIgnoreCase("todos")) {
            if (!libro.getGenero().equalsIgnoreCase(generoSeleccionado.toString())) {
                return false;
            }
        }

        if (vistaPrincipal.getRadioButtonDisponibles().isSelected() && !libro.isDisponible()) {
            return false;
        }
        if (vistaPrincipal.getRadioButtonPrestados().isSelected() && libro.isDisponible()) {
            return false;
        }

        return true;
    }

    /**
     * Coloca todos los textos en los respectivos labels con la información del
     * libro que recibe, si este es null, pone texto por defecto
     *
     * @param libro representa el libro seleccionado en el listview
     */
    private void mostrarFichaLibro(Libro libro) {
        if (libro == null) {
            vistaPrincipal.getLabelMensajeInicial().setVisible(true);
            vistaPrincipal.getLabelMensajeInicial().setManaged(true);
            vistaPrincipal.getGridDetallesLibro().setVisible(false);
            vistaPrincipal.getGridDetallesLibro().setManaged(false);
            return;
        }

        vistaPrincipal.getLabelMensajeInicial().setVisible(false);
        vistaPrincipal.getLabelMensajeInicial().setManaged(false);
        vistaPrincipal.getGridDetallesLibro().setVisible(true);
        vistaPrincipal.getGridDetallesLibro().setManaged(true);

        vistaPrincipal.getValorTitulo().setText(libro.getTitulo());
        vistaPrincipal.getValorAutor().setText(libro.getAutor());
        vistaPrincipal.getValorAño().setText(String.valueOf(libro.getAnio()));
        vistaPrincipal.getValorPaginas().setText(String.valueOf(libro.getPaginas()));
        vistaPrincipal.getValorGenero().setText(libro.getGenero());

        if (libro.isDisponible()) {
            vistaPrincipal.getValorEstado().setText("Disponible");
            vistaPrincipal.getValorEstado().setTextFill(Color.GREEN);
        } else {
            vistaPrincipal.getValorEstado().setText("Prestado");
            vistaPrincipal.getValorEstado().setTextFill(Color.RED);
        }
        vistaPrincipal.getValorEstado().setFont(Font.font("System", FontWeight.BOLD, 16));
    }

    /**
     * Coloca el texto de información en el label de la última acción tomada
     *
     * @param texto representa el mensaje de la última acción que la llama
     */
    public void mostrarMensaje(String texto) {
        vistaPrincipal.getLabelBarraEstado().setText(texto);
    }

    /**
     * Elimina un libro tanto del listview como del array de la biblioteca
     *
     * @param libro representa el libro seleccionado en el listview
     */
    public void eliminarLibroLista(Libro libro) {
        Alert confirmacionEliminar = new Alert(AlertType.CONFIRMATION);
        confirmacionEliminar.setTitle("Confirmación");
        confirmacionEliminar.setHeaderText("¿Esta seguro que quiere eliminar el libro " + libro.getTitulo() + " ?");
        confirmacionEliminar.setContentText("No se podrá recuperar el libro una vez se confirme.");

        boolean confirmado = confirmacionEliminar.showAndWait().map(respuesta -> respuesta == ButtonType.OK).orElse(false);

        if (confirmado) {
            modelo.eliminar(libro);
            actualizarLista();
            mostrarMensaje("Libro eliminado.");
        }
    }
}
