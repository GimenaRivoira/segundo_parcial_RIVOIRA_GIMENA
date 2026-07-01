/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controllers;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import modelo.Carrito;
import modelo.Producto;
import tienda.OperacionInvalidaException;

/**
 * FXML Controller class
 *
 * @author Gimena
 */
public class AppController implements Initializable {

    @FXML private TableView<Producto> productosTable;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    
    @FXML private TextField txtCantidad;
    @FXML private ListView<Carrito> listCarrito;
    @FXML private Label lblMensaje;
    @FXML private Button btnAgregar;
    @FXML private Button btnConfirmar;
    
    private static final String productos_dat = "productos.dat";
    private static final String ARCHIVO_TICKET = "ticket.txt";
    
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private final ObservableList<Carrito> carrito = FXCollections.observableArrayList();
   
    
    private void cargarProductos() {
        try {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(productos_dat))) {
                List<Producto> lista = (List<Producto>) ois.readObject();
                productos.setAll(lista);
                mostrarMensaje("Productos cargados");
            } catch (Exception e) {
                throw new OperacionInvalidaException("Error al leer el archivo de productos " + e.getMessage());
            }
        } catch (OperacionInvalidaException e) {
            mostrarMensaje(e.getMessage());
        }
    }
    
    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }
    
    private Carrito buscarEnCarrito(Producto producto) {
        for (Carrito item : carrito) {
            if (item.getProducto() == producto) {
                return item;
            }
        }
        return null;
    }
    
    @FXML
    private void agregarAlCarrito() {
        Producto seleccionado = productosTable.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto de la tabla");
            return;
        }

        int cantidad;
        
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (Exception e) {
            mostrarMensaje("La cantidad debe ser un numero entero valido");
            return;
        }

        if (cantidad <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a 0");
            return;
        }

        Carrito existente = buscarEnCarrito(seleccionado);
        int yaEnCarrito = (existente != null) ? existente.getCantidad() : 0;

        if (cantidad + yaEnCarrito > seleccionado.getStock()) {
            mostrarMensaje("Stock insuficiente para " + seleccionado.getNombre());
            return;
        }

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + cantidad);
            listCarrito.refresh();
        } else {
            carrito.add(new Carrito(seleccionado, cantidad));
        }

        txtCantidad.clear();
        mostrarMensaje("Producto agregado al carrito");
    }
    
    private boolean generarTicket(double total) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_TICKET))) {
            for (Carrito item : carrito) {
                pw.println(item.getProducto().getNombre() + " - " + item.getCantidad() + " - $" + item.getSubtotal());
            }
            pw.println("Total: " + total);
            return true;
        } catch (Exception e) {
            mostrarMensaje("Error al generar el ticket: " + e.getMessage());
            return false;
        }
    }
    
    private boolean guardarProductos() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(productos_dat))) {
            oos.writeObject(new ArrayList<>(productos));
            return true;
        } catch (IOException e) {
            mostrarMensaje("Error al actualizar el archivo de productos: " + e.getMessage());
            return false;
        }
    }
    
    @FXML
    private void confirmarCompra() {
        if (carrito.isEmpty()) {
            mostrarMensaje("El carrito esta vacio");
            return;
        }

        double total = 0;
        for (Carrito item : carrito) {
            total += item.getSubtotal();
        }

        if (!generarTicket(total)) {
            return;
        }

        for (Carrito item : carrito) {
            Producto p = item.getProducto();
            p.setStock(p.getStock() - item.getCantidad());
        }

        if (!guardarProductos()) {
            return;
        }

        productosTable.refresh();
        carrito.clear();
        mostrarMensaje("Ticket generado para su compra");
    }
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        productosTable.setItems(productos);
        listCarrito.setItems(carrito);

        cargarProductos();
    }    
    
}
