package Servidesk_OT;

import Conexiones.ConexionOTM;
import Conexiones.ConexionSDesk;

import java.sql.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class Reproceso {
    PreparedStatement str;


    ProcedimientosAPI pro = new ProcedimientosAPI();
    ConexionSDesk conexionmysql = new ConexionSDesk();
    Inserciones inser = new Inserciones();

    Statement st;

    Connection conexion;
    ResultSet con;
    int idAccion;


    public void proceso() throws SQLException {
        try {
            List<Integer> lista = new ArrayList<>();
            //Se Consulta las solicitudes en las OT MANGER cerradas  en los ultimos 4 dias
            String query = "SELECT  codigo\n" +
                    "FROM solicitud_obras\n" +
                    "WHERE est_codigo = 'CIE'\n" +
                    " AND trunc(fecres) >= trunc(sysdate) - 4\n" +
                    "ORDER BY fecha DESC";


            st = ConexionOTM.conectOTMaster.createStatement();
            con = st.executeQuery(query);

            while (con != null && con.next()) {
                int num = con.getInt(1); // Tomo el codigo de la solicitud
                lista.add(num); // guardo el codigo en la lista
            }
            if (lista.size() > 0) {
                for (Integer sol : lista) {
                    comprobacion(sol);
                }

            }

        } catch (Exception e) {
            System.err.println(e.getMessage() + "\n");
        } finally {
            try {
                st.close();
                con.close();
            } catch (Exception e) {

            }

        }

    }

    public void comprobacion(int sol) {
        try {
            //Se Consulta el estado de la solicitud en ServiAmerika que no este en estado closed
            String query = "select * \n"
                    + "from workorderstates  \n"
                    + "where  statusid != 3 \n"
                    + "  and  workorderid =  " + sol;
            conexion = conexionmysql.conectar();
            st = conexion.createStatement();
            con = st.executeQuery(query);

            if (con != null && con.next()) {
                // Si se encuentra en un estado diferente a closed , tomo la solicitud y la manda a cambiar el estado de la accion
                fase_accion(sol);
            }


        } catch (Exception e) {
            System.err.println(e.getMessage() + "\n");

        } finally {
            try {
                st.close();
                con.close();
                conexion.close();
            } catch (Exception e) {

            }
        }
    }


    public void fase_accion(int sol) {
        try {
            //Busco las accion de fase de la solicitud
            String query = "select  \n"
                    + "l.id, \n "
                    + "nvl(l.accion, ' ') as accion, \n "
                    + "decode(l.resultado, null, ' ', l.resultado) as resultado, \n "
                    + "  nvl(l.mensaje, ' ') as mensaje,  \n "
                    + "l.fecha_hora, \n "
                    + "nvl(l.codigo_solicitud,' ') as codigo_solicitud,   \n "
                    + "nvl(l.valor_anterior,' ') as valor_anterior, \n "
                    + "nvl(l.valor_actual,' ') as valor_actual, \n "
                    + "nvl(l.mensaje_oracle,' ') as mensaje_oracle, \n "
                    + " nvl(l.campo_actualizado,' ') as campo_actualizado  \n"
                    + "from log_integracion l WHERE l.valor_actual not in ('RTI', 'RAD')  \n"
                    + "AND l.CODIGO_SOLICITUD =  " + sol
                    + " and accion = 'FASE' \n  "
                    + "order by l.fecha_hora desc ";

            st = ConexionOTM.conectOTMaster.createStatement();
            con = st.executeQuery(query);
            while (con.next()) {
                int id = con.getInt(1); // Tomo el id de la accion
                String sql = "update log_integracion set resultado = null , mensaje = null where id = " + id; //  Actualizo el estado de esa accion para que el log la reprocese
                str = ConexionOTM.conectOTMaster.prepareStatement(sql);
                str.executeUpdate();

            }


        } catch (Exception e) {
            System.err.println(e.getMessage() + "\n");
        } finally {
            try {
                st.close();
                con.close();
                if (str != null) {
                    str.close();
                }
            } catch (Exception e) {

            }
        }
    }


}
