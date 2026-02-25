/*
    *consulta_datos_seguimiento - Actualizado por Cristian Vergara
    -Se actualizo el query ya que la estructura de la tabla cambio.
*/

package Servidesk_OT;

import Conexiones.ConexionOTM;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;

/**
 *
 * @author estudiante.soporte
 */
public class Inserciones {

    Connection c;
    Statement STsolicitud;
    ResultSet RSsolicitud;
    PreparedStatement PreparedSta;
    String AccionFase, Gfase_ant, Gmotivo_asig, Gfecha_anul, Gestado, Gfecha_sol, MotvSol,
            MensajeFinal, mensaje, insertar, DatosSeg;
    String tipo_obs, codigo_obs;
    int ok = 0;
    String oracle;

    ///////Creando los objetos correspondientes a cada una de las clases que se deben invocar///////
    ConexionOTM insertando = new ConexionOTM();
    LogIntegracion log = new LogIntegracion();
    private Tools tools = new Tools();

    //Método para insertar en el solicitud_obras
    public void insertando(int idsol, String acueducto, String tipoqueja, String nomcliente, String desclarga,
            String tipotrabajo, int orden, String nombreusu, String fecha, String fecha_odt, String ofamCodigo,
            String sfamCodigo, String orecCodigo, String resp, String activo, String facturable, String catastro,
            int prioridad, String usucrea, String usugenera, String codcliente, String fase, String nombreEmpresa,
            String descripcionCorta, String modulo, String medioRecepcion, String SolicitudPadre)
            throws SQLException, ParseException {
        if(desclarga == null){
            desclarga = " ";
        }
        desclarga = desclarga.replaceAll("\\<.*?\\>", "");
        desclarga = desclarga.replaceAll("&nbsp;"," ");
        desclarga = desclarga.replaceAll("&aacute;","á");
        desclarga = desclarga.replaceAll("&eacute;","é");
        desclarga = desclarga.replaceAll("&iacute;","í");
        desclarga = desclarga.replaceAll("&oacute;","ó");
        desclarga = desclarga.replaceAll("&uacute;","ú");
        desclarga = desclarga.replaceAll("&ntilde;","ñ");
        desclarga = desclarga.replaceAll("&Ntilde;","Ñ");
        if (desclarga.length() > 3200) {
            desclarga = desclarga.substring(0, 3200);
        }

        //Se agrega codigo para que la descripcion larga no guarde mas de 150 caracteres y no genere error
        if (descripcionCorta.length() > 150) {
            descripcionCorta = descripcionCorta.substring(0, 150);
        }

        try {
            //c = insertando.conectando();
            insertar = "INSERT INTO SOLICITUD_OBRAS (CODIGO, ACD_CODIGO, TPQ_CODIGO, "
                    + "NOMCLI, DESCRIPCION, TPD_CODIGO, OT_CODIGO, USR_NAME, FECHA, "
                    + "FECHA_ODT, OFAM_CODIGO_PROCEDE, SFAM_CODIGO_PROCEDE, OREC_CODIGO_PROCEDE,"
                    + " RESP, ACTIVO, FACTURABLE, CATASTRO, PRIORIDAD, USU_CREA, "
                    + "USU_GENERA_OT, CLI_CODIGO, FASE_CODIGO, OBR_EMPRESA, DESC_CORTA, "
                    + "MOD_CODIGO, MED_RECEP, SOL_PADRE, EST_CODIGO, MOT_CODIGO)"
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, ?, ?)";

            java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
            String estOrigen = String.valueOf(tools.consultarVar("select valor from  parametros_servicio where id_param = 'SEG_ESTADO_INI'"));
            String motOrigen = String.valueOf(tools.consultarVar("select valor from  parametros_servicio where id_param = 'MOT_ASIG'"));
            PreparedSta = ConexionOTM.conectOTMaster.prepareStatement(insertar);
            PreparedSta.setInt(1, idsol);
            PreparedSta.setString(2, acueducto);
            PreparedSta.setString(3, tipoqueja);
            PreparedSta.setString(4, nomcliente);
            PreparedSta.setString(5, desclarga);
            PreparedSta.setString(6, tipotrabajo);
            PreparedSta.setInt(7, orden);
            PreparedSta.setString(8, nombreusu);
            //PreparedSta.setTimestamp(9, sTimeStamp);
            PreparedSta.setTimestamp(9, sTimeStamp);
            PreparedSta.setTimestamp(10, sTimeStamp);
            PreparedSta.setString(11, ofamCodigo);
            PreparedSta.setString(12, sfamCodigo);
            PreparedSta.setString(13, orecCodigo);
            PreparedSta.setString(14, resp);
            PreparedSta.setString(15, activo);
            PreparedSta.setString(16, facturable);
            PreparedSta.setString(17, catastro);
            PreparedSta.setInt(18, prioridad);
            PreparedSta.setString(19, usucrea);
            PreparedSta.setString(20, usugenera);
            PreparedSta.setString(21, codcliente);
            PreparedSta.setString(22, fase);
            PreparedSta.setString(23, nombreEmpresa);
            PreparedSta.setString(24, descripcionCorta);
            PreparedSta.setString(25, modulo);
            PreparedSta.setString(26, medioRecepcion);
            PreparedSta.setString(27, SolicitudPadre);
            PreparedSta.setString(28, estOrigen);
            PreparedSta.setString(29, motOrigen);
            PreparedSta.executeUpdate();

            PreparedSta.close();
            ok = 1;
            tools.crearLog("SOLICUT REGISTRADA EN OT-MG CON EXITO. #"+idsol, "INFO");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            tools.crearLog("ERR AL REGISTRAR SOLCITUD "+idsol+" EN OT-MG ERR: "+e, "FATAL");
            oracle = e.getMessage();
            mensaje = "ERR_INSERTANDO_EN_LA_TABLA_SOLICITUD_OBRAS";
            MensajeFinal = mensaje;
            log.Log_RegistroError("CREACION", "1010", mensaje, "", Integer.toString(idsol),
                    Integer.toString(idsol), oracle, idsol);
            e.getMessage();

        }
    }


    //Método para insertar en la tabla seguimiento_sol
    public void insertar_seguimiento(int codsol, String nomusuario, String Fechaodt, String Fase)
            throws SQLException, ParseException
             {
        try {
            consulta_datos_seguimiento();
            //c = insertando.conectando();
            PreparedSta = ConexionOTM.conectOTMaster.prepareStatement("INSERT INTO SEGUIMIENTO_SOL "
                    + "(SOL_CODIGO,USU_ORIGEN,USU_DESTINO, TIPO_ASIG, FECHA_ASIG,"
                    + " FASE_ANT,FASE_SIG, MOTIVO_ASIG, FECHA_SOL, FECHA_INI, ESTADO, FECHA_ANUL, MOT_CODIGO)"
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)");

            java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
            PreparedSta.setInt(1, codsol);
            PreparedSta.setString(2, nomusuario.toUpperCase());
            PreparedSta.setString(3, nomusuario.toUpperCase());
            PreparedSta.setInt(4, 1);
            PreparedSta.setTimestamp(5, sTimeStamp);
            PreparedSta.setString(6, Gfase_ant);
            PreparedSta.setString(7, Fase);
            PreparedSta.setString(8, Gmotivo_asig);
            PreparedSta.setString(9, Gfecha_sol);
            PreparedSta.setTimestamp(10, sTimeStamp);
            PreparedSta.setString(11, Gestado);
            PreparedSta.setString(12, Gfecha_anul);
            String estOrigen = String.valueOf(tools.consultarVar("select valor from  parametros_servicio where id_param = 'MOT_ASIG'"));
            PreparedSta.setString(13, estOrigen);
            PreparedSta.executeUpdate();
            tools.crearLog("REGISTRO DE SEG DE SOL CON EXITO. #"+codsol, "INFO");
            ok = 1;
            PreparedSta.close();
        } catch (Exception e) {
            oracle = e.getMessage();
            tools.crearLog("ERR AL REGISTRA SEG DE SOL "+codsol+" ERR: "+e, "FATAL");
            ok = -1;
            mensaje = "ERR_INSERTANDO_EN_LA_TABLA_SEGUIMIENTO_SOL:";
            MensajeFinal = mensaje;
            log.Registrar_Log("CREACION", "1011", mensaje, "", Integer.toString(codsol),
                    Integer.toString(codsol), oracle, codsol);

        }
    }

    //Método para insertar en la tabla sol_cambios_estados
    public void insertar_seg_cambio_estado(int codsol, String nomusuario, String Fechaodt, String Fase)
            throws SQLException, ParseException
             {

        String estOrigen = String.valueOf(tools.consultarVar("select valor from  parametros_servicio where id_param = 'SEG_ESTADO_INI'"));
        try {
            consulta_datos_seguimiento();
            //c = insertando.conectando();
            PreparedSta = ConexionOTM.conectOTMaster.prepareStatement("insert into servidesk.sol_cambios_estados "
                    + "(sol_codigo, est_codigo_origen, est_codigo_destino, fecha, fase_codigo, mot_codigo, usu_codigo, descripcion)"
                    + "VALUES(?,?,?,?,?,?,?,?)");
            java.sql.Timestamp sTimeStamp = new java.sql.Timestamp(new java.util.Date().getTime());
            PreparedSta.setInt(1, codsol);
            PreparedSta.setString(2, estOrigen);
            PreparedSta.setString(3, estOrigen);
            PreparedSta.setTimestamp(4, sTimeStamp);
            PreparedSta.setString(5, Fase);
            PreparedSta.setString(6, "CONT");
            PreparedSta.setString(7, nomusuario);
            PreparedSta.setString(8, "Creación de solicitud.");

            PreparedSta.executeUpdate();
            tools.crearLog("REGISTRO DE SEG ESTADO DE SOL CON EXITO. #"+codsol, "INFO");
            ok = 1;
            PreparedSta.close();
        } catch (Exception e) {
            oracle = e.getMessage();
            tools.crearLog("ERR AL REGISTRA SEG ESTADO DE SOL "+codsol+" ERR: "+e, "FATAL");
            ok = -1;
            mensaje = "ERR_INSERTANDO_EN_LA_TABLA_SOL_CAMBIOS_ESTADOS:";
            MensajeFinal = mensaje;
            log.Registrar_Log("CREACION", "1019", mensaje, "", Integer.toString(codsol),
                    Integer.toString(codsol), oracle, codsol);

        }
    }

    public void consulta_datos_seguimiento() throws SQLException{
        try {
            //c = insertando.conectando();
            DatosSeg =  "SELECT \n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'FASE_ANT') FASE_ANT,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTIVO_ASIG') MOTIVO_ASIG,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'FECHA_ANUL') FECHA_ANUL,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'ESTADO') ESTADO,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'FECHA_SOL') FECHA_SOL,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'FECHA_SOL') MOT_SOL\n" +
                        "FROM DUAL";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(DatosSeg);
            if (RSsolicitud.next()) {
                Gfase_ant = RSsolicitud.getString("FASE_ANT");
                Gmotivo_asig = RSsolicitud.getString("MOTIVO_ASIG");
                Gfecha_anul = RSsolicitud.getString("FECHA_ANUL");
                Gestado = RSsolicitud.getString("ESTADO");
                Gfecha_sol = RSsolicitud.getString("FECHA_SOL");
                MotvSol = RSsolicitud.getString("MOT_SOL");
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }

    //Procedimiento para actualizar  los campos resultado y mensaje del log_integracion
    public void Actualizar_Accion_Fase(int idLog) throws SQLException {
        try {
            //c = insertando.conectando();
            AccionFase = "update log_integracion set resultado = '0', mensaje='OK' where ID=" + idLog;
            PreparedSta = ConexionOTM.conectOTMaster.prepareStatement(AccionFase);
            PreparedSta.executeUpdate();
            tools.crearLog("RESULTADO Y MSJ ACTUALIZADO CON EXITO. ID: "+idLog, "INFO");

            PreparedSta.close();

        } catch (Exception e) {
            tools.crearLog("ERR AL ACTUALIZAR RESULTADO Y MSJ ERR: "+e, "FATAL");
         /*   Mail email = new Mail();
            String mensaje = "Error al actualizar resultado de acción, sentancia SQL: " + AccionFase;
            email.msjError("Actualizar_Accion_Fase("+idLog+")", e.getMessage(), mensaje);
            */
            System.err.println(e.getMessage());

        }
    }

    //Método para insertar en la tabla sol_cambios_estados
    public void insertar_subcate_observacion(int codsol, String subcate, String usu_codigo, String tipo_sol)
            throws SQLException, ParseException
    {
        String tipoPermitidas = String.valueOf(tools.consultarVar("select valor from  parametros_servicio where id_param = 'TIPOSOLOBSERV'"));
        if(tipoPermitidas.contains(tipo_sol)){
            try {
                tipo_obs = "";
                codigo_obs = "";
                consulta_datos_observacionesSol(subcate);
                if(tipo_obs.length()>0){
                    //c = insertando.conectando();
                    PreparedSta = ConexionOTM.conectOTMaster.prepareStatement(
                            "insert into servidesk.observaciones_sol (acd_codigo, sol_codigo, tipo_obs, observaciones, fecha, usu_codigo, val_codigo)"
                            + "VALUES('BQ',?,?,?,sysdate,?,?)");

                    PreparedSta.setInt(1, codsol);
                    PreparedSta.setString(2, tipo_obs);
                    PreparedSta.setString(3, subcate);
                    PreparedSta.setString(4, usu_codigo);
                    PreparedSta.setString(5, codigo_obs);

                    PreparedSta.executeUpdate();
                    tools.crearLog("REGISTRO DE SEG observaciones_sol DE SOL CON EXITO. #"+codsol, "INFO");
                    ok = 1;
                    PreparedSta.close();
                }
            } catch (Exception e) {
                oracle = e.getMessage();
                tools.crearLog("ERR AL REGISTRA observaciones_sol DE SOL "+codsol+" ERR: "+e, "FATAL");
                ok = -1;
                mensaje = "ERR_INSERTANDO_EN_LA_TABLA_observaciones_sol:";
                MensajeFinal = mensaje;
                log.Registrar_Log("CREACION", "1020", mensaje, "", Integer.toString(codsol),
                        Integer.toString(codsol), oracle, codsol);

            }
        }
    }

    public void consulta_datos_observacionesSol(String subCate) throws SQLException{
        try {
            //c = insertando.conectando();
            DatosSeg =  "select tipo_obs, codigo from servidesk.tipo_observaciones_val_sol where descripcion = '"+subCate+"' and activo = 'S' ";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(DatosSeg);
            if (RSsolicitud.next()) {
                tipo_obs = RSsolicitud.getString("TIPO_OBS");
                codigo_obs = RSsolicitud.getString("CODIGO");
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }
}
