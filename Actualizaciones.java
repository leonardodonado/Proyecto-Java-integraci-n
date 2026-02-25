
/*
    *consultarUsuarioPass - Actualizao por Cristian Vergara
    -Se realizo el cambio del query ya que la estructura de la tabla cambio
     y se realizo la desencriptacion de la contraseña.
    *consultarUrl - Actualizado por Cristian Vergara
    -Se realizo el cambio del query ya que la estructura de la tabla cambio.
*/
package Servidesk_OT;

import Conexiones.ConexionOTM;
import Conexiones.ConexionSDesk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;

import java.security.MessageDigest;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.conn.ssl.NoopHostnameVerifier;

import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.impl.client.HttpClients;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.OutputStream;
import java.io.InputStream;
import javax.net.ssl.*;
import java.security.cert.X509Certificate;


/**
 * @author estudiante.soporte
 */
public class Actualizaciones {

    private Connection conexion;
    String passUsu, keyTechnician, guardarCompl, guardarSev, guardarPrio, guardarGaran, nombreCampoMSP = "";
    Statement st;
    ResultSet rs;
    String consEliminar, eliminarTiempos, campoGarantia, forDomain;
    int horas, minutos, idMaximo;
    String[] horaMinutos;
    boolean ko;
    Double tiempo, minutosDecimal;
    String fechaEjecucion, sql, consUrl, gUrl, fecha, horas1, minutos1;
    PreparedStatement ps;
    PreparedStatement pst;
    java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
    LogIntegracion logInt = new LogIntegracion();
    int request, anio, mes, dia;//, consecutivo;
    ConexionSDesk conexionSDesk = new ConexionSDesk();
    PreparedStatement pstat;
    String[] tf;
    Double h1;

    private Tools tools = new Tools();

    //Consulta url de la api
    public void consultarUrl() throws SQLException {
        try {
            //conexion = prob1.conectando();
            consUrl = "SELECT VALOR URL_SDESK FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'URL_SDESK'";
            st = ConexionOTM.conectOTMaster.createStatement();
            rs = st.executeQuery(consUrl);
            if (rs.next()) {
                gUrl = rs.getString("URL_SDESK");
            }

            st.close();
            rs.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }

    //método que llama la api para actualizar severidad, complejidad, prioridad y empresa
    public boolean severComplPrioEmp(String WorkorderId, String keyTechnician,
                                     String account, String site, String Requester, String Campo, String ValorCampo)
            throws SQLException, ParseException, MalformedURLException, IOException {
        ko = false;
        campoGarantia = ValorCampo;

        //Evalua el tipo de campo ingresado por el usuario
        switch (Campo) {
            case "CMPS":
                nombreCampoMSP = guardarCompl;
                break;
            case "CRTC":
                nombreCampoMSP = guardarSev;
                break;
            case "PRIO":
                nombreCampoMSP = guardarPrio.toLowerCase();
                break;
            case "GARA":
                nombreCampoMSP = guardarGaran;
                Actualizar_Garantia(WorkorderId);
                break;
            default:
                nombreCampoMSP = "";
                return true;
        }

        if (!nombreCampoMSP.equalsIgnoreCase("Aplica Garantia")) {

            consultarUrl();
            String atributos = "\"request\" : {";

            //Inicio se condiciona para agregar la levedad cuando se modifica la prioridad
            if (nombreCampoMSP.equals("priority")) {
                atributos += "\"level\" : {\"name\": \"" + ValorCampo + "\"}, \n";
            } else {//Fin
                if (nombreCampoMSP.equals("udf_pick_20413")) {
                    atributos += "\"udf_fields\" : {\"udf_pick_20413\": \"" + ValorCampo + "\"}, \n";
                } else {
                    if (nombreCampoMSP.equals("udf_pick_20401")) {
                        atributos += "\"udf_fields\" : {\"udf_pick_20401\": \"" + ValorCampo + "\"}, \n";
                        /*atributos += "\"udf_pick_20401\" : \""+ValorCampo+"\"}, \n";*/
                    } else {
                        atributos += "\"" + nombreCampoMSP + "\": {\"name\": \"" + ValorCampo + "\"}, \n";
                    }
                }
            }//Fin
            atributos += "\"requester\" : {\"name\": \"" + Requester + "\"}, \n";
            atributos += "\"site\": { \"name\": \"" + site + "\" }, \n";
            atributos += "\"account\": { \"name\": \"" + account + "\" } \n";
            atributos += " } ";

            return httpclientPut(gUrl, keyTechnician, WorkorderId, atributos);
        } else {
            ko = true;
            return false;
        }
    }

    public void ActualizarServiceCategories(int codigo, String tipoObs, String valCodigo) {
        String tpq = "", sql1 = "", sql2 = "", sql3Up = "";
        try {
            //Busqueda del tipo de solicitud.
            sql1 = "select tpq_codigo from solicitud_obras where codigo = " + codigo;

            st = ConexionOTM.conectOTMaster.createStatement();
            rs = st.executeQuery(sql1);
            if (rs.next()) {
                tpq = rs.getString(1);
                tools.crearLog("BUSQ TIPO SOLICITUD EXITOSA.", "INFO");

                rs.close();
                st.close();

                sql2 = "SELECT TS.SERVICEDEFINITIONID FROM DF_TIPO_OBS_SERVICEDF DF\n" +
                        "INNER JOIN TIPO_OBS_SERVICEDEFINITION TS ON TS.TIPO_OBS = DF.TIPO_OBS\n" +
                        "WHERE DF.tipo_solicitud = " + tpq + "\n" +
                        "AND DF.TIPO_OBS = '" + tipoObs + "'\n" +
                        "AND CODIGO_OBS = '" + valCodigo + "'";

                st = ConexionOTM.conectOTMaster.createStatement();
                rs = st.executeQuery(sql2);

                if (rs.next()) {
                    Actualizar_ServiceCategoriesUpdateDirect(rs.getInt(1), codigo);
                    tools.crearLog("BUSQ PARA DF PARA  EXITOSA.", "INFO");
                }

                rs.close();
                st.close();

            }
        } catch (SQLException e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE USU Y PASS PARAMETRIZADO PARA SESION EN API ERR: " + e, "FATAL");
            Mail mail = new Mail();
            mail.msjError("consultarUsuarioPass()", e.getMessage(), sql2);

        }
    }

    public void Actualizar_ServiceCategoriesUpdateDirect(int serviceid, int codigoSol) throws SQLException {
        try {
            conexion = conexionSDesk.conectar();
            sql = "update workorder set serviceid = " + serviceid + " where workorderid = " + codigoSol;
            pstat = conexion.prepareStatement(sql);
            pstat.executeUpdate();
        } catch (SQLException | ParseException ex) {
            ex.getMessage();

        } finally {
            conexion.close();
        }
    }

    public void Actualizar_Garantia(String workorderid) throws SQLException {
        try {
            conexion = conexionSDesk.conectar();
            //sql = "update workorder_fields r set UDF_CHAR20 = '" + campoGarantia + "' where  r.workorderid =" + workorderid;
            sql = "update Request_Additional_Fields_2 r set UDF_PICK8 = '" + campoGarantia + "' where  r.workorderid =" + workorderid;
            pstat = conexion.prepareStatement(sql);
            pstat.executeUpdate();
        } catch (SQLException | ParseException ex) {
            ex.getMessage();

        } finally {
            conexion.close();
        }
    }


    public boolean API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(String WorkorderId,
                                                                    String keyTechnician, String account, String site, String Requester,
                                                                    Map<String, String> map) throws MalformedURLException, IOException, SQLException {

        //Consultanto url de la API
        String atributos = "\"request\" : { \n";
        if (map.containsKey("item1")) {
            atributos += "\"" + map.get("item1") + "\": { \"" + map.get("item11") + "\": \"" + map.get("valor1") + "\"}, \n";
        }
        if (map.containsKey("item2")) {
            atributos += "\"" + map.get("item2") + "\": { \"" + map.get("item22") + "\": \"" + map.get("valor2") + "\"}, \n";
        }
        atributos += "\"requester\" : {\"name\": \"" + Requester + "\"}, \n";
        atributos += "\"site\": { \"name\": \"" + site + "\" }, \n";
        atributos += "\"account\": { \"name\": \"" + account + "\" }, \n";
        if (map.containsKey("valor1")) {
            atributos += "\"resolution\": { \"content\": \"" + map.get("valor1") + "\" } \n";
        }
        atributos += " } ";

        consultarUrl();
        return httpclientPut(gUrl, keyTechnician, WorkorderId, atributos);
    }

    //Método que invoca API para actualizar categoria y subcategoria
    public boolean apiCategoriaSubcategoria(String WorkorderId,
                                            String keyTechnician, String account, String site, String Requester,
                                            String campo, String valorCampo, String campo1, String valorCampo1) throws MalformedURLException, IOException, SQLException {

        //Consultanto url de la API
        String atributos = "\"request\" : {";
        atributos += "'" + campo + "': '" + valorCampo + "', \n";
        atributos += "'" + campo1 + "': { '" + campo1 + "': +'" + valorCampo1 + "'}, \n";
        atributos += "\"requester\" : {\"name\": \"" + Requester + "\"}, \n";
        atributos += "\"site\": { \"name\": \"" + site + "\" }, \n";
        atributos += "\"account\": { \"name\": \"" + account + "\" } \n";
        atributos += " } ";
        consultarUrl();
        return httpclientPut(gUrl, keyTechnician, WorkorderId, atributos);
    }

    /// ////fin apiCategoriaSubcategoria///////

    public boolean ActualizarResolucionAPI(String idsol, String keyTechnician,
                                           String account, String site, String Requester, String Resolucion)
            throws MalformedURLException, IOException, SQLException {
        //Consultanto url de la API
        consultarUrl();
        String atributos = "\"request\": {";
        //atributos += "\"resolution\": { \"content\": \""+Resolucion.toLowerCase().replace("script", "codigo").replaceAll("[\n\r]", " ")+"\"}, \n";
        atributos += "\"resolution\": { \"content\": \"" + Resolucion.toLowerCase().replace("script", "codigo").replaceAll("[\n\r!#$%&/()=?'¡¿*+{};,:]", " ") + "\"}, \n";
        atributos += "\"status\": { \"name\": \"Closed\"} \n";
        atributos += " } ";

        return httpclientPut(gUrl, keyTechnician, idsol, atributos);
    }

    public boolean CloseRequestAPI(String cod, String keyTechnician,
                                   String Observacion, String nombreCuenta,
                                   String sitio, String solicitante, String account, String site)
            throws UnsupportedEncodingException,
            IOException, SQLException {

        //Consultanto url de la API
        consultarUrl();

        //Consultanto url de la API
        String atributos = "\"request\" : {";
        atributos += "\"status\": { \"name\": \"Closed\"}, \n";
        atributos += "\"site\": { \"name\": \"" + site + "\" }, \n";
        atributos += "\"account\": { \"name\": \"" + account + "\" } \n";
        atributos += " } ";
        consultarUrl();

        return httpclientPut(gUrl, keyTechnician, cod, atributos);
    }

    public double redondear(double numero, int decimales) {
        return Math.round(numero * Math.pow(10, decimales)) / Math.pow(10, decimales);
    }


    public void ActualizarAPI_TiempoFact_(int idsol, String valor_campo)
            throws SQLException, ParseException {

        ProcedimientosAPI api = new ProcedimientosAPI();
        ConexionSDesk conexMysql = new ConexionSDesk();
        Connection connectionMysql = conexMysql.conectar();
        try {

            //Obteniendo máximo chargeid de workordertocharge
            String maximo = "select max(chargeid) maximo from "
                    + "workordertocharge where workorderid = " + idsol;

            pst = connectionMysql.prepareStatement(maximo);

            ResultSet rsMaximo = pst.executeQuery();

            if (rsMaximo.next()) {
                idMaximo = rsMaximo.getInt("maximo");
            } else {
                throw new SQLException();
            }

            //conexion = conexion.conectar();
            sql = "update chargestable r set description = '" + valor_campo
                    + "' where  r.chargeid =" + idMaximo
                    + " and extract(year from to_timestamp(ts_endtime/1000))::text ||"
                    + " extract(month from to_timestamp(ts_endtime/1000)) "
                    + "= (extract(year from now()))::text || extract(month from now())";

            ps = connectionMysql.prepareStatement(sql);
            ps.executeUpdate();
            api.ConfirmarTiempoFact = true;

        } catch (Exception e) {
            e.getMessage();

        } finally {
            connectionMysql.close();
        }
    }

    // 5. se cambio el nombre de la tabla ya que la otra no existia  15-09-2016
    public void consultarUsuarioPass() {
        try {
            passUsu = "SELECT \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'KEYTECHNICIAN') KEYTECHNICIAN, \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'COMPLEJIDAD') COMPLEJIDAD, \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'PRIORIDAD') PRIORIDAD,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'SEVERIDAD') SEVERIDAD, \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'GARANTIA') GARANTIA\n" +
                    "FROM DUAL";

            st = ConexionOTM.conectOTMaster.createStatement();
            rs = st.executeQuery(passUsu);
            if (rs.next()) {
                keyTechnician = rs.getString("KEYTECHNICIAN");
                guardarCompl = rs.getString("COMPLEJIDAD");
                guardarSev = rs.getString("SEVERIDAD");
                guardarPrio = rs.getString("PRIORIDAD");
                guardarGaran = rs.getString("GARANTIA");
                tools.crearLog("BUSQ USU Y PASS PARAMETRIZADO PARA SESION EN API EXITOSA.", "INFO");
            }
        } catch (SQLException ex) {
            Logger.getLogger(Actualizaciones.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                st.close();
                rs.close();
            } catch (SQLException ex) {
                Logger.getLogger(Actualizaciones.class.getName()).log(Level.SEVERE, null, ex);
            }
        }


    }

    public void EliminarTiempoSolicitudes(String workOrderID,
                                          String TipoMovimiento, String FechaMovimiento) throws SQLException {

        int codigosol = Integer.parseInt(workOrderID);
        Timestamp ts = Timestamp.valueOf(FechaMovimiento);
        Calendar cal = GregorianCalendar.getInstance();
        cal.setTimeInMillis(ts.getTime());

        dia = cal.get(Calendar.DAY_OF_MONTH);
        mes = cal.get(Calendar.MONTH) + 1;
        anio = cal.get(Calendar.YEAR);

        try {
            ConexionSDesk prob = new ConexionSDesk();
            conexion = prob.conectar();

            //Obteniendo máximo chargeid de workordertocharge
            String maximo = "select max(chargeid) maximo from "
                    + "workordertocharge where workorderid = " + codigosol;

            pst = conexion.prepareStatement(maximo);

            ResultSet rsMaximo = pst.executeQuery();

            if (rsMaximo.next()) {
                idMaximo = rsMaximo.getInt("maximo");
            } else {
                throw new SQLException();
            }
            //**************************//
            //Nombre inicial de la tabla en PostgreSQL: ChargesTable
            consEliminar = "select chargeid, "
                    //Extrayendo anio del campo executedtime y convirtiendolo a texto
                    + "extract(year from to_timestamp(ts_endtime/1000)) Fecha "
                    + "from chargestable where chargeid = "
                    + idMaximo + " order by ts_endtime desc";
            st = conexion.createStatement();
            rs = st.executeQuery(consEliminar);
            if (rs.next()) {
                request = rs.getInt("chargeid");
                fecha = rs.getString("Fecha");
                if (TipoMovimiento == null && request > 0) {
                    //Nombre inicial de la tabla en PostgreSQL: ChargesTable
                    eliminarTiempos = "delete from chargestable where " +
                            "extract(year from to_timestamp(ts_endtime/1000)) = " + anio +
                            " and extract(month from to_timestamp(ts_endtime/1000)) = " + mes +
                            " and chargeid =" + idMaximo;
                    Statement statement = conexion.createStatement();
                    int eliminado = statement.executeUpdate(eliminarTiempos);
                }
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();

        } finally {
            conexion.close();
        }
    }

    private void Consultar_URL() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public static String Desencriptar(String textoEncriptado) throws Exception {

        String secretKey = "qualityinfosolutions"; //llave para desenciptar datos
        String base64EncryptedString = "";

        try {
            byte[] message = Base64.decodeBase64(textoEncriptado.getBytes("utf-8"));
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digestOfPassword = md.digest(secretKey.getBytes("utf-8"));
            byte[] keyBytes = Arrays.copyOf(digestOfPassword, 24);
            SecretKey key = new SecretKeySpec(keyBytes, "DESede");

            Cipher decipher = Cipher.getInstance("DESede");
            decipher.init(Cipher.DECRYPT_MODE, key);

            byte[] plainText = decipher.doFinal(message);

            base64EncryptedString = new String(plainText, "UTF-8");

        } catch (Exception ex) {
            System.out.println(ex);
        }
        return base64EncryptedString;
    }

    public void updateCentroCosto(String tipo_Queja, String tipo_Trabajo, String empresa, int idSol) throws SQLException, ParseException {
        ConexionOTM prob1 = new ConexionOTM();
        LogIntegracion log = new LogIntegracion();
        Statement statement;
        ResultSet res;


        //--1. Se identifica la linea de negocio
        String linea_negocio = consulLineaNegocio();
        //--2. Se identifica el codigo del auxiliar queja_dano_costos_empresa q, se debe
        //tener en cuenta el tipo de queja y tipo de trabajo. Utilizar el siguiente metodo
        String codigo_aux = consul_Area_servicio(tipo_Queja, tipo_Trabajo, empresa, idSol);

        //--3. Actualizar los campos val1 y val2 en la tabla solicitud_obras
        //con la información que viene del punto 1 y 2.
        if ((linea_negocio != null) && (codigo_aux != null)) {
            try {
                //conexion = prob1.conectando();
                String sql = "update solicitud_obras r\n" +
                        " set r.val1= '" + linea_negocio + "' , \n" + //--Se actualiza lo que tenga la variable del punto 1, este campo contiene la información de la linea de negocio
                        "     r.val2= '" + codigo_aux + "'\n" +//--Se actualiza lo que tenga la variable del punto 2,este campo contiene la información del area/servicio
                        "where codigo = " + idSol;
                statement = ConexionOTM.conectOTMaster.createStatement();
                statement.executeUpdate(sql);
                tools.crearLog("ACTUALIZACION DE CENTRO DE COSTO SOL #" + idSol, "INFO");

                statement.close();

            } catch (SQLException e) {
                e.getMessage();
                tools.crearLog("ERR AL ACTALIZAR CENTRO DE COSTO SOL " + idSol + " ERR: " + e, "FATAL");
                log.Log_RegistroError("CREACION", "1042", "ERR_ACTUALIZANDO_VAl1_y_VAL2", "", "",
                        "", "Error al actualizar los centros de costo en solicitud_obras campos VAl1 y Val2 ERR_JVSQL: " + e, idSol);
            }

        }


    }

    public String consul_Area_servicio(String tipo_Queja, String tipo_Trabajo, String empresa, int idSol) throws SQLException {
        String sql_helpdesk = "";
        try {
            //ConexionOTM prob1 = new ConexionOTM();
            Statement statement;
            ResultSet res;
            //conexion = prob1.conectando();

            //--Se identifica el codigo del auxiliar queja_dano_costos_empresa q, se debe
            //tener en cuenta el tipo de queja y tipo de trabajo. Utilizar el siguiente query
            String codigo_aux = null;

            sql_helpdesk = "select codigo_aux\n" +
                    "  from queja_dano_costos_empresa q\n" +
                    " where q.tpq_codigo = " + tipo_Queja + " \n" +//--Tipo Queja -> Requerimiento ->(Parametro Entrada)
                    "   and q.tpd_codigo = '" + tipo_Trabajo + "' \n" +//--Tipo Trabajo -> AMK --Requerimiento ->(Parametro Entrada)
                    "   and q.obr_empresa = '" + empresa + "' \n" +//--Empresa -> AMA ->(Parametro Entrada)
                    "   and q.estado = 1 "; //--Estado
            statement = ConexionOTM.conectOTMaster.createStatement();
            res = statement.executeQuery(sql_helpdesk);
            if (res.next()) {
                codigo_aux = res.getString("codigo_aux");
                tools.crearLog("BUSQ AREA DE SERVICIO (CENTRO DE COSTO.) RESULT: " + codigo_aux, "INFO");
            }

            if (codigo_aux == null) {
                tools.crearLog("AREA DE SERVICIO (CENTRO DE COSTO.) NO ENCONTRADO", "WARNING");
                Mail m = new Mail();

                m.enviarMensaje("No se encontro Centro Costos definido Para Solicitud " + idSol + "<br/>" +
                                "<h2>Sentencia SQL: </h2> <br/><br/> " + sql_helpdesk,
                        "No se encontro Centro Costos", consul_Notificacion_centroCosto());
            }

            statement.close();
            res.close();

            return codigo_aux;
        } catch (Exception e) {
            tools.crearLog("ERR EN BUSQ DE SERVICIO (CENTRO DE COSTO.) ERR: " + e, "FATAL");
            return null;
        } finally {

        }

    }

    public String consul_Notificacion_centroCosto() throws SQLException {
        String sql = "";
        try {
            ConexionOTM prob1 = new ConexionOTM();
            Statement statement;
            ResultSet res;

            //--Se identifica el codigo del auxiliar queja_dano_costos_empresa q, se debe
            //tener en cuenta el tipo de queja y tipo de trabajo. Utilizar el siguiente query
            String item = null;

            sql = "select p1.valor from PARAMETROS_SERVICIO p1\n" +
                    "where p1.id_param = 'NOTI_TEC_CENT_COST'";
            statement = ConexionOTM.conectOTMaster.createStatement();
            res = statement.executeQuery(sql);
            if (res.next()) {
                item = res.getString("valor");
            }

            statement.close();
            res.close();

            return item;
        } catch (Exception e) {

            return null;
        }

    }

    public String consulLineaNegocio() throws SQLException {
        try {
            //ConexionOTM prob1 = new ConexionOTM();
            Statement statement;
            ResultSet res;
            //conexion = prob1.conectando();

            //--1. Se identifica la linea de negocio en la tabla param_helpdesk
            String linea_negocio = null;

            String sql_helpdesk = "select p.linea_negocio\n" +
                    "from param_helpdesk p";
            statement = ConexionOTM.conectOTMaster.createStatement();
            res = statement.executeQuery(sql_helpdesk);
            if (res.next()) {
                linea_negocio = res.getString("linea_negocio");
                tools.crearLog("BUSQ DE LIENA DE NEGOCIO CON EXITO RESULT-" + linea_negocio, "INFO");
            }

            statement.close();
            res.close();

            return linea_negocio;
        } catch (Exception e) {
            tools.crearLog("ERR AL CONSULTAR LINEA DE NEGOCIO ERR: " + e, "FATAL");
            return null;
        }
    }

    public boolean httpclientPut(String uri, String keyTechnician, String solCodigo, String atributos) throws MalformedURLException, UnsupportedEncodingException, IOException {
        /*String apiUrl = uri + "/api/v3/requests/" + solCodigo;
        String jsonInputString = "input_data=" + URLEncoder.encode("{" + atributos + "}", StandardCharsets.UTF_8.name());

        System.out.println(atributos);

        try {
            // Create URL object
            URL url = new URL(apiUrl);

            // Open connection
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Set request method to PUT
            connection.setRequestMethod("PUT");

            // Set headers

            //Map<String, String> connection = new HashMap<>();
            connection.setRequestProperty("Accept", "application/vnd.manageengine.sdp.v3+json");
            connection.setRequestProperty("Authorization", keyTechnician);
            connection.setRequestProperty("TECHNICIAN_KEY", keyTechnician);
            connection.setRequestProperty("format", "json");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            System.out.println(url.toString());


            // Enable input and output streams
            connection.setDoOutput(true);

            // Write JSON data to output stream
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Read response
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                System.out.println("Response Body: " + response.toString());
            }

            // Disconnect
            connection.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;*/

        try {
            System.out.println(">>> Iniciando solicitud PUT a API");

            // 1. Desactivar verificación SSL
            System.out.println(">>> Desactivando verificación de certificados SSL...");
            disableSSLVerification();

            // 2. Preparar URL y conexión
            String urlStr = uri + "/api/v3/requests/" + solCodigo;
            System.out.println(">>> Conectando a: " + urlStr);
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            // 3. Configurar cabeceras y método
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("authtoken", keyTechnician);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);

            System.out.println(">>> Configuración de cabeceras completada.");

            // 4. Preparar datos (input_data JSON como string)
            String inputDataJson = "{" + atributos + "}";

            String urlEncodedData = "input_data=" + java.net.URLEncoder.encode(inputDataJson, "UTF-8");

            System.out.println(">>> Datos preparados para envío:");
            System.out.println(urlEncodedData);

            // 5. Enviar datos al servidor
            try (OutputStream os = conn.getOutputStream()) {
                os.write(urlEncodedData.getBytes());
                os.flush();
            }

            System.out.println(">>> Datos enviados correctamente.");

            // 6. Obtener código de respuesta
            int responseCode = conn.getResponseCode();
            System.out.println(">>> Código de respuesta HTTP: " + responseCode);

            // 7. Leer respuesta del servidor
            InputStream is = (responseCode < HttpURLConnection.HTTP_BAD_REQUEST)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            BufferedReader in = new BufferedReader(new InputStreamReader(is));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            // 8. Mostrar respuesta completa
            System.out.println(">>> Respuesta del servidor:");
            System.out.println(response.toString());

        } catch (Exception e) {
            System.out.println(">>> Error durante el proceso:");
            e.printStackTrace();
        }

        return true;

    }

    // Método para desactivar la verificación de SSL (no recomendado para producción)
    private static void disableSSLVerification() throws Exception {
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }

                    public void checkClientTrusted(X509Certificate[] certs, String authType) {
                    }

                    public void checkServerTrusted(X509Certificate[] certs, String authType) {
                    }
                }
        };

        SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        // Desactiva verificación de nombre del host
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
    }

    private boolean httpClientApi(String url, Map<String, Object> params, String atributos) {
        try {
            StringBuilder postData = new StringBuilder();
            for (Map.Entry<String, Object> param : params.entrySet()) {
                if (postData.length() != 0) postData.append('&');
                postData.append(param.getKey());
                postData.append('=');
                postData.append(String.valueOf(param.getValue()));
            }
            String path = url + "?" + postData.toString();

            HttpClient httpClient = HttpClients.custom().setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build()).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE).build();

            HttpPut httpPut = new HttpPut(path);

            int code = httpClient.execute(httpPut).getStatusLine().getStatusCode();

            if (code == 200) {
                return true;
            } else {
                Mail mail = new Mail();
                tools.crearLog("PROCESO DE API" + code, "WARNING");
                mail.msjError("PROCESO DE API", atributos + "\n \n \n \n" + code, "API");
                return false;
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
            Mail mail = new Mail();
            tools.crearLog("PROCESO DE API" + e.getMessage(), "FATAL");
            mail.msjError("PROCESO DE API", e.getMessage(), "API");
            return false;
        } catch (Exception e) {
            Mail mail = new Mail();
            tools.crearLog("PROCESO DE API" + e.getMessage(), "FATAL");
            mail.msjError("PROCESO DE API", e.getMessage(), "API");
            return false;
        }
    }
}
