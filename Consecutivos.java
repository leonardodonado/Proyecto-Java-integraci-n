/*
    *Consultar_Acueducto_TipoCons - Actualizado por Cristian Vergara.
    -Se realizo el cambio del query ya que la estructura de la tabla cambio.
    consultando_cat_pri_resp_fact_act - Actualizado por Cristian Vergara.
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

/**
 *
 * @author estudiante.soporte
 */
public class Consecutivos {

    String Subcatagoria,mensaje, MensajeFinal, ConsDatos, sql, Gcatastro, Gfact, Gresp,
            Gactivo, msp, Acue_TipoCons, OT, validarcod;
    Boolean Solicitud;
    Connection conexion;
    Statement Stados;
    ResultSet tempo;
    int MaxSol, MaxSolicitud, GuardarValidacion = 0, i, k, Gprio;
    String GuardarAcueducto, GuardarTipo_Consec;
    int[] Listado, ListadoSol; //Obtener_Lista
    PreparedStatement ps;
    int resultado;
    String GuardarValidaciones, men;
    boolean existe;

    ///////Creando los objetos correspondientes a cada una de las clases que se deben invocar//////
    LogIntegracion log = new LogIntegracion();
    Mail mail = new Mail();
    TipoSolicitud tiposol = new TipoSolicitud();
    ConsultarSolicitudMSP CS = new ConsultarSolicitudMSP();
    Inserciones in = new Inserciones();
    ConexionOTM prob1 = new ConexionOTM();
    ConexionSDesk prob = new ConexionSDesk();
    private Tools tools = new Tools();

    ///////Método para consultar el acueducto y el tipo de consecutivo///////
    public void Consultar_Acueducto_TipoCons() throws SQLException {
        try {
            //conexion = prob1.conectando();
            Acue_TipoCons = "SELECT \n" +
                            "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'ACD_CODIGO') ACD_CODIGO, \n" +
                            "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'TIPO_CONS') TIPO_CONS\n" +
                            "FROM DUAL";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(Acue_TipoCons);
            if (tempo.next()) {
                GuardarAcueducto = tempo.getString("ACD_CODIGO");
                GuardarTipo_Consec = tempo.getString("TIPO_CONS");

                tools.crearLog("BUSQ DE TIPO DE CONSECUTIVO PARAMETRIZADOS.", "INFO");
            }
        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERROR AL BUSCAR TIPO DE CONSECUTIVO PARAMETRIZADOS. ERR: "+e, "FATAL");
        }
    }

    //////Consultando el maximo consecutivo de serviamerika//////
    public void ConsecutivoSDW() throws SQLException {
        try {
            conexion = prob.conectar();
            msp = "SELECT MAX(WORKORDERID) maximo FROM WORKORDER"; // FROM WORKORDER_THREADED
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(msp);
            if (tempo.next()) {
                MaxSol = tempo.getInt("maximo");
                tools.crearLog("BUSQ DE CONSECUTIVO EN SERVIAMIKA #" + MaxSol, "INFO");
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();
            tools.crearLog("ERROR BUSQ DE CONSECUTIVO EN SERVIAMERIKA ERR: "+e , "FATAL");

        } finally {
            conexion.close();
        }
    }

    /////////Método que consulta el consecutivo máximo en OT manager/////////
    public void ConsecutivoOT(String Acd_Codigo, String TipoCons) throws SQLException {
        try {
            //conexion = prob1.conectando();
            OT = "SELECT MAX(CONSECUTIVO) FROM SRVCONSECUTIVOS WHERE ACD_CODIGO='"
                    + Acd_Codigo + "' AND TIPOCONSEC='" + TipoCons + "'";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(OT);
            if (tempo.next()) {
                MaxSolicitud = tempo.getInt("MAX(CONSECUTIVO)");

                tools.crearLog("BUSQ DE CONSECUTIVO EN OT-MG #"+MaxSolicitud, "INFO");
            }
            Stados.close();
            tempo.close();
        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERROR BUSQ DE CONSECUTIVO EN OT-MG ERR:" +e, "FATAL");
        }
    }

    /*Método que obtiene un listado de las solicitudes que se han creado
     en sdesk y que aún no se han replicado en ot manager, valida si la solicitud
     se debe crear en ot y posteriormente consulta la información  para una solicitud
     que se deba crear, una vez hechas todas las validaciones inserta los datos
     de la solicitud en las tablas solicitud_obras y seguimiento sol.*/
    public void Obtener_Lista() throws SQLException, ParseException, Exception {
        if (MaxSol > 0 && MaxSolicitud > 0) {
            //Si hay diferencia, se saca el listado de solicitudes
            int diferencia = MaxSol - MaxSolicitud;
            tools.crearLog("CANT DE DIFERENCIAS EN CONSECUTIVOS #"+diferencia, "INFO");
            if (diferencia > 0) {
                ListadoSol = new int[(diferencia)];
                ListadoSol = ListadoSolicitudes(MaxSol, MaxSolicitud);
                //Se recorre la lista para obtener los codigos de solicitudes
                for (i = 0; i < ListadoSol.length; i++) {
                    /*Antes de consultar la información, se valida si el código
                    de solicitud si es válido o es un código de control del MSP*/
                    Solicitud = ValidarCodigoSolcitudMSP(ListadoSol[i]);
                    if (Solicitud == true) {
                        CS.consultando_SolServiamerika(ListadoSol[i]);
                        if (CS.cons_ok == true) {
                            if (CS.Gclienteot == null) {
                            } else {
                                if (CS.guardar_tipoOT.equalsIgnoreCase("S") && CS.activo.equalsIgnoreCase("S")) {

                                    log.Registrar_Log("CREACION", "", "", "", Integer.toString(ListadoSol[i]),Integer.toString(ListadoSol[i]), "", ListadoSol[i]);
                                    tiposol.Consultar_tipo_Mysql(ListadoSol[i]);
                                    consultando_cat_pri_resp_fact_act();
                                    String subcategoriaObservacion = CS.categoria;
                                    Subcatagoria = CS.Gsubcat.substring(0,2);
                                     if (Subcatagoria.equals("TI")) {

                                         Subcatagoria="TI00";
                                        }else{
                                            Subcatagoria =CS.Gsubcat.toUpperCase().trim();
                                        }

                                    in.insertando(ListadoSol[i], GuardarAcueducto, tiposol.tpqcodigo, CS.nomsolicitante,
                                            CS.descripcionlarga, tiposol.tipoDano, ListadoSol[i], CS.Gtecmsp.toUpperCase(),
                                            "", "", CS.Gofam_codigo.toUpperCase(), CS.Gsfam_codigo.toUpperCase(),
                                            CS.Gomat_codigo.toUpperCase(), Gresp, Gactivo, Gfact, Gcatastro, Gprio,
                                            //Se modificó nomtecnico en parámetros 19 y 20 por Gtecmsp
                                            CS.Gtecmsp.toUpperCase(), CS.Gtecmsp.toUpperCase(), CS.Gclienteot,
                                            //Concatenamos a la descripcion corta el texto de la categoria 22/07/2015
                                            tiposol.OTMFase, CS.Gidempresa, CS.asunto.toUpperCase() + "-" +CS.Gsubcat.toUpperCase(),
                                            Subcatagoria.toUpperCase(),CS.Gmedio.toUpperCase(), CS.solpadre);
                                    //Insertando en seguimiento sol
                                    if (in.ok == 1) {
                                        in.insertar_seguimiento(ListadoSol[i], CS.guardarTecOt, "", tiposol.OTMFase);
                                        in.insertar_seg_cambio_estado(ListadoSol[i], CS.guardarTecOt, "", tiposol.OTMFase);
                                        in.Actualizar_Accion_Fase(log.GuardarId);
                                        Actualizar_Consecutivos(ListadoSol[i], GuardarTipo_Consec, GuardarAcueducto);
                                        Actualizaciones ac =  new Actualizaciones();
                                        ac.updateCentroCosto(tiposol.tpqcodigo, tiposol.tipoDano, CS.Gidempresa, ListadoSol[i]);
                                        in.insertar_subcate_observacion(ListadoSol[i],  subcategoriaObservacion, CS.guardarTecOt, tiposol.tpqcodigo);
                                    } else {
                                        break;
                                    }

                                }
                            }
                        } else {
                        }
                    } else {
                        log.Registrar_Log("CREACION", "1004", "ERR_VALIDANDO_SOLICITUD", "",
                                Integer.toString(ListadoSol[i]), Integer.toString(ListadoSol[i]),
                                "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", ListadoSol[i]);
                    }
                }//Fin del for
            } else {
                if ((diferencia) < 0) {
                    mensaje = "El consecutivo de OT manager "
                            + "es mayor que el consecutivo de serviamerika. \n"
                            + "Cons OT manager=" + MaxSolicitud + " <br/> "
                            + "Cons actual de Serviamerika=" + MaxSol;
                    tools.crearLog("EL CONSECUTIVO DE OT-MG ES MAYOR QUE EL DE SERVIAMERIKA.", "WARNING");
                    log.Registrar_Log("CREACION", "1003", MensajeFinal, "",
                            Integer.toString(MaxSolicitud), Integer.toString(MaxSolicitud), "", MaxSolicitud);

                    mail.msjError("Obtener_Lista()", "", mensaje);
                }
            }
        } else {
            tools.crearLog("ERROR EN CONSECUTIVOS", "FATAL");

            log.Log_RegistroError("CREACION", "1002", "ERR_MAX_CODIGO_SOLICITUD", "", "", "", "", Integer.parseInt(""));

            mensaje = "Cons OT manager=" + MaxSolicitud + " <br/>"
                      + "Cons actual de Serviamerika=" + MaxSol;

            mail.msjError("Obtener_Lista()", "ERR_MAX_CODIGO_SOLICITUD", mensaje);
        }
    }

    //Método para extraer los códigos de solicitudes y añadirlos a la lista
    public int[] ListadoSolicitudes(int MaxSolMSP, int MaxSolOTM) {
        Listado = new int[MaxSolMSP - MaxSolOTM];
        for (k = 1; k <= (MaxSolMSP - MaxSolOTM); k++) {
            Listado[k - 1] = (MaxSolOTM + k);
        }
        return Listado;
    }

    //Método para validar el código de una solicitud en serviamerika
    public boolean ValidarCodigoSolcitudMSP(int cod) throws SQLException, ParseException {

        try {
            conexion = prob.conectar();
            validarcod = "select count(1) ct from workorder where workorderid =" + cod; // from workorder_threaded
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(validarcod);
            if (tempo.next()) {
                GuardarValidacion = tempo.getInt("ct");
                tools.crearLog("VALIDACIÓN EXITOSA DE SOLICITUD EN SERVIAMERIKA #"+cod, "INFO");
            }
        } catch (SQLException | ParseException ex) {
            ex.getMessage();
            tools.crearLog("ERR AL VALIDAR LA SOL EN SERVIAMERIKA ERR: "+ex, "FATAL");

        } finally {
            conexion.close();
        }
        return GuardarValidacion > 0;
    }

    //Validando
//    public boolean ValidarSolicitudOT(int codigosol) throws SQLException {
//        String acc = "CREACION";
//        try {
//            //conexion = prob1.conectando();
//            validarcod = "select ACCION,RESULTADO,MENSAJE from log_integracion where ACCION='"
//                    + acc + "' AND codigo_solicitud=" + codigosol;
//            Stados = ConexionOTM.conectOTMaster.createStatement();
//            tempo = Stados.executeQuery(validarcod);
//            if (tempo.next()) {
//                GuardarValidaciones = tempo.getString("ACCION");
//                resultado = tempo.getInt("RESULTADO");
//                men = tempo.getString("MENSAJE");
//
//            }
//        } catch (Exception e) {
//            e.getMessage();
//
//        }
//
//        if (GuardarValidaciones == null) {
//            return false;
//        } else {
//            return GuardarValidaciones.equalsIgnoreCase("CREACION") && resultado == 0 && men.equalsIgnoreCase("OK");
//        }
//
//    }

    //Método que actualiza en ot manager  los consecutivos a partir del código del acueducto y el tipo de consecutivo
    public void Actualizar_Consecutivos(int consecutivo, String Tcons, String acue) throws SQLException {
        try {
            //conexion = prob1.conectando();
            sql = "Update srvconsecutivos set consecutivo = " + consecutivo + " Where  TipoConsec = '"
                    + Tcons + "'  And    Acd_Codigo = '" + acue + "' ";
            ps = ConexionOTM.conectOTMaster.prepareStatement(sql);
            ps.executeUpdate();
            tools.crearLog("UPDATE CONSECUTIVO #"+consecutivo, "INFO");

            ps.close();
            ps.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR AL ACTUALIZAR CONSECUTIVO ERR: "+e, "FATAL");
        }
    }

    //Método que consulta en la tabla parametros_Servicio la prioridad, el catastro, resp, facturable, activo
    public void consultando_cat_pri_resp_fact_act() throws SQLException {
        try {
            //conexion = prob1.conectando();
            ConsDatos = "SELECT \n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'RESP') RESP, \n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'ACTIVO') ACTIVO,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'FACTURABLE') FACTURABLE,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'CATASTRO') CATASTRO,\n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'PRIORIDAD_SOL') PRIORIDAD_SOL\n" +
                        "FROM DUAL";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(ConsDatos);
            if (tempo.next()) {
                Gcatastro = tempo.getString("CATASTRO");
                Gfact = tempo.getString("FACTURABLE");
                Gresp = tempo.getString("RESP");
                Gactivo = tempo.getString("ACTIVO");
                Gprio = tempo.getInt("PRIORIDAD_SOL");

                tools.crearLog("BUSQ DE PARAMETROS CATASTRO, FACTURABLE, RESP, ACTIVO Y PRIORIDAD SOL CON EXITO.", "INFO");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE PARAMETROS CATASTRO, FACTURABLE, RESP, ACTIVO Y PRIORIDAD ERR: "+e, "FATAL");
        }
    }
}
