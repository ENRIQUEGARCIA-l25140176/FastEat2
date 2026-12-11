package com.ejemplo.fasteast.model;

import com.google.firebase.Timestamp;
import java.util.List;

public class Order {
    public static final String STATUS_RECIBIDO = "recibido";
    public static final String STATUS_PREPARANDO = "preparando";
    public static final String STATUS_LISTO = "listo";
    public static final String STATUS_ENTREGADO = "entregado";

    private String id;
    private String usuario_id;
    private List<OrderItem> items;
    private double total;
    private String estatus;
    private Timestamp timestamp;

    public Order() {
    }

    public Order(String id, String usuario_id, List<OrderItem> items,
                 double total, String estatus, Timestamp timestamp) {
        this.id = id;
        this.usuario_id = usuario_id;
        this.items = items;
        this.total = total;
        this.estatus = estatus;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsuario_id() {
        return usuario_id;
    }

    public void setUsuario_id(String usuario_id) {
        this.usuario_id = usuario_id;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}