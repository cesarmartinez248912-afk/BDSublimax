package com.sublimacion.model;

import java.math.BigDecimal;

public class DetallePedido {
    private int idDetalle;
    private int idPedido;
    private int idProducto;
    private String productoNombre;
    private int cantidad;
    private BigDecimal precioUnitario;
    private String personalizacion;

    public DetallePedido() {}

    public DetallePedido(int idProducto, String productoNombre, int cantidad,
                         BigDecimal precioUnitario, String personalizacion) {
        this.idProducto      = idProducto;
        this.productoNombre  = productoNombre;
        this.cantidad        = cantidad;
        this.precioUnitario  = precioUnitario;
        this.personalizacion = personalizacion;
    }

    public BigDecimal getSubtotal() {
        if (precioUnitario == null) return BigDecimal.ZERO;
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    // Getters y Setters
    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }
    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public String getPersonalizacion() { return personalizacion; }
    public void setPersonalizacion(String personalizacion) { this.personalizacion = personalizacion; }
}
