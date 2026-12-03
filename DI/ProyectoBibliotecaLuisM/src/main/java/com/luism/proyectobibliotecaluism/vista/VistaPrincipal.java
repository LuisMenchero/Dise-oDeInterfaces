package com.luism.proyectobibliotecaluism.vista;

import controlador.ControladorPrincipal;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import modelo.Biblioteca;
import modelo.Libro;

/**
 * JavaFX App
 */
public class VistaPrincipal extends Application {

    private BorderPane raiz;

    private MenuItem menuItemArchivo1;
    private MenuItem menuItemArchivo2;
    private MenuItem menuItemLibro1;
    private MenuItem menuItemLibro2;
    private MenuItem menuItemAyuda1;

    private TextField textFieldFiltro;
    private ComboBox<String> comboBoxGenero = new ComboBox();
    private ToggleGroup grupoFiltros;
    private RadioButton radioButtonDisponibles;
    private RadioButton radioButtonPrestados;

    private ListView<Libro> listViewLibros = new ListView<>();
    private Label labelResultadosLibros = new Label();

    private GridPane gridDetallesLibro = new GridPane();
    private Label labelMensajeInicial = new Label("Selecciona un libro");
    private Label valorTitulo = new Label();
    private Label valorAutor = new Label();
    private Label valorAño = new Label();
    private Label valorPaginas = new Label();
    private Label valorGenero = new Label();
    private Label valorEstado = new Label();

    private Label labelBarraEstado;

    /**
     * Es el método que arranca primero al lanzar la app, coloca todos los
     * componentes en la escena y la muestra
     *
     * @param stage representa la ventana que va a obtener las escenas
     */
    @Override
    public void start(Stage stage) {
        Biblioteca modelo = Biblioteca.conDatosDeEjemplo();
        raiz = new BorderPane();
        raiz.setTop(crearMenu());
        raiz.setLeft(crearFiltros());
        raiz.setCenter(crearListaCentral(modelo));
        raiz.setRight(crearFicha());
        raiz.setBottom(crearLineaInformativa());

        ControladorPrincipal controladorPrincipal = new ControladorPrincipal(modelo, this, stage);

        stage.setTitle("Biblioteca");
        stage.setScene(new Scene(this.getRaiz(), 900, 550));
        stage.setMinWidth(750);
        stage.setMinHeight(450);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    /**
     * Monta la barra del menú con todos los elementos y devuelve el contenedor
     * con todos estos colocados
     *
     * @return
     */
    private MenuBar crearMenu() {
        Menu menuArchivo = new Menu("Archivo");
        menuItemArchivo1 = new MenuItem("Nuevo libro");

        menuItemArchivo2 = new MenuItem("Salir");
        menuArchivo.getItems().add(menuItemArchivo1);
        menuArchivo.getItems().add(menuItemArchivo2);

        Menu menuLibro = new Menu("Libro");
        menuItemLibro1 = new MenuItem("Prestar");
        menuItemLibro1.setDisable(true);
        menuItemLibro2 = new MenuItem("Devolver");
        menuItemLibro2.setDisable(true);
        menuLibro.getItems().add(menuItemLibro1);
        menuLibro.getItems().add(menuItemLibro2);

        Menu menuAyuda = new Menu("Ayuda");
        menuItemAyuda1 = new MenuItem("Acerca de");
        menuAyuda.getItems().add(menuItemAyuda1);

        return new MenuBar(menuArchivo, menuLibro, menuAyuda);
    }

    /**
     * Monta un bloque con todos los elementos para usarlos de filtros y
     * devuelve el contenedor con todos estos colocados
     *
     * @return
     */
    private VBox crearFiltros() {
        Label labelBuscar = new Label("Buscar");
        labelBuscar.setFont(Font.font("System", FontWeight.BOLD, 15));

        textFieldFiltro = new TextField();
        textFieldFiltro.setPromptText("Titulo o autor");

        Label labelGenero = new Label("Género");
        labelGenero.setFont(Font.font("System", FontWeight.BOLD, 15));

        comboBoxGenero.getItems().addAll("todos", "novela", "teatro", "narrativo", "fantasía épica", "novela de fantasía", "ciencia ficción", "no ficción");
        comboBoxGenero.getSelectionModel().select("todos");

        Label labelDisponibilidad = new Label("Disponibilidad");
        labelDisponibilidad.setFont(Font.font("System", FontWeight.BOLD, 15));

        grupoFiltros = new ToggleGroup();
        RadioButton radioButtonTodos = new RadioButton(" Todos");
        radioButtonTodos.setToggleGroup(grupoFiltros);
        radioButtonDisponibles = new RadioButton(" Disponibles");
        radioButtonDisponibles.setToggleGroup(grupoFiltros);
        radioButtonPrestados = new RadioButton(" Prestados");
        radioButtonPrestados.setToggleGroup(grupoFiltros);
        grupoFiltros.selectToggle(radioButtonTodos);

        VBox panelIzq = new VBox(labelBuscar, textFieldFiltro, labelGenero, comboBoxGenero, labelDisponibilidad, radioButtonTodos, radioButtonDisponibles, radioButtonPrestados);
        panelIzq.setPadding(new Insets(20));
        panelIzq.setSpacing(15);
        return panelIzq;

    }

    /**
     * Monta el listview con la información de los libros y el label que dice la
     * cantidad de resultados y devuelve el contenedor con todos estos colocados
     *
     * @param modelo representa la biblioteca que contiene todo sobre los libros
     * @return
     */
    private VBox crearListaCentral(Biblioteca modelo) {
        ContextMenu menuContexto = new ContextMenu();
        MenuItem menuItemContexto1 = new MenuItem("Eliminar");
        menuContexto.getItems().add(menuItemContexto1);
        listViewLibros.setContextMenu(menuContexto);

        mostrarContador(listViewLibros.getItems().size(), modelo.getLibros().size());
        VBox panelCentral = new VBox(listViewLibros, labelResultadosLibros);
        panelCentral.setPadding(new Insets(20));
        panelCentral.setSpacing(5);
        return panelCentral;
    }

    /**
     * Actualiza el label con el número de libros filtrados y en número de
     * libros totales que hay en la biblioteca
     *
     * @param numLibrosResultado representa el número de libros filtrados
     * @param numLibrosTotales representa el número de libros totales que hay en
     * la biblioteca
     */
    public void mostrarContador(int numLibrosResultado, int numLibrosTotales) {
        labelResultadosLibros.setText("Mostrando " + numLibrosResultado + " de " + numLibrosTotales + " libros");
    }

    /**
     * Monta un bloque con todos los labels de información y devuelve el
     * contenedor con todos estos colocados
     *
     * @return
     */
    private GridPane crearFicha() {
        GridPane panelFicha = new GridPane();
        panelFicha.setHgap(15);
        panelFicha.setVgap(10);
        panelFicha.setPadding(new Insets(20, 20, 10, 10));

        Label labelFicha = new Label("Ficha");
        labelFicha.setFont(Font.font("System", FontWeight.BOLD, 15));
        panelFicha.add(labelFicha, 0, 0, 2, 1);

        labelMensajeInicial.setTextFill(Color.GREY);
        panelFicha.add(labelMensajeInicial, 0, 1, 2, 1);

        gridDetallesLibro.setHgap(15);
        gridDetallesLibro.setVgap(8);
        gridDetallesLibro.setVisible(false);
        gridDetallesLibro.setManaged(false);

        Label lblTit = new Label("Título:");
        lblTit.setTextFill(Color.GREY);
        Label lblAut = new Label("Autor:");
        lblAut.setTextFill(Color.GREY);
        Label lblAño = new Label("Año:");
        lblAño.setTextFill(Color.GREY);
        Label lblPag = new Label("Páginas:");
        lblPag.setTextFill(Color.GREY);
        Label lblGen = new Label("Género:");
        lblGen.setTextFill(Color.GREY);
        Label lblEst = new Label("Estado:");
        lblEst.setTextFill(Color.GREY);

        valorTitulo.setWrapText(true);
        valorTitulo.setMaxWidth(170);

        gridDetallesLibro.add(lblTit, 0, 0);
        gridDetallesLibro.add(valorTitulo, 1, 0);
        gridDetallesLibro.add(lblAut, 0, 1);
        gridDetallesLibro.add(valorAutor, 1, 1);
        gridDetallesLibro.add(lblAño, 0, 2);
        gridDetallesLibro.add(valorAño, 1, 2);
        gridDetallesLibro.add(lblPag, 0, 3);
        gridDetallesLibro.add(valorPaginas, 1, 3);
        gridDetallesLibro.add(lblGen, 0, 4);
        gridDetallesLibro.add(valorGenero, 1, 4);
        gridDetallesLibro.add(lblEst, 0, 5);
        gridDetallesLibro.add(valorEstado, 1, 5);

        panelFicha.add(gridDetallesLibro, 0, 1, 2, 1);

        Label labelInfo = new Label("Prestar y Devolver están en el menú Libro.\nPara eliminar un libro, haz clic derecho sobre\nél en la lista.");
        labelInfo.setTextFill(Color.GREY);
        panelFicha.add(labelInfo, 0, 2, 2, 1);

        return panelFicha;
    }

    /**
     * Monta un bloque con el label de información y devuelve el contenedor con
     * este colocado
     *
     * @return
     */
    private HBox crearLineaInformativa() {
        labelBarraEstado = new Label("");
        HBox panelInf = new HBox(labelBarraEstado);
        panelInf.setPadding(new Insets(20));
        return panelInf;
    }

    // GETTERS Y SETTERS
    public BorderPane getRaiz() {
        return raiz;
    }

    public MenuItem getMenuItemArchivo1() {
        return menuItemArchivo1;
    }

    public MenuItem getMenuItemArchivo2() {
        return menuItemArchivo2;
    }

    public MenuItem getMenuItemLibro1() {
        return menuItemLibro1;
    }

    public MenuItem getMenuItemLibro2() {
        return menuItemLibro2;
    }

    public MenuItem getMenuItemAyuda1() {
        return menuItemAyuda1;
    }

    public TextField getTextFieldFiltro() {
        return textFieldFiltro;
    }

    public ComboBox<String> getComboBoxGenero() {
        return comboBoxGenero;
    }

    public ToggleGroup getGrupoFiltros() {
        return grupoFiltros;
    }

    public RadioButton getRadioButtonDisponibles() {
        return radioButtonDisponibles;
    }

    public RadioButton getRadioButtonPrestados() {
        return radioButtonPrestados;
    }

    public ListView<Libro> getListViewLibros() {
        return listViewLibros;
    }

    public Label getLabelResultadosLibros() {
        return labelResultadosLibros;
    }

    public GridPane getGridDetallesLibro() {
        return gridDetallesLibro;
    }

    public Label getLabelMensajeInicial() {
        return labelMensajeInicial;
    }

    public Label getValorTitulo() {
        return valorTitulo;
    }

    public Label getValorAutor() {
        return valorAutor;
    }

    public Label getValorAño() {
        return valorAño;
    }

    public Label getValorPaginas() {
        return valorPaginas;
    }

    public Label getValorGenero() {
        return valorGenero;
    }

    public Label getValorEstado() {
        return valorEstado;
    }

    public Label getLabelBarraEstado() {
        return labelBarraEstado;
    }

}
