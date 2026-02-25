package Servidesk_OT;

import Conexiones.ConexionOTM;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author estudiante.soporte
 */
public class LogIntegracion {

    //Connection conn; //Variable de conexión
    Statement STsolicitud; //Objeto utilizado para ejecutar las sentencias sql
    ResultSet RSsolicitud; //contiene los resultados de las consultas
    String id, insertar; //Variables que contienen las operaciones de sql, en cada procedimiento
    int GuardarId; //Contiene el id próximo de la tabla log_integracion
    PreparedStatement pstat;
    boolean ok = false;

    ////////Creando los objetos correspondientes a cada una de las clases que se deben invocar///////
    //ConexionOTM prob1 = new ConexionOTM();
    private Tools tools = new Tools();
    private Mail email = new Mail();

    //Método que registra la información de una solicitud en la tabla log_integracion
    public void Registrar_Log(String accion, String resultado, String mensaje,
            String fecha, String Valanterior, String Valactual,
            String mensajeOracle, int Cod) throws SQLException, ParseException {
        consultar_id();
        if (ok == true) {
            ok = false;
        }
        while (Cod > 0 && ok == false) {
            try {
                //conn = prob1.conectando();
                insertar = "Insert into log_integracion"
                        + "(ID, ACCION, RESULTADO, MENSAJE, FECHA_HORA, VALOR_ANTERIOR, "
                        + "VALOR_ACTUAL, mensaje_oracle, CODIGO_SOLICITUD)"
                        + " values (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                pstat = ConexionOTM.conectOTMaster.prepareStatement(insertar);
                pstat.setInt(1, GuardarId);
                pstat.setString(2, accion);
                pstat.setString(3, resultado);
                pstat.setString(4, mensaje);
                java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
                pstat.setTimestamp(5, sTimeStamp);
                pstat.setString(6, Valanterior);
                pstat.setString(7, Valactual);
                pstat.setString(8, mensajeOracle);
                pstat.setInt(9, Cod);
                pstat.executeUpdate();
                ok = true;

                pstat.close();

            } catch (Exception e) {
                e.getMessage();
                System.err.println("Error:"+ e);
            }
        }
    }

    //Método que registra en el Log_integracion los errores que se presenten al procesar una solicitud
    public void Log_RegistroError(String accion, String resultado, String mensaje,
            String fecha, String Valanterior, String Valactual, String mensajeOracle, int Cod)
            throws SQLException, ParseException {
        consultar_id();
        try {

            if(mensajeOracle.length()>=1000)
            {
                mensajeOracle = mensajeOracle.substring(0, 999);
            }

            //conn = prob1.conectando();
            insertar = "Insert into log_integracion"
                    + "(ID,ACCION, RESULTADO, MENSAJE, FECHA_HORA, VALOR_ANTERIOR,VALOR_ACTUAL, mensaje_oracle,CODIGO_SOLICITUD)"
                    + " values (?,?,?,?,?,?,?,?,?)";
            pstat = ConexionOTM.conectOTMaster.prepareStatement(insertar);
            pstat.setInt(1, GuardarId);
            pstat.setString(2, accion);
            pstat.setString(3, resultado);
            pstat.setString(4, mensaje);
            java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
            pstat.setTimestamp(5, sTimeStamp);
            pstat.setString(6, Valanterior);
            pstat.setString(7, Valactual);
            pstat.setString(8, mensajeOracle);
            pstat.setInt(9, Cod);
            pstat.executeUpdate();

            pstat.close();

            tools.crearLog("ERR REGISTRADO CON EXITO", "INFO");
            //05/07/2017 -- Se agrega las siguientes lineas para enviar el msj de error al correo
            String cadenaFecha;
            Date fechaActual = new Date();
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            cadenaFecha = formato.format(fechaActual);

            String td, th, tr, table;
            table = "style = ' font-family: arial, sans-serif; border-collapse: collapse; width: 100%;'";
            tr = "style = 'background-color: #dddddd;'";
            th = "style = 'border: 1px solid #dddddd; text-align: left; padding: 8px;'";
            td = "style = 'border: 1px solid #dddddd; text-align: left; padding: 8px;'";

            String msjEmail = "<table "+table+">\n" +
                              "	<tr "+tr+">\n" +
                              "		<th "+th+">ID</th>\n" +
                              "		<th "+th+">Acción</th>\n" +
                              "		<th "+th+">Resultado</th>\n" +
                              "		<th "+th+">Mensaje</th>\n" +
                              "		<th "+th+">Fecha</th>\n" +
                              "		<th "+th+">Valor Anterior</th>\n" +
                              "		<th "+th+">Valor Actual</th>\n" +
                              "		<th "+th+">Mensaje Oracle</th>\n" +
                              "		<th "+th+">Codigo Solicitud</th>\n" +
                              "	</tr>\n" +
                              "	<tr>\n" +
                              "		<td "+td+">"+GuardarId+"</td>\n" +
                              "		<td "+td+">"+accion+"</td>\n" +
                              "		<td "+td+">"+resultado+"</td>\n" +
                              "		<td "+td+">"+mensaje+"</td>\n" +
                              "		<td "+td+">"+cadenaFecha+"</td>\n" +
                              "		<td "+td+">"+Valanterior+"</td>\n" +
                              "		<td "+td+">"+Valactual+"</td>\n" +
                              "		<td "+td+">"+mensajeOracle+"</td>\n" +
                              "		<td "+td+">"+Cod+"</td>\n" +
                              "	</tr>\n" +
                              "</table>";

            String sqlDestinatarios = "select \n" +
                                          "  (select p.valor from parametros_servicio p\n" +
                                          "   where p.id_param = 'CORREO_RECEP') CORREO_RECEP,\n" +
                                          "  (select p.valor from parametros_servicio p\n" +
                                          "    where p.id_param = 'CORREO_RECEP_AUX') CORREO_RECEP_AUX\n" +
                                          "from dual";

            Object[] tmpDestinatarios = new Object[2];
            Tools fc = new Tools();
            tmpDestinatarios = fc.consultar(sqlDestinatarios);
            if(tmpDestinatarios!= null)
            {
                email.enviarMensaje(msjEmail, "Error en el Proceso de log_integracion Codigo Solicitud: "+Cod, tmpDestinatarios[0].toString() +", "+ tmpDestinatarios[1].toString());
            }
            else
            {
                email.enviarMensaje(msjEmail, "Error en el Proceso de log_integracion Codigo Solicitud: "+Cod, null);
            }

        } catch (Exception e) {
            String mensajeEmail = "Error al insertar error en el LOG_INTEGRACIÓN, sentancia SQL: " + insertar;
            email.msjError("Log_RegistroError(...)", e.getMessage(), mensajeEmail);

            tools.crearLog("ERR AL REGISTRAR ERR EN LOG INTEGRACION ERR: "+e, "FATAL");
        }
    }

    //Método que actualiza en el log_integracion todos los errores que se presenten al actualizar con api
    public void ActualizarError(String resultado, String mensaje, String msjoracle, int Cod) throws SQLException, ParseException {
        try {
            //conn = prob1.conectando();
            insertar = "update log_integracion set RESULTADO ='" + resultado + "',MENSAJE='"
                    + mensaje + "',MENSAJE_ORACLE='" + msjoracle + "'WHERE ID=" + Cod;

            pstat = ConexionOTM.conectOTMaster.prepareStatement(insertar);
            pstat.executeUpdate();

            pstat.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }

    //Método que consulta el próximo id que se va a crear  en la tabla  solicitud obras
    public void consultar_id() throws SQLException, ParseException {
        try {
            //conn = prob1.conectando();
            id = "SELECT LOG_SEQ.nextval FROM DUAL";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(id);
            if (RSsolicitud.next()) {
                GuardarId = RSsolicitud.getInt("nextval");
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }


    public void error_en_solicitud( String mensaje , String resultado , String mensaje_oracle , int idRegistro){


        try {
            //conn = prob1.conectando();
            String Sentencia_sql_error = "update from log_integracion set resultado = "+resultado+" ,"
                    + " mensaje = '"+mensaje+"' , mensaje_oracle = '"+mensaje_oracle+"'"
                    + "where id = '"+idRegistro+"'";

            pstat = ConexionOTM.conectOTMaster.prepareStatement(Sentencia_sql_error);
            pstat.executeUpdate();

            pstat.close();

        } catch (Exception e) {
            e.getMessage();
        }
    }
}
