package divas.pruebaexamen.model;

public interface Gestionable<T, ID, ERegistro extends Exception, EActualizacion extends Exception> {

    void registrar(T entidad) throws ERegistro;

    void actualizar(T entidad) throws ERegistro, EActualizacion;

    void eliminar(ID identificador) throws EActualizacion;
}
