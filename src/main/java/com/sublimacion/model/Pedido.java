package com.sublimacion.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private int idPedido;
    private int idCliente;
    private String clienteNombre;
    private String clienteTelefono;
    private LocalDateTime fechaPedido;
    private LocalDateTime fechaEntrega;
    private String estado;
    private String observaciones;
    private BigDecimal total;
    private BigDecimal adelanto;
    private BigDecimal saldo;
    private int numItems;
    private List<DetallePedido> detalles = new ArrayList<>();

    public static final String PENDIENTE   = "PENDIENTE";
    public static final String EN_PROCESO  = "EN_PROCESO";
    public static final String LISTO       = "LISTO";
    public static final String ENTREGADO   = "ENTREGADO";
    public static final String CANCELADO   = "CANCELADO";

    public static final String[] ESTADOS = {PENDIENTE, EN_PROCESO, LISTO, ENTREGADO, CANCELADO};

    public Pedido() {
        this.estado    = PENDIENTE;
        this.total     = BigDecimal.ZERO;
        this.adelanto  = BigDecimal.ZERO;
        this.saldo     = BigDecimal.ZERO;
    }

    public void calcularTotal() {
        total = detalles.stream()
            .map(d -> d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        saldo = total.subtract(adelanto != null ? adelanto : BigDecimal.ZERO);
    }

    // Getters y Setters
    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDateTime fechaPedido) { this.fechaPedido = fechaPedido; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getAdelanto() { return adelanto; }
    public void setAdelanto(BigDecimal adelanto) { this.adelanto = adelanto; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public int getNumItems() { return numItems; }
    public void setNumItems(int numItems) { this.numItems = numItems; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
}
