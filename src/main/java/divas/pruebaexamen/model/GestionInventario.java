package divas.pruebaexamen.model;

import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;

import java.sql.SQLException;
import java.util.List;

public interface GestionInventario {

    void agregarStock(String codigo, int cantidad)
            throws SQLException, ProductoNoEncontradoException;

    void descontarStock(String codigo, int cantidad)
            throws SQLException, ProductoNoEncontradoException, StockInsuficienteException;

    int consultarStock(String codigo) throws SQLException, ProductoNoEncontradoException;

    List<Producto> listarProductos() throws SQLException;
}
