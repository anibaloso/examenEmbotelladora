package divas.pruebaexamen.repository;

import com.mysql.cj.xdevapi.Client;
import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.modelo.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class DespachoRepository {
    ClienteRepository clienteRepository= new ClienteRepository();
    List<Despacho> listaDespachos;
    List<DetalleDespacho> listaDetalleDespacho= new ArrayList<>();

    public List<Despacho> mostrarTodosDespachos(){
        listaDespachos=new ArrayList<>();

        String sql="SELECT * FROM despacho";

        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                ){
            while(rs.next()){
                Despacho despacho = mapearDespacho(rs);
                if(despacho!=null){
                    listaDespachos.add(despacho);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }


        return listaDespachos;
    }
//
//    private List<DetalleDespacho> retenerDetallesDespacho(){
//
//        return listaDetalleDespacho;
//    }

    public void agregarProductoNuevoDespacho(){
        listaDetalleDespacho= new ArrayList<>();
        String sql="INSERT INTO detalle_despacho  ";

    }


    public void agregarDespacho(Despacho despacho){
//        String sql = "INSERT INTO despacho (num_despacho,fecha,rut_cliente,estado)"+
//                "VALUES (?,CURRENT_DATE(),?,?)";
//        try(
//                Connection con = ConexionBD.getConnection();
//                PreparedStatement ps = con.prepareStatement(sql);
//                ){
//            EstadoDespacho estadoDespacho= new EstadoDespacho();
//            ps.setString(1,despacho.getNumeroDespacho());
////            ps.setString(3,despacho.getCliente());
//            ps.setString(4, estadoDespacho.getEstado().name());
//
//        }catch(SQLException e){
//            e.printStackTrace();
//        }
//

    }

    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        String num_despacho=rs.getString("num_despacho");
        Date fecha=rs.getDate("fecha");
        String rut_cliente=rs.getString("rut_cliente");
        String estadoTexto=rs.getString("estado");

        TipoEstadoDespacho tipoEstadoDespacho = TipoEstadoDespacho.PENDIENTE;
        if(estadoTexto !=null && !estadoTexto.isBlank()){
            tipoEstadoDespacho=TipoEstadoDespacho.valueOf(estadoTexto.trim().toUpperCase());
        }

        EstadoDespacho estadoDespacho= new EstadoDespacho();
        estadoDespacho.setEstado(tipoEstadoDespacho);

        Cliente cliente=buscarClientePorRut(rut_cliente);

        return new Despacho(num_despacho,fecha,cliente,estadoDespacho);
    }

    private Cliente buscarClientePorRut(String rutCliente) {
        if(rutCliente ==null || rutCliente.isBlank()){
            return null;
        }
        for(Cliente cliente : clienteRepository.obtenerTodos()){
            if(cliente.getRut()!=null && cliente.getRut().equalsIgnoreCase(rutCliente.trim())){
                return cliente;
            }
        }
        return null;
    }

}
