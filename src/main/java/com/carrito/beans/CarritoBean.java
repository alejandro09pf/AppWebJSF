package com.carrito.beans;

import com.carrito.model.CartItem;
import com.carrito.model.Product;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ManagedBean(name = "carritoBean")
@SessionScoped
public class CarritoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // Formulario para agregar productos
    private Long productoId;
    private String productoNombre;

    // Carrito: mapa de productos por ID
    private Map<Long, CartItem> carrito = new HashMap<>();

    // Para editar productos
    private Long editandoId;
    private String nuevoNombre;

    public CarritoBean() {
    }

    // AGREGAR PRODUCTO AL CARRITO
    public String agregarProducto() {
        if (productoId == null || productoId <= 0) {
            addMessage("El ID del producto debe ser mayor a 0", FacesMessage.SEVERITY_ERROR);
            return null;
        }

        if (productoNombre == null || productoNombre.trim().isEmpty()) {
            addMessage("El nombre del producto es obligatorio", FacesMessage.SEVERITY_ERROR);
            return null;
        }

        // Si el producto ya existe, aumentar cantidad
        if (carrito.containsKey(productoId)) {
            CartItem item = carrito.get(productoId);
            item.setCantidad(item.getCantidad() + 1);
            addMessage("Cantidad actualizada: " + productoNombre, FacesMessage.SEVERITY_INFO);
        } else {
            // Crear nuevo producto y agregarlo al carrito
            Product product = new Product(productoId, productoNombre.trim());
            CartItem item = new CartItem(product, 1);
            carrito.put(productoId, item);
            addMessage("Producto agregado al carrito: " + productoNombre, FacesMessage.SEVERITY_INFO);
        }

        // Limpiar formulario
        productoId = null;
        productoNombre = null;

        return null;
    }

    // AUMENTAR CANTIDAD
    public void aumentarCantidad(Long id) {
        CartItem item = carrito.get(id);
        if (item != null) {
            item.setCantidad(item.getCantidad() + 1);
            addMessage("Cantidad aumentada", FacesMessage.SEVERITY_INFO);
        }
    }

    // DISMINUIR CANTIDAD
    public void disminuirCantidad(Long id) {
        CartItem item = carrito.get(id);
        if (item != null) {
            if (item.getCantidad() > 1) {
                item.setCantidad(item.getCantidad() - 1);
                addMessage("Cantidad disminuida", FacesMessage.SEVERITY_INFO);
            } else {
                addMessage("La cantidad mínima es 1", FacesMessage.SEVERITY_WARN);
            }
        }
    }

    // ELIMINAR PRODUCTO DEL CARRITO
    public void eliminarProducto(Long id) {
        CartItem removed = carrito.remove(id);
        if (removed != null) {
            addMessage("Producto eliminado del carrito", FacesMessage.SEVERITY_INFO);
        }
    }

    // INICIAR EDICIÓN
    public void iniciarEdicion(Long id) {
        editandoId = id;
        CartItem item = carrito.get(id);
        if (item != null) {
            nuevoNombre = item.getProduct().getNombre();
        }
    }

    // GUARDAR EDICIÓN
    public void guardarEdicion() {
        if (editandoId != null && nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            CartItem item = carrito.get(editandoId);
            if (item != null) {
                item.getProduct().setNombre(nuevoNombre.trim());
                addMessage("Producto actualizado", FacesMessage.SEVERITY_INFO);
            }
        }
        cancelarEdicion();
    }

    // CANCELAR EDICIÓN
    public void cancelarEdicion() {
        editandoId = null;
        nuevoNombre = null;
    }

    // VACIAR CARRITO
    public void vaciarCarrito() {
        carrito.clear();
        addMessage("Carrito vaciado", FacesMessage.SEVERITY_INFO);
    }

    // OBTENER LISTA DE ITEMS DEL CARRITO
    public List<CartItem> getItems() {
        return new ArrayList<>(carrito.values());
    }

    // VERIFICAR SI EL CARRITO ESTÁ VACÍO
    public boolean isCarritoVacio() {
        return carrito.isEmpty();
    }

    // OBTENER TOTAL DE PRODUCTOS
    public int getTotalProductos() {
        return carrito.values().stream()
                .mapToInt(CartItem::getCantidad)
                .sum();
    }

    // VERIFICAR SI ESTÁ EDITANDO UN PRODUCTO
    public boolean isEditando(Long id) {
        return editandoId != null && editandoId.equals(id);
    }

    // AGREGAR MENSAJE
    private void addMessage(String summary, FacesMessage.Severity severity) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, summary, null));
    }

    // GETTERS Y SETTERS
    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public String getNuevoNombre() {
        return nuevoNombre;
    }

    public void setNuevoNombre(String nuevoNombre) {
        this.nuevoNombre = nuevoNombre;
    }
}
