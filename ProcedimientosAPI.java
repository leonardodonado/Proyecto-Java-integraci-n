package Servidesk_OT;

import Conexiones.ConexionOTM;
import Conexiones.ConexionSDesk;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.print.DocFlavor;

/**
 * @author estudiante.soporte
 */
public class ProcedimientosAPI {

    Connection conexion, connexion;
    Statement Stados;
    ResultSet tempo;
    String ConsTipo, consulta, consultaid, validarcod, GMotcierre, GMotcierre1,
            GMotcierre2, GMotcierre3, GMotcierre4, GMotcierre5, cuenta, empresa, ConsultarCuenta, GuardarCuenta = "",
    /*CAMBIO*/   NombreCuenta, NombreTecnico = "", TipoSol, Horas, TipoMovimiento, fecha_hora, codigos,
            ConsultarStatus, GuardarNomStatus, Actualizarestado, ConsultarNomTec, CloseRequestAPI, Tecnico, mensaje_oracle;

    PreparedStatement pstat;
    PreparedStatement statementMaximo;

    int v_cod_tiposol_msp, ident, id, idlog, j, i, GuardarValidacion, id2, coD, Cod_Solicitud, GuardarCodEstatus, CodigoTiempos, codigo, idMaximo;
    int[] Listado, ListadoCod;
    boolean Fecha_estimada, EsCambio, Existe, resultado, completado, closeapi, EsUsuario, ConfirmaUsuario,
            EsTipo, ConfirmarTipo, EsFechaEntrega, EsFecha_Rpta, ConfirmaFechaEntrega,
            ConfirmaFechaRespuesta, EsTiempoSolicitudes, ConfirmarTiempo,
            EsTiempoFact, ConfirmarTiempoFact = false, ConfirmarHorasPlanificadas, EsHoraReal, EsHorasPlan;

    String fecha_est_entrega, val_anterior, val_actual, msj_oracle, estado, Cons_SOLobras, ConsMotCierre,
            NombretEC, FechaMovimiento, valor_ant, valant, valactual, fecha, resolved_date, estado_anterior;

    String remplazo_observacion; //2. Variable que remplaza a observacion en caso a que sea mayor a 200 caracteres 25/07/2016
    /// /////Variables que guardan  los datos de la tabla solicitud obras////////
    int Guardarcodigo, TPQcodigo;


    String Guardarfecha, GuardarNomCliente, GuardarDescripcion, GuardarFecres, GuardarObrCierre, GuardarUSRname,
            GuardarOrec, GuardarObservaciones, GuardarObrEmpresa, GuardarDescorta, GuardarMotCierre, GuardarValcodigo, GuardarDesMotCierre, sql, GuardarEstado;

    String tpqResolvedCie, idResolved;
    /// ////Creación De Objetos Para Invocar Métodos///////
    Actualizaciones S_C_P = new Actualizaciones();
    ConsultarSolicitudMSP consultarSol = new ConsultarSolicitudMSP();
    Inserciones in = new Inserciones();
    //ConexionOTM prob1 = new ConexionOTM();
    ConexionSDesk conexionmysql = new ConexionSDesk();
    LogIntegracion log = new LogIntegracion();
    private Connection conn;
    //herramientas para crear el log de errores txt /// 05/07/2017
    Tools tools = new Tools();
    Mail mail = new Mail();

    //////////////////////////////////////////////////////////////////////////////////////
    //Método que llaman a la API para actualizar la severidad, complejidad y prioridad//

    /// /////////////////////////////////////////////////////////////////////////////////
    public void Sev_Pri_Comp() throws SQLException, ParseException, MalformedURLException, IOException, Exception {

        EsCambio = Cambios_De_Fase("OBSERVACION");
        if (EsCambio == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "OBSERVACION");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    S_C_P.consultarUsuarioPass();
                    S_C_P.ActualizarServiceCategories(idlog, valant, valactual);//Actualización de service category.
                    resultado = S_C_P.severComplPrioEmp(Integer.toString(idlog), S_C_P.keyTechnician, cuenta, consultarSol.sitio, consultarSol.nomsolicitante, valant, valactual);
                    ////////
                    if (resultado == false && S_C_P.ko == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        if (resultado == true && S_C_P.ko == false) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            log.Log_RegistroError("OBSERVACION", "1012", "ERR_ACTUALIZANDO_FASE",
                                    "", "", "", "ERROR ACTUALIZANDO OBSERVACION CON API", Listado[i]);
                        }
                    }
                } else {
                    log.ActualizarError("1013", "ERR_ACTUALIZANDO_OBSERVACION",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    //Obteniendo listado con las solicitudes
    //Obteniendo listado con las solicitudes de la acción requerida
    public boolean Cambios_De_Fase(String Accion) throws SQLException, ParseException {
        try {
            //conexion = prob1.conectando();
            consulta = "select count(*) from log_integracion where resultado is null  and valor_anterior is not null and accion ='"
                    + Accion.toUpperCase() + "' and valor_actual is not null order by fecha_hora asc";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(consulta);
            if (tempo.next()) {
                id = tempo.getInt("count(*)");
                tools.crearLog("CUENTA DE ACCION " + Accion + " POR PROCESAR #" + id, "INFO");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERROR EN CUENTA DE ACCION " + Accion + " POR PROCESAR. ERR:" + e, "FATAL");
        }
        return id > 0;

    }

    public int[] ObtenerCodigosLista(int cont, String acciones) throws SQLException, ParseException {
        try {
            //conexion = prob1.conectando();
            codigos = "SELECT id,CODIGO_SOLICITUD,VALOR_ANTERIOR,NVL(valor_actual,'') VALOR_ACTUAL,FECHA_HORA,MENSAJE_ORACLE"
                    + " FROM LOG_INTEGRACION WHERE ACCION='" + acciones.toUpperCase()
                    + "' AND VALOR_ANTERIOR is not null AND RESULTADO  is null order by FECHA_HORA , ID";//3. se ordena por id 29-07-2016

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(codigos);
            ListadoCod = new int[(cont)];
            for (j = 1; j <= ListadoCod.length; j++) {
                if (tempo.next()) {
                    id2 = tempo.getInt("id");
                    coD = tempo.getInt("CODIGO_SOLICITUD");
                    val_anterior = tempo.getString("VALOR_ANTERIOR");
                    val_actual = tempo.getString("VALOR_ACTUAL");
                    fecha_hora = tempo.getString("FECHA_HORA");
                    msj_oracle = tempo.getString("MENSAJE_ORACLE");
                    ListadoCod[j - 1] = (id2);
                    tools.crearLog("BUSQ DE VALORES PARA PROCESAR ACCION " + acciones + " EXITOSA.", "INFO");
                } else {
                    break;
                }
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR EN BUSQ DE VALORES PARA PROCESAR ACCION " + acciones + ". ERR: " + e, "FATAL");
        }
        return ListadoCod;

    }


    //Validando que la solicitud exista en serviamerika
    public boolean Validar_Solicitud(int cod) throws SQLException, ParseException {

        try {
            conexion = conexionmysql.conectar();
            validarcod = "select  count(1) ct from workorder where workorderid =" + cod; // from workorder_threaded
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(validarcod);
            if (tempo.next()) {
                GuardarValidacion = tempo.getInt("ct");
                tools.crearLog("VALIDAR SI LA SOL EXITES EN SERIAMERIKA, CON EXITO #" + cod, "INFO");
            }
        } catch (SQLException ex) {
            ex.getMessage();
            tools.crearLog("ERR AL VALIDAR SI LA SOL EXISTE EN SERVIAMERIKA. ERR: " + ex, "FATAL");

        } finally {
            conexion.close();
        }
        return GuardarValidacion > 0;

    }

    //Consultando el nombre del sitio a partir de su respectivo código
    public String NombreCuentaMSP(int sitio) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
            ConsultarCuenta = "SELECT org_name FROM accountsitemapping,accountdefinition where siteid = '"
                    + sitio + "'  and org_id = accountid";

            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(ConsultarCuenta);
            if (tempo.next()) {
                GuardarCuenta = tempo.getString("org_name");
                tools.crearLog("BUSQ DE EMPRESA EN SERVIAMERIKA. SITIO: " + sitio, "INFO");
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE EMPRESA EN SERVIAMERIKA. ERR: " + e, "FATAL");

        } finally {
            conexion.close();
        }
        return GuardarCuenta;
    }

    //Consultando el nombre del sitio a partir de su respectiva descripción
    public String nuevaCuentaMSP(String sitio) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
//            ConsultarCuenta = "SELECT org_name FROM accountsitemapping,accountdefinition where siteid = '"
//                    + sitio + "'  and org_id = accountid";
            ConsultarCuenta = "SELECT --sdo.NAME       Site,\n" +
                    "       ad.ORG_NAME    --Account\n" +
                    "       --,Count(1) AS \"Request ID\"\n" +
                    "  FROM WorkOrder wo\n" +
                    "  LEFT JOIN SiteDefinition siteDef\n" +
                    "    ON wo.SITEID = siteDef.SITEID\n" +
                    "  LEFT JOIN SDOrganization sdo\n" +
                    "    ON siteDef.SITEID = sdo.ORG_ID\n" +
                    " INNER JOIN AccountSiteMapping asm\n" +
                    "    ON wo.siteid = asm.siteid\n" +
                    " INNER JOIN AccountDefinition ad\n" +
                    "    ON asm.accountid = ad.org_id\n" +
                    " INNER JOIN WorkOrderStates wos\n" +
                    "    ON wo.WORKORDERID = wos.WORKORDERID\n" +
                    " WHERE (wo.ISPARENT = '1')\n" +
                    " and sdo.name = '" + sitio + "'\n" +
                    " group by sdo.NAME, ad.ORG_NAME ";

            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(ConsultarCuenta);
            if (tempo.next()) {
                GuardarCuenta = tempo.getString("org_name");
                tools.crearLog("BUSQ DE EMPRESA EN SERVIAMERIKA. SITIO: " + sitio, "INFO");
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE EMPRESA EN SERVIAMERIKA. ERR: " + e, "FATAL");

        } finally {
            conexion.close();
        }
        return GuardarCuenta;
    }

    //Método para consultar una  solicitud apartir del id
    public void ConsultarSol_id() throws SQLException {
        try {

            String sqlPar = "select VALOR from parametros_servicio where id_param = 'MOT_CAM_FAS'";
            String var = String.valueOf(tools.consultarVar(sqlPar));

            //conexion = prob1.conectando();
            consultaid = " select CODIGO_SOLICITUD,VALOR_ANTERIOR,NVL(valor_actual,'') "
                    + "VALOR_ACTUAL,FECHA_HORA,((FECHA_HORA - TO_DATE('01/01/1970 00:00:00', 'DD-MM-YYYY HH24:MI:SS')) * 24 * 60 * 60 + 18000) * 1000 resolved  from log_integracion where ID=" + Listado[i];

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(consultaid);
            if (tempo.next()) {
                idlog = tempo.getInt("CODIGO_SOLICITUD");
                valant = tempo.getString("VALOR_ANTERIOR");
                valactual = tempo.getString("VALOR_ACTUAL");
                if ((var.contains(valactual)) && (!valant.equals("CESTA"))) {
                    ConsultarSol_id_FaseAnulada();
                }
                fecha = tempo.getString("FECHA_HORA");
                resolved_date = tempo.getString("resolved");
                tools.crearLog("BUSQ DE SOL PARA V ACTUAL Y ANTERIOR EXITOSA.", "INFO");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE SOL PARA V ACTUAL Y ANTERIOR. ERR: " + e, "FATAL");
        }
    }

    //Método para consultar una  solicitud apartir del id cuando su fase fue anulada.
    public void ConsultarSol_id_FaseAnulada() throws SQLException {
        try {
            //conexion = prob1.conectando();
            consultaid = "select MOT_CODIGO from SEGUIMIENTO_SOL where sol_codigo = " + idlog + " and estado = 'A'\n" +
                    "              and fecha_asig = (select max(fecha_asig) from SEGUIMIENTO_SOL where sol_codigo = " + idlog + " and estado = 'A' )";
            valactual = String.valueOf(tools.consultarVar(consultaid));

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE SOL PARA V ACTUAL Y ANTERIOR. ERR: " + e, "FATAL");
        }
    }


    //Método para consultar una  solicitud apartir del id cuando la accion es ENTREGA
    public void ConsultarSolEntrega_id(int id) throws SQLException {
        try {
            //conexion = prob1.conectando();
            consultaid = " select CODIGO_SOLICITUD,VALOR_ANTERIOR,NVL(valor_actual,'') "
                    + "VALOR_ACTUAL,FECHA_HORA,((TO_DATE(VALOR_ANTERIOR, 'dd/mm/yyyy hh:mi:ss a.m.') - TO_DATE('01/01/1970 00:00:00', 'DD-MM-YYYY HH24:MI:SS'))*24*60*60+18000)*1000 FECHA_ESTIMADA  from log_integracion where ID=" + id;

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(consultaid);
            if (tempo.next()) {
                idlog = tempo.getInt("CODIGO_SOLICITUD");
                valant = tempo.getString("VALOR_ANTERIOR");
                valactual = tempo.getString("VALOR_ACTUAL");
                fecha = tempo.getString("FECHA_HORA");
                fecha_est_entrega = tempo.getString("FECHA_ESTIMADA");

                tools.crearLog("BUSQ DE V ACTUAL Y V ANTERIOR PARA PROCESAR LA ACCION #" + Listado[i], "INFO");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE V ACTUAL Y V ANTERIOR PARA PROCESAR LA ACCION. ERR: " + e, "FATAL");
        }
    }

    //método que busca el nombre de la newEmpresa a partir del cód.
    public String nombreNuevaEmpresa(String codigoEmpresa) {
        String query;
        String newEmpresa = null;
        try {
            //conexion = prob1.conectando();
            query = "select VALOR from parametros_servicio p where p.id_param = upper('" + codigoEmpresa + "')";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(query);
            if (tempo.next()) {
                newEmpresa = tempo.getString(1);
            } else {
                query = "select descripcion from organizaciones where codigo = upper('" + codigoEmpresa + "')";
                Stados = ConexionOTM.conectOTMaster.createStatement();
                tempo = Stados.executeQuery(query);

                if (tempo.next()) {
                    newEmpresa = tempo.getString(1);
                    tools.crearLog("BUSQ DE NOMBRE DE EMPRESA EN OT-MG. RESULT: " + newEmpresa, "INFO");
                }
            }

            Stados.close();
            tempo.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            tools.crearLog("ERR BUSQ DE NOMBRE EMPRESA EN OT-MG. ERR: " + ex, "FATAL");
        }

        return newEmpresa;
    }

    /////////////////////////////////////////////////////////////
    //Método que llaman a la API para actualizar la newEmpresa//

    /// ////////////////////////////////////////////////////////
    public void actualizarEmpresa() throws SQLException, ParseException, Exception {
        EsCambio = Cambios_De_Fase("CAMBIO_EMP");
        if (EsCambio == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "CAMBIO_EMP");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    //cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    empresa = nombreNuevaEmpresa(valactual);
                    cuenta = nuevaCuentaMSP(empresa);
                    S_C_P.consultarUsuarioPass();
                    resultado = S_C_P.severComplPrioEmp(Integer.toString(idlog), S_C_P.keyTechnician, cuenta, empresa, consultarSol.nomsolicitante, valant, valactual);

                    if (resultado == false && S_C_P.ko == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        if (resultado == true && S_C_P.ko == false) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            log.Log_RegistroError("CAMBIO DE EMPRESA", "1022", "ERR_ACTUALIZANDO_CAMBIO_EMP",
                                    "", "", "", "ERROR ACTUALIZANDO OBSERVACION CON API", Listado[i]);
                        }
                    }
                } else {
                    log.ActualizarError("1013", "ERR_ACTUALIZANDO_OBSERVACION",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    /////////////////////////////////////////////////////////
    //Método para actualizar el estado de las solicitudes//

    /// ////////////////////////////////////////////////////
    public void ActualizarEstadoSolicitudes() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsCambio = Cambios_De_Fase("FASE");
        if (EsCambio == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "FASE");//obttiene el listado que tiene que procesar
            for (i = 0; i < Listado.length; i++) {
                //Reiniciamos las variables.
                GuardarCodEstatus = 0;
                completado = false;
                estado = "";
                estado_anterior = "";
                GuardarMotCierre = null;
                GuardarEstado = "";
                tpqResolvedCie = "";
                TPQcodigo = 0;
                sql = "";

                ConsultarSol_id(); //##Obtiene información acerca de la solicitud.
                Cod_Solicitud = idlog;
                estado = valactual;
                estado_anterior = valant;
                consultarSol.consultando_solicitud(Cod_Solicitud);//Se traen los datos de la solicitud service amerika.
                if (consultarSol.cons_ok == true) //se verifica si trajo los datos de la solicitud.
                {
                    NombreCuenta = NombreCuentaMSP(consultarSol.idsitio);//se consulta el nombre del sitio.

                    Asignar_Status(estado);//se consulta el codigo del estado en serviamerika.
                    if (GuardarCodEstatus > 0) {
                        ConsultarSolicitudObras(Cod_Solicitud);
                        paramServiciosResolvedCie();//Se traen los parametros para asignar resolved en service amerika en fase CIE y estado en PROC en OT-MANAGER
                        if ((estado.equalsIgnoreCase("CIE")) && (GuardarEstado.equalsIgnoreCase("PROC")) && (tpqResolvedCie.contains(String.valueOf(TPQcodigo)))) {
                            ActualizarEstadoMSP(Cod_Solicitud, Integer.parseInt(idResolved));
                        }

                        /*Si mGuardarMotCierre es nulo y la fase es cierre no se procede a actualizar*/
                        if (((estado.equalsIgnoreCase("CIE")) && (GuardarMotCierre != null)) || ((!estado.equalsIgnoreCase("CIE")))) {
                            ActualizarEstadoMSP(Cod_Solicitud, GuardarCodEstatus);
                        }

                        S_C_P.consultarUsuarioPass();

                        //3. se Agraga en este if una nueva condicion para que cuando pase de RTI a CIE directamente actualize en resolvedtime
                        if ((estado.equals("CIE")) && (GuardarMotCierre != null)) {
                            if ((estado_anterior.equals("ACI")) || (estado_anterior.equals("DET")) || (estado_anterior.equals("RAD")) || (estado_anterior.equals("RTI"))) {
                                try {
                                    conexion = conexionmysql.conectar();
                                    sql = "update workorder t set resolvedtime = '" + resolved_date + "' where  t.workorderid =" + idlog;
                                    pstat = conexion.prepareStatement(sql);
                                    int r = pstat.executeUpdate();
                                    if (r > 0) {
                                        //ConfirmarHorasPlanificadas = true;
                                        in.Actualizar_Accion_Fase(Listado[i]);
                                    }
                                } catch (SQLException | ParseException e) {
                                    log.Log_RegistroError("FASE", "1014", "ERR_ACTUALIZANDO_RESOLVEDTIME", "", "", "",
                                            "ERROR ACTUALIZANDO RESOLVEDTIME " + estado + ","
                                                    + "DEPENDIENTE DEL ID: " + Listado[i] + " ERR_JVSQL: " + e, Cod_Solicitud);

                                    Mail mail = new Mail();
                                    mail.msjError("ActualizarEstadoSolicitudes()", e.getMessage(), "ERR_ACTUALIZANDO_RESOLVEDTIME <br/> " + sql);
                                }
                            }
                        }

                        // Nuevo estado SOLUCIONADO
                        /*if ((estado.equals("SOL")) && (GuardarMotCierre != null)) {
                            if ((estado_anterior.equals("ACI")) || (estado_anterior.equals("DET")) || (estado_anterior.equals("PROC"))) {
                                in.Actualizar_Accion_Fase(Listado[i]);
                            }
                        }*/

                        // *****Fecha de Cambio 25-10-2024 Por: Leonardo Donado*******************
                        // Procesar accion de fase ARM a CIE
                        if ((estado.equals("CIE")) && (estado_anterior.equals("ARM")) && (GuardarMotCierre == null)) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        }
                        // Procesar accion de fase VDS a CIE
                        if ((estado.equals("CIE")) && (estado_anterior.equals("VDS")) && (GuardarMotCierre == null)) {
                            Map<String, String> mapEstadoAmk = new HashMap<>();
                            mapEstadoAmk.put("item1", "udf_fields");
                            mapEstadoAmk.put("item11", "udf_pick_20403");
                            mapEstadoAmk.put("valor1", estado);
                            completado = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                                    S_C_P.keyTechnician, NombreCuenta, consultarSol.sitio,
                                    consultarSol.nomsolicitante, mapEstadoAmk);
                            in.Actualizar_Accion_Fase(Listado[i]);
                        }
                        // Procesar accion de fase RAD a CIE
                        if ((estado.equals("CIE")) && (estado_anterior.equals("RAD")) && (GuardarMotCierre == null)) {
                            Map<String, String> mapEstadoAmk = new HashMap<>();
                            mapEstadoAmk.put("item1", "udf_fields");
                            mapEstadoAmk.put("item11", "udf_pick_20403");
                            mapEstadoAmk.put("valor1", estado);
                            completado = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                                    S_C_P.keyTechnician, NombreCuenta, consultarSol.sitio,
                                    consultarSol.nomsolicitante, mapEstadoAmk);
                            in.Actualizar_Accion_Fase(Listado[i]);
                        }


                        // *****Fecha de Cambio 27-07-2015*******************
                        //Identificamos si la fase que viene es VUF,VSP o VTI
                        if (estado.equals("VUF") || estado.equals("VSP") || estado.equals("VTI")) {
                            actulaizarResolvedDate();
                        }

                        if ((estado.equalsIgnoreCase("CIE")) && (GuardarEstado.equalsIgnoreCase("PROC")) && (tpqResolvedCie.contains(String.valueOf(TPQcodigo)))) {
                            actulaizarResolvedDate();
                        }

                        //Método ActualizarAPI
                        /*Si mGuardarMotCierre es nulo y la fase es cierre no se procede a actualizar*/

                        if (((estado.equalsIgnoreCase("CIE")) && (GuardarMotCierre == null) && (!tpqResolvedCie.contains(String.valueOf(TPQcodigo))))) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            Map<String, String> mapEstadoAmk = new HashMap<>();
                            mapEstadoAmk.put("item1", "udf_fields");
                            mapEstadoAmk.put("item11", "udf_pick_20403");
                            mapEstadoAmk.put("valor1", estado);
                            /* mapEstadoAmk.put("item2", "status");
                            mapEstadoAmk.put("item22", "name");
                            mapEstadoAmk.put("valor1", estado);*/
                            completado = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                                    S_C_P.keyTechnician, NombreCuenta, consultarSol.sitio,
                                    consultarSol.nomsolicitante, mapEstadoAmk);
                        }

                        if (completado == true && !estado.equalsIgnoreCase("CIE")) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            if (completado == true && estado.equalsIgnoreCase("CIE")) {
                                if (GuardarMotCierre != null) {
                                    // 1---Metodo para Insertar el motivo de cierre a ServiAmerika
                                    Actualizar_Motivo_Cierre_SDesk(idlog);

                                    Reducir_caracter_resolucion(GuardarObservaciones);

                                    //5 . se quita como patametro la priorida ya que dispara una regla en el servi amerika y quita el Dueby
                                    S_C_P.ActualizarResolucionAPI(Integer.toString(Cod_Solicitud), S_C_P.keyTechnician, NombreCuenta, consultarSol.sitio, consultarSol.nomsolicitante,
                                            remplazo_observacion);

                                    ActualizarResolucion(Cod_Solicitud, GuardarObrCierre, remplazo_observacion);

                                    ConsultarMotCierre();
                                    if (GuardarMotCierre.equalsIgnoreCase(GMotcierre) ||
                                            GuardarMotCierre.equalsIgnoreCase(GMotcierre1) ||
                                            GuardarMotCierre.equalsIgnoreCase(GMotcierre2) ||
                                            GuardarMotCierre.equalsIgnoreCase(GMotcierre3) ||
                                            GuardarMotCierre.equalsIgnoreCase(GMotcierre4) ||
                                            GuardarMotCierre.equalsIgnoreCase(GMotcierre5)) {

                                        //Se agregó el parámetro NombreCuenta porque lo pide a API
                                        //5 . se quita como patametro la priorida ya que dispara una regla en el servi amerika y quita el Dueby 14 -09-2016
                                        closeapi = S_C_P.CloseRequestAPI(Integer.toString(Cod_Solicitud), S_C_P.keyTechnician, remplazo_observacion, NombreCuenta,
                                                consultarSol.sitio, consultarSol.nomsolicitante, NombreCuenta, consultarSol.sitio);

                                        if (closeapi == true) {
                                            completedDate(Cod_Solicitud);
                                            in.Actualizar_Accion_Fase(Listado[i]);
                                            //consultar_solicitudes_mal_cerradas(Cod_Solicitud);
                                            eliminar_registros_basuras(Cod_Solicitud);
                                        } else {
                                            log.Log_RegistroError("FASE", "1014", "ERR_ACTUALIZANDO_FASE", "", "", "",
                                                    "ERROR ACTUALIZANDO A CIERRE CON API", Cod_Solicitud);
                                        }
                                    } else {
                                        completedDate(Cod_Solicitud);
                                        in.Actualizar_Accion_Fase(Listado[i]);
                                    }
                                }
                            }
                        }
                    } else {
                        log.Log_RegistroError("FASE", "1016", "ERR_ACTUALIZANDO_FASE", "", "", "",
                                "Error al actualizar fase. No se encontró codigo para la fase", Cod_Solicitud);
                    }
                } else {
                    log.ActualizarError("1017", "ERR_ACTUALIZANDO_FASE",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    public void Asignar_Status(String sigla) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
            ConsultarStatus = "SELECT codigo, NomStatus FROM status where FaseStatus = '" + sigla.toUpperCase() + "'";
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(ConsultarStatus);
            if (tempo.next()) {
                GuardarCodEstatus = tempo.getInt("codigo");
                GuardarNomStatus = tempo.getString("NomStatus");
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();
            e.printStackTrace();

        } finally {
            conexion.close();
        }
    }

    public void actulaizarResolvedDate() throws SQLException, ParseException {
        // Actualizar en la tabla workorder_fields el campo resolvedtime de la tabla workorder referenciado el dato fecha_hora de log_integracion
        try {
            conexion = conexionmysql.conectar();
            sql = "update workorder t set resolvedtime = '" + resolved_date + "' where  t.workorderid =" + idlog;
            pstat = conexion.prepareStatement(sql);
            pstat.executeUpdate();

            if (pstat.getUpdateCount() <= 0) {
                log.Log_RegistroError("FASE", "1014", "ERR_ACTUALIZANDO_RESOLVEDTIME", "", "", "",
                        "ERROR AL ACTUALIZAR EL CAMPO RESOLVEDTIME EN SERVICE AMERIKA" + estado + ","
                                + "DEPENDIENTE DEL ID: " + Listado[i], Cod_Solicitud);
                //ConfirmarHorasPlanificadas = true;
            }

        } catch (SQLException | ParseException e) {
            log.Log_RegistroError("FASE", "1014", "ERR_ACTUALIZANDO_RESOLVEDTIME", "", "", "",
                    "ERROR ACTUALIZANDO RESOLVEDTIME EN CAMBIO DE FASE " + estado + ","
                            + "DEPENDIENTE DEL ID: " + Listado[i] + " ERR_JVSQL: " + e, Cod_Solicitud);
        } finally {
            conexion.close();
        }
    }

    public void ConsultarSolicitudObras(int codigosol) throws SQLException {
        try {
            //conexion = prob1.conectando();
            Cons_SOLobras = "select so.CODIGO,so.FECHA,so.TPQ_CODIGO,so.NOMCLI,so.DESCRIPCION,"
                    + "so.FECRES,so.OBR_CIERRE,so.USR_NAME,so.OREC_CODIGO_PROCEDE,so.OBSERVACIONES,so.OBR_EMPRESA,"
                    + "so.DESC_CORTA,so.MOT_CIERRE,nvl(os.val_codigo, 'BAJA') VAL_CODIGO,(select descripcion from motivos_cierresol  where codigo=so.MOT_CIERRE) des_motivo_cierre, est_codigo  "
                    + "from solicitud_obras so, "
                    + "observaciones_sol os "
                    + "where so.codigo = " + codigosol
                    + " and so.codigo = os.sol_codigo(+)";

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(Cons_SOLobras);
            if (tempo.next()) {
                Guardarcodigo = tempo.getInt("CODIGO");
                Guardarfecha = tempo.getString("FECHA");
                TPQcodigo = tempo.getInt("TPQ_CODIGO");
                GuardarNomCliente = tempo.getString("NOMCLI");
                GuardarDescripcion = tempo.getString("DESCRIPCION");
                GuardarFecres = tempo.getString("FECRES");
                GuardarObrCierre = tempo.getString("OBR_CIERRE");
                GuardarUSRname = tempo.getString("USR_NAME");
                GuardarOrec = tempo.getString("OREC_CODIGO_PROCEDE");
                GuardarObservaciones = tempo.getString("OBSERVACIONES");
                GuardarObrEmpresa = tempo.getString("OBR_EMPRESA");
                GuardarDescorta = tempo.getString("DESC_CORTA");
                GuardarMotCierre = tempo.getString("MOT_CIERRE");
                GuardarValcodigo = tempo.getString("VAL_CODIGO");
                GuardarDesMotCierre = tempo.getString("des_motivo_cierre");
                GuardarEstado = tempo.getString("est_codigo");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            Mail mail = new Mail();
            mail.msjError("ConsultarSolicitudObras(...)", e.getMessage(), Cons_SOLobras);

        }
    }

    public void paramServiciosResolvedCie() throws SQLException {
        String sqlRes = "";
        try {
            //conexion = prob1.conectando();
            sqlRes = "select \n" +
                    "(select valor from parametros_servicio where id_param = 'TPQ_RESOLV_CIE') as tpq_resolved,\n" +
                    "(select valor from parametros_servicio where id_param = 'ID_STATUS_RESOLV') as id_resolved\n" +
                    "from dual";
            Statement Stados;
            Stados = ConexionOTM.conectOTMaster.createStatement();
            ResultSet tempo;
            tempo = Stados.executeQuery(sqlRes);
            if (tempo.next()) {
                tpqResolvedCie = tempo.getString("tpq_resolved");
                idResolved = tempo.getString("id_resolved");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            Mail mail = new Mail();
            mail.msjError("paramServiciosResolvedCie(...)", e.getMessage(), sqlRes);

        }
    }


    public void Actualizar_Motivo_Cierre_SDesk(int codigo) throws SQLException {
        try {

            conexion = conexionmysql.conectar();

            //sql = "update workorder_fields r set UDF_CHAR4 = '" + GuardarDesMotCierre + "' where  r.workorderid =" + codigo;
            sql = "update Request_Additional_Fields_2 raf2 set UDF_PICK3 = '" + GuardarDesMotCierre + "' where  raf2.workorderid =" + codigo;
            pstat = conexion.prepareStatement(sql);
            pstat.executeUpdate();

        } catch (SQLException | ParseException ex) {
            ex.getMessage();

        } finally {
            conexion.close();
        }
    }


    //Método que actualiza el estado de una solicitud en el campo statusid de serviamerika
    public void ActualizarEstadoMSP(int codsolicitud, int codestado) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
            Actualizarestado = "update WorkOrderStates set STATUSID =" + codestado + " where WORKORDERID =" + codsolicitud;
            pstat = conexion.prepareStatement(Actualizarestado);
            pstat.executeUpdate();


        } catch (SQLException | ParseException e) {
            e.getMessage();
            Mail mail = new Mail();
            mail.msjError("ActualizarEstadoMSP(...)", e.getMessage(), Actualizarestado);

        } finally {
            conexion.close();
        }
    }

    ////////////////////////////////////
    //Método para actualizar usuario//

    /// ///////////////////////////////
    public void ActualizarUsuarioMSP() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsUsuario = Cambios_De_Fase("USUARIO");
        if (EsUsuario == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "USUARIO");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_solicitud(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    NombreTecnico = Consultar_NombreTec(valactual);
                    S_C_P.consultarUsuarioPass();
                    Map<String, String> mapTechnician = new HashMap<>();
                    mapTechnician.put("item1", "technician");
                    mapTechnician.put("item11", "name");
                    mapTechnician.put("valor1", NombreTecnico);
                    if (!NombreTecnico.equals("-1")) {
                        ConfirmaUsuario = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                                S_C_P.keyTechnician, cuenta, consultarSol.sitio,
                                consultarSol.nomsolicitante, mapTechnician);
                    } else {
                        ConfirmaUsuario = true;
                    }
                    //consultarSol.nomsolicitante, "technician", NombreTecnico);
                    if (ConfirmaUsuario = true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                        NombreTecnico = "";//3.blanquear variable  29-07-2016
                    } else {
                        log.Log_RegistroError("USUARIO", "1018", "ERR_ACTUALIZANDO_TECNICO ", "", "", "",
                                "ERROR AL ACTUALIZAR TECNICO CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1019", "ERR_ACTUALIZANDO_USUARIO",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }

        //llamar al Metodo para obtener el codigo
//        Actualizar_ActualizarUsuarioMSP(idlog,NombreTecnico);
    }

    //Método que consulta los motivos de cierre en la tabla parametros_servicios
    public void ConsultarMotCierre() throws SQLException {
        try {
            //conexion = prob1.conectando();
            ConsMotCierre = "SELECT \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE') MOTCIERRE,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE1') MOTCIERRE1,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE2') MOTCIERRE2,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE3') MOTCIERRE3,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE4') MOTCIERRE4,\n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MOTCIERRE5') MOTCIERRE5\n" +
                    "FROM DUAL";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(ConsMotCierre);
            while (tempo.next()) {
                GMotcierre = tempo.getString("MOTCIERRE");
                GMotcierre1 = tempo.getString("MOTCIERRE1");
                GMotcierre2 = tempo.getString("MOTCIERRE2");
                GMotcierre3 = tempo.getString("MOTCIERRE3");
                GMotcierre4 = tempo.getString("MOTCIERRE4");
                GMotcierre5 = tempo.getString("MOTCIERRE5");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();

        }
    }

    public String Consultar_NombreTec(String UsuarioOt) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
            ConsultarNomTec = "SELECT first_name from aaalogin al, aaauser au where name = '"
                    + UsuarioOt + "' and al.user_id=au.user_id ";
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(ConsultarNomTec);
            if (tempo.next()) {
                NombretEC = tempo.getString("first_name");
                tools.crearLog("BUSQ DE NOMBRE TECNICO EXITOSA. RESULT: " + NombretEC, "INFO");
            } else {//Else agregado para que procese la api si no se halla el técnico
                NombretEC = "-1";
                tools.crearLog("BUSQ DE NOMBRE TECNICO NO FUE ENCONTRADO. - " + UsuarioOt, "WARNING");
            }
        } catch (SQLException | ParseException e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE NOMBRE TECNICO. -" + UsuarioOt + " ERR: " + e, "FATAL");

        } finally {
            conexion.close();
        }
        return NombretEC;
    }

    /////////////////////////////////////////////////
    //Método para actualizar el tipo de solicitud///

    /// ////////////////////////////////////////////
    public void ActualizarTipo() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsTipo = Cambios_De_Fase("TIPO");
        if (EsTipo == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "TIPO");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    TipoSol = val_actual;
                    try {
                        //conexion = prob1.conectando();
                        ConsTipo = "SELECT TIPO,cod_tiposol_msp FROM PARAMETROS_SOL WHERE TPQ_CODIGO='" + TipoSol + "' AND ACTIVO = 'S'";
                        Stados = ConexionOTM.conectOTMaster.createStatement();
                        tempo = Stados.executeQuery(ConsTipo);
                        while (tempo.next()) {
                            TipoSol = tempo.getString("TIPO");
                            v_cod_tiposol_msp = tempo.getInt("cod_tiposol_msp");
                        }

                        Stados.close();
                        tempo.close();

                        tools.crearLog("BUSQ DE PARAMETROS DE SOL TIPO Y COD_TIPOSOL_MSP", "INFO");
                    } catch (Exception e) {
                        tools.crearLog("ERR BUSQ DE PARAMETROS DE SOL TIPO Y COD_TIPOSOL_MSP", "FATAL");
                        e.getMessage();
                        e.printStackTrace();

                    }
                    S_C_P.consultarUsuarioPass();
                    Map<String, String> mapTipoDeSolicitud = new HashMap<>(); //Tipo de solicitud
                    ConfirmarTipo = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                            S_C_P.keyTechnician, cuenta, consultarSol.sitio,
                            consultarSol.nomsolicitante, mapTipoDeSolicitud);
                    //consultarSol.nomsolicitante, "Tipo de solicitud", TipoSol);

                    if (ConfirmarTipo == true) {
                        //Ciclo que valida si se actualizo bien el tipo de solicitud en la tabla WorkOrderStates para el nuevo campo REQUESTTYPEID
                        try {
                            conexion = conexionmysql.conectar();
                            sql = "update WorkOrderStates  set REQUESTTYPEID = '" + v_cod_tiposol_msp + "' where  workorderid =" + idlog;
                            pstat = conexion.prepareStatement(sql);
                            pstat.executeUpdate();
                            tools.crearLog("ACTUALIZACION DE TIPO DE SOLICITUD EXITOSA.", "INFO");
                        } catch (SQLException e) {
                            tools.crearLog("ERR ACTUALIZANDO TIPO DE SOL. ERR: " + e, "FATAL");
                            System.out.println(e.getMessage());
                            log.Log_RegistroError("TIPO", "2020", "ERR_ACTUALIZANDO_TIPO_SOLICITUD ", "", "", "",
                                    "CAMPO REQUESTTYPEID TABLA WorkOrderStates SOL= " + sql + " ERR_JVSQL: " + e, idlog);
                        } finally {
                            conexion.close();
                        }


                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("TIPO", "1020", "ERR_ACTUALIZANDO_TIPO_SOLICITUD ", "", "", "",
                                "ERROR AL ACTUALIZAR TIPO DE SOLICITUD CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1021", "ERR_ACTUALIZANDO_TIPOSOLICITUD",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    /// ////////////////////////////////////
    /// Método para actualizar categoria///
    /// //////////////////////////////////
    public void actualizarCategoria() throws SQLException, ParseException, Exception {
        boolean isChangeCategory;
        String codSubcategory;
        String category = null;
        String subCategory = null;
        String queryCategorias = "";
        Statement st;
        ResultSet rs;
        isChangeCategory = isChangeCategory("CAMBIO_CAT");
        if (isChangeCategory) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "CAMBIO_CAT");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    codSubcategory = val_actual;
                    try {
                        conexion = conexionmysql.conectar();
                        //Se modifica el codigo para que tenga en cuenta los nuevos codigos de categorias
                        queryCategorias = "select sc.name, c.categoryname \n" +
                                "from subcategorydefinition sc, categorydefinition c \n" +
                                "where sc.categoryid = c.categoryid \n" +
                                "AND (rtrim(substring(sc.name, 0, 5)) = '" + codSubcategory + "' \n" +
                                "     OR rtrim(substring(sc.name, 0, 6)) = '" + codSubcategory + "'\n" +
                                "     OR rtrim(substring(sc.name, 0, 7)) = '" + codSubcategory + "')";

                        st = conexion.createStatement();
                        rs = st.executeQuery(queryCategorias);
                        while (rs.next()) {
                            subCategory = rs.getString(1);
                            category = rs.getString(2);
                        }
                        tools.crearLog("BUSQ DE CATEGORIAS EXITOSA.", "INFO");
                    } catch (SQLException | ParseException e) {
                        e.getMessage();
                        e.printStackTrace();
                        tools.crearLog("ERR BUSQ DE CATEGORIAS ERR: " + e, "FATAL");
                        Mail mail = new Mail();
                        mail.msjError("actualizarCategoria()", e.getMessage(), queryCategorias);

                    } finally {
                        conexion.close();
                    }
                    S_C_P.consultarUsuarioPass();
                    if ((category != null) && (subCategory != null)) {
                        //invocando método de la api para actualizar categoria
                        ConfirmarTipo = S_C_P.apiCategoriaSubcategoria(Integer.toString(idlog),
                                S_C_P.keyTechnician, cuenta, consultarSol.sitio,
                                consultarSol.nomsolicitante, "category", category, "subcategory", subCategory);
                    } else {
                        Mail mail = new Mail();
                        tools.crearLog("NO SE ENCONTRO PARAMETRIZACION DE SUBCATE", "WARNING");
                        mail.msjError("actualizarCategoria()", "No se encontro esta parametrización en la tabla subcategorydefinition", queryCategorias);
                    }
                    if (ConfirmarTipo == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("TIPO", "1020", "ERR_ACTUALIZANDO_CATEGORIA ", "", "", "",
                                "ERROR AL ACTUALIZAR CATEGORIA CON API", idlog);
                    }
                } else {
                    log.Registrar_Log("CAMBIO_CAT", "1021", "ERR_ACTUALIZANDO_CATEGORIA_API", "", val_anterior, valactual,
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", idlog);
//                    log.ActualizarError("1021", "ERR_ACTUALIZANDO_CATEGORIA ",
//                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    //////////////////////////////////////////
    //Método para actualizar fecha entrega//

    /// /////////////////////////////////////
    public void Actualizar_FECHA_ENTREGA() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsFechaEntrega = Cambios_De_Fase("ENTREGA");
        if (EsFechaEntrega == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "ENTREGA");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    S_C_P.consultarUsuarioPass();

                    //Api sin probar.
                    Map<String, String> mapFecEstEnt = new HashMap<>();//Fec estimada ent
                    ConfirmaFechaEntrega = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(Integer.toString(idlog),
                            S_C_P.keyTechnician, cuenta, consultarSol.sitio,
                            consultarSol.nomsolicitante, mapFecEstEnt);
                    //consultarSol.nomsolicitante, "Fec estimada ent", valactual);

                    if (ConfirmaFechaEntrega == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("ENTREGA", "1022", "ERR_ACTUALIZANDO_FECHA_ENTREGA", "", "", "",
                                "ERROR AL ACTUALIZAR FECHA_ENTREGA CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1023", "ERR_ACTUALIZANDO_FECHA_ENTREGA",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    ////////////////////////////////////////////
    //Método para actualizar fecha respuesta//

    /// ///////////////////////////////////////
    public void Actualizar_FECHA_RESPUESTA() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsFecha_Rpta = Cambios_De_Fase("FECHA_RPTA");
        if (EsFecha_Rpta == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "FECHA_RPTA");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    S_C_P.consultarUsuarioPass();
                    //Api sin probar.
                    Map<String, String> mapFecAtencion = new HashMap<>(); //Fecha Atencion
                    ConfirmaFechaRespuesta = S_C_P.API_estados_tecnicos_TipoSol_Fentrega_Frespuesta(
                            Integer.toString(idlog), S_C_P.keyTechnician, cuenta,
                            consultarSol.sitio, consultarSol.nomsolicitante, mapFecAtencion);
                    //consultarSol.sitio, consultarSol.nomsolicitante, "Fecha Atencion", val_actual);

                    if (ConfirmaFechaRespuesta == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("FECHA_RPTA", "1024", "ERR_ACTUALIZANDO_FECHA_RESPUESTA", "", "", "",
                                "ERROR AL ACTUALIZAR FECHA_RESPUESTA CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1025", "ERR_ACTUALIZANDO_FECHA_RESPUESTA",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);
                }
            }
        }
    }

    Connection conexionOracle = null;
    Connection conexionMysql = null;

    //////////////////////////////////////////////
    //Método para actualizar campo completedTime/

    /// /////////////////////////////////////////
    public void completedDate(int codigoSolicitud) throws SQLException {
        try {
            PreparedStatement stat;
            connexion = conexionmysql.conectar();
            //string de actualización de fecha y hora
            String fechaActual = "update workorder set completedtime = "
                    + "extract(epoch from now())*1000 where workorderid = " + codigoSolicitud + ";";
            stat = connexion.prepareStatement(fechaActual);
            stat.executeUpdate();
        } catch (SQLException | ParseException ex) {
            ex.getStackTrace();
        } finally {
            connexion.close();
        }
    }


    //////////////////////////////////////////////
    //Método para actualizar tiempo_solicitudes//

    /// /////////////////////////////////////////
    public void Actualizar_HorasPlanificadas() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsHorasPlan = Cambios_De_Fase("TIEMPO_PLAN");
        if (EsHorasPlan = true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "TIEMPO_PLAN");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    S_C_P.consultarUsuarioPass();

                    try {
                        conexion = conexionmysql.conectar();
                        sql = "update workorder_fields r set UDF_CHAR23 = '" + valactual + "' where  r.workorderid =" + idlog;
                        pstat = conexion.prepareStatement(sql);
                        pstat.executeUpdate();
                        ConfirmarHorasPlanificadas = true;
                    } catch (SQLException | ParseException e) {
                        e.getMessage();
                        e.printStackTrace();

                    } finally {
                        conexion.close();
                    }
                    if (ConfirmarHorasPlanificadas == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("TIEMPO_PLAN", "1030", "ERR_ACTUALIZANDO_HORAS_PLANIFICADAS ", "", "", "",
                                "ERROR AL ACTUALIZAR HORAS PLANIFICADAS CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1031", "ERR_ACTUALIZANDO_HORAS_PLANIFICADAS",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);

                }
            }
        }
    }

    //Método que actualiza el campo de las horas reales
    public void Actualizar_HorasReales() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        EsHoraReal = Cambios_De_Fase("TIEMPO_REAL");
        if (EsHoraReal = true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "TIEMPO_REAL");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
                    consultarSol.consultando_SolServiamerika(idlog);
                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    S_C_P.consultarUsuarioPass();

                    try {
                        conexion = conexionmysql.conectar();
                        sql = "update workorder_fields r set UDF_CHAR24 = '" + valant + "' where  r.workorderid =" + idlog;
                        pstat = conexion.prepareStatement(sql);
                        pstat.executeUpdate();
                        ConfirmarHorasPlanificadas = true;
                    } catch (SQLException | ParseException e) {
                        e.getMessage();

                    } finally {
                        conexion.close();
                    }
                    if (ConfirmarHorasPlanificadas == true) {
                        in.Actualizar_Accion_Fase(Listado[i]);
                    } else {
                        log.Log_RegistroError("TIEMPO_REAL", "1032", "ERR_ACTUALIZANDO_TIEMPO_REAL ", "", "", "",
                                "ERROR AL ACTUALIZAR HORAS REALES CON API", idlog);
                    }
                } else {
                    log.ActualizarError("1033", "ERR_ACTUALIZANDO_TIEMPO_REAL",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);

                }
            }
        }
    }

    //Método para actualizar la fecha estimada de entrega
    public void Actualizar_Fecha_estimada_entrega() throws SQLException, ParseException, MalformedURLException, IOException, Exception {
        //Fecha_estimada=false;
        Fecha_estimada = Cambios_De_Fase("ENTREGA");
        //int[] Listado;
        if (Fecha_estimada == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "ENTREGA");
            for (i = 0; i < Listado.length; i++) {

                ConsultarSolEntrega_id(Listado[i]);
                Existe = Validar_Solicitud(idlog);
                if (Existe == true) {
//                    consultarSol.consultando_SolServiamerika(idlog);
//                    cuenta = NombreCuentaMSP(consultarSol.idsitio);
//                    S_C_P.consultarUsuarioPass();

                    // Actualizar el campo DUEBYTIME en la tabla WORKORDER 22-07-2015
                    try {
                        if (fecha_est_entrega != null) {
                            conexion = conexionmysql.conectar();
                            sql = "update workorder  r set duebytime = '" + fecha_est_entrega + "' where  r.workorderid =" + idlog;
                            pstat = conexion.prepareStatement(sql);
                            pstat.executeUpdate();
                            tools.crearLog("ACTUALIZACION DE FECHA ESTIMADA EXITOSA. #" + idlog, "INFO");
                            if (pstat.getUpdateCount() <= 0) {
                                tools.crearLog("ERR ACTUALIZACION DE FECHA ESTIMADA #" + idlog, "WARNING");
                                log.Log_RegistroError("ENTREGA", "2000", "ERR_ACTUALIZANDO_DUEBYTIME", "", "", "",
                                        "ERROR ACTUALIZANDO DUEBYTIME UPDATE DIRECTO, " + "DEPENDIENTE DEL ID: " + Listado[i], Cod_Solicitud);
                                ConfirmarHorasPlanificadas = false;
                            } else {
                                ConfirmarHorasPlanificadas = true;
                            }
                        } else {
                            tools.crearLog("ERROR NO SE ENCONTRO fecha_est_entrega PARA LA ACCION " + Listado[i], "FATAL");
                            break;
                        }
                    } catch (SQLException | ParseException e) {
                        log.Log_RegistroError("ENTREGA", "2000", "ERR_ACTUALIZANDO_DUEBYTIME", "", "", "",
                                "ERROR ACTUALIZANDO DUEBYTIME UPDATE DIRECTO, " + "DEPENDIENTE DEL ID: " + Listado[i] + " SQL " + sql + " ERR_JVSQL: " + e.getMessage(), Cod_Solicitud);
                        ConfirmarHorasPlanificadas = false;
                        e.getMessage();
                        tools.crearLog("ERR ACTUALIZANDO FECHA ESTIMADA ERR: " + e, "FATAL");

                    } finally {
                        conexion.close();
                    }


                    // Si la actualización del campo duebytime es OK    22-07-2015
                    if ((ConfirmarHorasPlanificadas == true) && (fecha_est_entrega != null)) {

                        // Actualizar en la tabla workorder_fields el campo udf_date3 referenciado al dato de Fec estimada ent 22-07-2015
                        try {
                            conexion = conexionmysql.conectar();
                            //sql = "update workorder_fields  t set udf_date3 = '" + fecha_est_entrega + "' where  t.workorderid =" + idlog;
                            sql = "update Request_Additional_Fields_1 raf1 set UDF_DATE3 = '" + fecha_est_entrega + "' where  raf1.workorderid =" + idlog;
                            pstat = conexion.prepareStatement(sql);
                            pstat.executeUpdate();
                            tools.crearLog("ACTUALIZACION DE WORKORDER_FIELDS EXITOSA.", "INFO");
                            ConfirmarHorasPlanificadas = true;
                        } catch (SQLException | ParseException e) {
                            e.getMessage();
                            tools.crearLog("ERR ACTUALIZADON WORKORDER_FIELDS. ERR: " + e, "FATAL");
                            //Mail mail = new Mail();
                            //mail.msjError("Actualizar_Fecha_estimada_entrega()", e.getMessage(), sql);

                            log.Log_RegistroError("FECHA_ESTIMADA_ENTREGA", "2002", "update workorder  r set duebytime ", "", "", "",
                                    "ERROR AL ACTUALIZAR FECHA_ESTIMADA_ENTREGACON UPDATE DIRECTO", idlog);
                        } finally {
                            conexion.close();
                        }

                        if (ConfirmarHorasPlanificadas == true) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            //log.Log_RegistroError("FECHA_ESTIMADA_ENTREGA", "2001", "update workorder_fields  t set udf_date3 ", "", "", "",
                            log.Log_RegistroError("FECHA_ESTIMADA_ENTREGA", "2001", "update Request_Additional_Fields_1 raf1 set UDF_DATE3 ", "", "", "",
                                    "ERROR AL ACTUALIZAR Fec estimada ent UPDATE DIRECTO", idlog);
                        }
                    }
                } else {
                    //validar00
                    log.ActualizarError("2004", "ERR_ACTUALIZANDO_TIEMPO_REAL",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);

                }
            }
        }
    }


    //Metodo Para Concatenar Solucion General y Motivo cierre en el serviAmerika
    public void ActualizarResolucion(int codigos, String S_General, String M_cierre) throws SQLException {
        try {
            conexion = conexionmysql.conectar();
            sql = " update RequestResolution  set resolution = '" + S_General + " , " + M_cierre
                    + "' where requestid = " + codigos;
            pstat = conexion.prepareStatement(sql);
            pstat.executeUpdate();
        } catch (SQLException | ParseException ex) {
            ex.getMessage();
        } finally {
            conexion.close();
        }
    }


    //Método para actualizar la fecha en la tabla WORKORDER
    public void Actualizar_Fecha_duebytime_date() throws SQLException, ParseException, MalformedURLException, IOException, Exception {

        EsHoraReal = Cambios_De_Fase("UPDATE_DUEBYTIME");
        if (EsHoraReal == true) {
            Listado = new int[(id)];
            Listado = ObtenerCodigosLista(id, "UPDATE_DUEBYTIME");
            for (i = 0; i < Listado.length; i++) {
                ConsultarSol_id();//se consulta el codigo de la solicitud
                //ConsultarSolUpdate__id();
                //ConsultarSolEntrega_id();
                Existe = Validar_Solicitud(idlog);//Se valida si existe la solicitud
                if (Existe == true) {
                    //consultarSol.consultando_SolServiamerika(idlog);
                    //cuenta = NombreCuentaMSP(consultarSol.idsitio);
                    //S_C_P.consultarUsuarioPass();

                    // Actualizar el campo DUEBYTIME en la tabla WORKORDER 22-07-2015
                    // Actualizar el campo DUEBYTIME en la tabla WORKORDER CUANDO SE CAMBIA A FASE "ACI" O "DET"
                    try {
                        conexion = conexionmysql.conectar();
                        sql = "update workorder  r set duebytime = -1 where  r.workorderid =" + idlog;
                        pstat = conexion.prepareStatement(sql);
                        pstat.executeUpdate();
                        tools.crearLog("ACTUALIZACION DE DUEBYTIME EXITOSA. #" + idlog, "INFO");
                        if (pstat.getUpdateCount() <= 0) {
                            tools.crearLog("ERR ACTUALIZANDO DUEBYTIME. #" + idlog, "WARNING");
                            log.Log_RegistroError("UPDATE_DUEBYTIME", "2000", "ERR_ACTUALIZANDO_DUEBYTIME", "", "", "",
                                    "ERROR ACTUALIZANDO DUEBYTIME UPDATE DIRECTO, " + "DEPENDIENTE DEL ID: " + Listado[i], Cod_Solicitud);
                            ConfirmarHorasPlanificadas = false;
                        } else {
                            ConfirmarHorasPlanificadas = true;
                        }
                    } catch (SQLException | ParseException e) {
                        log.Log_RegistroError("UPDATE_DUEBYTIME", "2000", "ERR_ACTUALIZANDO_DUEBYTIME", "", "", "",
                                "ERROR ACTUALIZANDO DUEBYTIME UPDATE DIRECTO, " + "DEPENDIENTE DEL ID: " + Listado[i] + " SQL= " + sql + " ERR_JVSQL: " + e.getMessage(), Cod_Solicitud);
                        e.getMessage();
                        tools.crearLog("ERR ACTUALIZANDO DUEBYTIME. ERR: " + e, "FATAL");
                        ConfirmarHorasPlanificadas = false;


                    } finally {
                        conexion.close();
                    }


                    // Si la actualización del campo duebytime es OK    22-07-2015
                    if (ConfirmarHorasPlanificadas == true) {

                        // Actualizar en la tabla workorder_fields el campo udf_date3 referenciado al dato de Fec estimada ent 22-07-2015
                        try {
                            conexion = conexionmysql.conectar();
                            //sql = "update workorder_fields  t set udf_date3 = null where  t.workorderid =" + idlog;
                            sql = "update Request_Additional_Fields_1 raf1 set UDF_DATE3 = null where  raf1.workorderid =" + idlog;
                            pstat = conexion.prepareStatement(sql);
                            pstat.executeUpdate();
                            tools.crearLog("ACTUALIZACION WORKORDER_FIELDS EXITOSA.", "INFO");
                            ConfirmarHorasPlanificadas = true;
                        } catch (SQLException | ParseException e) {
                            e.getMessage();
                            Mail mail = new Mail();
                            mail.msjError("Actualizar_Fecha_duebytime_date()", e.getMessage(), sql);
                            tools.crearLog("ERR ACTUALIZANDO WORKORDER_FIELDS. ERR: " + e, "FATAL");
                        } finally {
                            conexion.close();
                        }

                        if (ConfirmarHorasPlanificadas == true) {
                            in.Actualizar_Accion_Fase(Listado[i]);
                        } else {
                            //log.Log_RegistroError("FECHA_ESTIMADA_ENTREGA", "2001", "ERROR update workorder_fields  t set udf_date3 ", "", "", "",
                            log.Log_RegistroError("FECHA_ESTIMADA_ENTREGA", "2001", "ERROR update Request_Additional_Fields_1 raf1 set UDF_DATE3 ", "", "", "",
                                    "ERROR AL ACTUALIZAR Fec estimada ent UPDATE DIRECTO", idlog);
                        }


                    } else {
                        log.Log_RegistroError("ACTUALIZANDO DUEBYTIME", "2090", "ERROR update workorder  r set duebytime ", "", "", "",
                                "ERROR AL ACTUALIZAR FECHA_ESTIMADA_ENTREGACON UPDATE DIRECTO", idlog);
                    }
                } else {
                    log.ActualizarError("2004", "ERRO ACTUALIZANDO DUEBYTIME",
                            "ESTA SOLICITUD NO SE ENCUENTRA REGISTRADA EN SERVIAMERIKA", Listado[i]);

                }
            }
        }
    }


    //2.  se crea este metodo para reducir los caracteres en la resolucion en serviAmerika y se le asignan a otra variable
    // 2. fecha de actualizacion 25/07/2016
    public void Reducir_caracter_resolucion(String resolucion_reudcir) {

        if (resolucion_reudcir.length() > 200) {
            remplazo_observacion = resolucion_reudcir.substring(0, 200);
        } else {
            remplazo_observacion = resolucion_reudcir;
        }
    }


    //29/07/2016 se tenia pensado usarlo para problemas de cambio de tecnico en serviamerika
/*    public void  Actualizar_ActualizarUsuarioMSP( int codigo , String Nombre_tecnico_OTM )
     {
         try {
             conexion = conexionmysql.conectar();
             sql = "select ti.FIRST_NAME  from "
                     + "workorder wo inner join WorkOrderStates wos on wo.workorderid ="+ codigo
                     + "left join SDUser td ON wos.OWNERID = td.USERID"
                     + " LEFT JOIN AaaUser ti ON td.USERID = ti.USER_ID";
             pstat = conexion.prepareStatement(sql);
                                pstat.executeQuery();

         } catch (Exception e) {
         }


     }*/





    /*public void Borrar_Tiempos_solicitudes() throws SQLException {
        try {
            conexion = conexionSDesk.conectar();
            pstat = conexion.prepareStatement("DELETE FROM REQUESTCHARGES "
                    + "WHERE WORKORDERID IN (SELECT WORKORDERID FROM WORKORDER_THREADED");

            pstat.executeUpdate();
        } catch (SQLException | ParseException ex) {
            ex.getMessage();

        } finally {
            conexion.close();
        }
    }*/

    //Método que busca si existen registros de categoria por procesar en log_integracion
    private boolean isChangeCategory(String categoria) throws SQLException {
        try {
            //conexion = prob1.conectando();
            consulta = "select count(*) from log_integracion where resultado is null  and valor_anterior is not null and accion ='"
                    + categoria.toUpperCase() + "' order by fecha_hora asc";
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(consulta);
            if (tempo.next()) {
                id = tempo.getInt("count(*)");
                tools.crearLog("CUENTA DE ACCIONES POR PROCESAR DE CATEGORIA. #" + id, "INFO");
            }

            Stados.close();
            tempo.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR EN CUENTA DE ACCIONES POR PROCESAR DE CATEGORIA. ERR: " + e, "FATAL");
        }
        return id > 0;
    }


    String resultado_p = "";
    String usuario = "";
    String email = "";


    //Modificado el 04/07/2017 Motivo para no utlizar el correo de notificaciones de la empresa.
    public boolean validar_errores() {
        //Metodo para validar la cantidad de errores permitidos
        //si la cantidad de errores supera lo permitido se detiene la aplicación

        try {

            String sqlErr = "select count(l.id) cantidad \n" +
                    "      from log_integracion l\n" +
                    "       where l.valor_actual != 'RTI'\n" +
                    "       and l.valor_actual != 'RAD'\n" +
                    "       --and l.resultado != 0\n" +
                    "       and l.mensaje != 'OK' and l.mensaje != 'SOLICITUD_FASE_CIE_Ó_MOTIVO_DE_CIERRE_NULL'";

            String sqlCant_Funct = " select p2.valor cant,  p.valor func\n" +
                    "  from parametros_servicio p, parametros_servicio p2\n" +
                    " where p.id_param = 'FUNC_ERR_SIS_LOG'\n" +
                    "   and p2.id_param = 'ERR_SIS_LOG' ";

            Tools fc = new Tools();
            int cantidadErr = 0;
            Object tmp = fc.consultarVar(sqlErr);
            if (tmp != null) {
                cantidadErr = Integer.valueOf(tmp.toString());
            }

            Object[] tmpError = new Object[2];
            tmpError = fc.consultar(sqlCant_Funct);
            tools.crearLog("CANTIDAD DE ERRORES. #" + cantidadErr, "INFO");
            //si cantidad de errores es mayor e igual a la permitidad y función es D entra en el siguiente IF
            if ((cantidadErr >= Integer.valueOf(tmpError[0].toString())) && (tmpError[1].toString().equals("D"))) {


                PropertiesApp dataApp = new PropertiesApp();

                String cadena = "<b><font face=\"arial\" size=2>  Estimado:  \n" +
                        "</font></b><br>\n" +
                        "Favor validar el servicio de log_integración. <br> \n" +
                        "<ul>" +
                        "<li> Numero de errores: " + cantidadErr + "</li>\n" +
                        "<li>Errores permitidos: " + tmpError[0].toString() + " </li>\n" +
                        "<li>AMBIENTE: " + dataApp.ambienteMAIL + "</li>\n" +
                        "</ul>";

                String sqlDestinatarios = "select \n" +
                        "  (select p.valor from parametros_servicio p\n" +
                        "   where p.id_param = 'CORREO_RECEP') CORREO_RECEP,\n" +
                        "  (select p.valor from parametros_servicio p\n" +
                        "    where p.id_param = 'CORREO_RECEP_AUX') CORREO_RECEP_AUX\n" +
                        "from dual";

                Object[] tmpDestinatarios = new Object[2];

                tmpDestinatarios = fc.consultar(sqlDestinatarios);
                if (tmpDestinatarios != null) {
                    //Fecha sistema
                    String cadenaFecha;
                    Date fechaActual = new Date();
                    SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    cadenaFecha = formato.format(fechaActual);
                    //Envio del msj
                    mail.enviarMensaje(cadena, "LogIntegración se ha pausado " + cadenaFecha, tmpDestinatarios[0].toString() + ", " + tmpDestinatarios[1].toString());
                }
                tools.crearLog("El SERVICIO SE A DETENIDO", "FATAL");

                //mail.envioLog("1- Backups Proceso. <br/> 2- Proceo detenido.");

                try {
                    ConexionOTM.conectOTMaster.close();
                    return false;
                } catch (SQLException ex) {
                    Logger.getLogger(CrearSolicitud.class.getName()).log(Level.SEVERE, null, ex);
                    tools.crearLog("ERR INESPERADO AL CERRA CONEXION OT-MG. ERR" + ex, "FATAL");
                }

                return false;
            } else {
                return true;
            }
            //traer_correo(idlog);
            //mandar_msm(idlog , email);
            //eliminar_registros_basuras(idlog);
        } catch (Exception e) {
            System.out.println(e);
            Mail mail = new Mail();
            mail.msjError("validar_errores()", e.getMessage(), "");
            return false;
        }
    }

    /* public boolean validar_cant_errores() {
        try {
            String sqlErr= "select count(l.id) \n" +
                    "from log_integracion l \n" +
                    "where l.valor_actual != 'RTI' \n" +
                    "and l.valor_actual != 'RAD' \n" +
                    "and l.mensaje is null";

            Tools fc = new Tools();
            int cantidadErr = 0;
            Object tmp = fc.consultarVar(sqlErr);
            if(tmp!= null){ cantidadErr = Integer.valueOf(tmp.toString()); }
            if(cantidadErr > 0){
                PropertiesApp dataApp = new PropertiesApp();
                String cadena = "<b><font face=\"arial\" size=2>  Estimado:  \n" +
                        "</font></b><br>\n" +
                        "Favor validar el servicio de log_integración. que tiene procesos pendientes<br> \n" +
                        "<ul>" +
                        "<li>AMBIENTE: "+dataApp.ambienteMAIL+"</li>\n" +
                        "</ul>";

                String sqlDestinatarios = "select \n" +
                        "  (select p.valor from parametros_servicio p\n" +
                        "   where p.id_param = 'CORREO_RECEP') CORREO_RECEP,\n" +
                        "  (select p.valor from parametros_servicio p\n" +
                        "    where p.id_param = 'CORREO_RECEP_AUX') CORREO_RECEP_AUX\n" +
                        "from dual";

                Object[] tmpDestinatarios = new Object[2];

                tmpDestinatarios = fc.consultar(sqlDestinatarios);
                if(tmpDestinatarios!= null)
                {
                    //Fecha sistema
                    String cadenaFecha;
                    Date fechaActual = new Date();
                    SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    cadenaFecha = formato.format(fechaActual);
                    //Envio del msj
                    mail.enviarMensaje(cadena, "LogIntegración tiene registros pendientes "+cadenaFecha, tmpDestinatarios[0].toString() +", "+ tmpDestinatarios[1].toString());
                }
            }
            return true;
        } catch (Exception e){
            System.out.println(e);
            Mail mail = new Mail();
            mail.msjError("validar_errores()", e.getMessage(), "");
            return false;
        }
    } */

    //    public String traer_correo(int codigo ) throws SQLException{
//        try {
//            //conexion = prob1.conectando();
//            String sql_sentencia ="";
//                   sql_sentencia = "select s.usr_name from solicitud_obras s where s.codigo = "+ codigo;
//            Stados = ConexionOTM.conectOTMaster.createStatement();
//            tempo = Stados.executeQuery(sql_sentencia);
//
//            if(tempo.next()){
//
//                usuario = tempo.getString("usr_name");
//            }
//        } catch (Exception e) {
//            e.getMessage();
//        }
//
//        try {
//            String sql_traer_correo = "select u.email from usuarios u where u.codigo = '"+usuario+"'";
//            Stados = ConexionOTM.conectOTMaster.createStatement();
//            tempo = Stados.executeQuery(sql_traer_correo);
//
//            if(tempo.next()){
//
//                email = tempo.getString("email");
//            }
//
//
//
//        } catch (Exception e) {
//            e.getMessage();
//        }
//
//
//
//        return email;
//    }


    public void eliminar_registros_basuras(int cod) throws SQLException {

        String eliminar_sql = "";
        eliminar_sql = "delete from log_integracion where resultado = 1016 and codigo_solicitud = " + cod + "";


        try {
            //conexion = prob1.conectando();
            pstat = ConexionOTM.conectOTMaster.prepareStatement(eliminar_sql);
            pstat.executeUpdate();

            pstat.close();

        } catch (Exception e) {
            e.getMessage();
        }

    }


    /////////////////////////////////////////////////////////////
    //Actualizacion de procesos basuras por anulucion de fase/////

    /// //////////////////////////////////////////////////////////
    public void ActualizarAnulacionFases() throws SQLException, ParseException, MalformedURLException, IOException, Exception {

        try {
            Listado = ObtenerCodigosListaAnulados();

            //ConexionOTM conexionOTM = new ConexionOTM();
            //c = conexionOTM.conectando();

            for (i = 0; i < Listado.length; i++) {

                String sqlUp = "update log_integracion set resultado = '0', mensaje='OK', "
                        + "mensaje_oracle = 'MODIFICADO POR ANULACION DE FASE.' where ID=" + Listado[i];
                PreparedStatement PreparedSta = ConexionOTM.conectOTMaster.prepareStatement(sqlUp);
                PreparedSta.executeUpdate();
                PreparedSta.close();
            }

            tools.crearLog("CANTIDAD DE MOVIMIENTOS DE SOL ANULADAS PROCESADAS CON EXITO.", "INFO");
        } catch (SQLException e) {
            tools.crearLog("ERR AL PROCESAR LA CANTIDAD DE MOVIMIENTOS DE SOL ANULADOS. ERR: " + e, "FATAL");
            Mail email = new Mail();
            email.msjError("Actualizar_Accion_Fase(" + Listado[i] + ")", e.getMessage(), "Error actualizando registros basuras de anulación");

        }

    }

    public int[] ObtenerCodigosListaAnulados() throws SQLException, ParseException {
        try {
            //conexion = prob1.conectando();
            String sqlA = "select \n" +
                    "  *\n" +
                    "from log_integracion l\n" +
                    "   where l.valor_actual != 'RTI'\n" +
                    "   and l.valor_actual != 'RAD'\n" +
                    "   and l.valor_actual = 'CIE'\n" +
                    "   and l.resultado is null\n" +
                    "   and l.codigo_solicitud in (select l2.codigo_solicitud from log_integracion l2\n" +
                    "                               where l2.valor_actual != 'RTI'\n" +
                    "                               and l2.valor_actual != 'RAD'\n" +
                    "                               and l2.mensaje_oracle = 'ANULACION FASE'\n" +
                    "                               and l2.valor_anterior = 'CIE'\n" +
                    "                               and l2.fecha_hora > l.fecha_hora\n" +
                    "                             )\n" +
                    "order by l.id asc";

            String sqlCOUNT = "select \n" +
                    "  COUNT(1) \n" +
                    "from log_integracion l\n" +
                    "   where l.valor_actual != 'RTI'\n" +
                    "   and l.valor_actual != 'RAD'\n" +
                    "   and l.valor_actual = 'CIE'\n" +
                    "   and l.resultado is null\n" +
                    "   and l.codigo_solicitud in (select l2.codigo_solicitud from log_integracion l2\n" +
                    "                               where l2.valor_actual != 'RTI'\n" +
                    "                               and l2.valor_actual != 'RAD'\n" +
                    "                               and l2.mensaje_oracle = 'ANULACION FASE'\n" +
                    "                               and l2.valor_anterior = 'CIE'\n" +
                    "                               and l2.fecha_hora > l.fecha_hora\n" +
                    "                             )\n" +
                    "order by l.id asc";

            int cont = 0;
            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(sqlCOUNT);
            if (tempo.next()) {
                cont = tempo.getInt("count(1)");
                tools.crearLog("BUSQ DE CANTIDAD DE MOVIMIENTO DE SOL ANULADOS " + cont, "INFO");
            }

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(sqlA);

            Stados.close();
            tempo.close();

            ListadoCod = new int[(cont)];

            for (j = 1; j <= ListadoCod.length; j++) {
                if (tempo.next()) {
                    id2 = tempo.getInt("id");
                    ListadoCod[j - 1] = (id2);
                } else {
                    break;
                }
            }
        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR EN BUSQ DE CANTIDAD DE MOVIMIENTOS DE SOL ANULADOS. ERR: " + e, "FATAL");
        }
        return ListadoCod;

    }

    //Reprocesa las solicitudes en estado vsp vuf y vti con el estado open.
    public void re_procesoSolEntregadasStatusOpen() throws SQLException {
        String solicitudes = solicitudesOpen_Resolved();
        PreparedStatement PreparedSta = null;
        PreparedStatement PreparedStaCIE = null;
        if (!solicitudes.equals("")) {

            String sqlUpdate = "update  log_integracion l set l.resultado = null, l.mensaje = null\n" +
                    "where l.codigo_solicitud in (" + solicitudes + ")\n" +
                    "and l.accion = 'FASE'\n" +
                    "and l.valor_actual in ('VSP', 'VUF', 'VTI')\n" +
                    "and l.fecha_hora = (select max(l2.fecha_hora) from log_integracion l2 \n" +
                    "                    where l2.codigo_solicitud = l.codigo_solicitud\n" +
                    "                    and l2.valor_actual in ('VSP', 'VUF', 'VTI'))";
            try {
                PreparedSta = ConexionOTM.conectOTMaster.prepareStatement(sqlUpdate);
                PreparedSta.executeUpdate();
                tools.crearLog("SE ACTUALIZA LAS SOLICITUDES PARA EL REPROCESO. ", "INFO");

            } catch (Exception e) {
                tools.crearLog("ERROR AL ACTUALIZAR LAS SOLICITUDES PARA EL REPROCESO. " + e, "ERROR");
            } finally {
                PreparedSta.close();
            }


            String sqlUpdateCIE = "update  log_integracion l set l.resultado = null, l.mensaje = null\n" +
                    "where l.codigo_solicitud in (" + solicitudes + ")\n" +
                    "and l.accion = 'FASE'\n" +
                    "and l.valor_actual in ('CIE')\n" +
                    "and l.fecha_hora = (select max(l2.fecha_hora) from log_integracion l2 \n" +
                    "                    where l2.codigo_solicitud = l.codigo_solicitud\n" +
                    "                    and l2.valor_actual in ('CIE'))";
            try {
                PreparedStaCIE = ConexionOTM.conectOTMaster.prepareStatement(sqlUpdateCIE);
                PreparedStaCIE.executeUpdate();
                tools.crearLog("SE ACTUALIZA LAS SOLICITUDES PARA EL REPROCESO. ", "INFO");

            } catch (Exception e) {
                tools.crearLog("ERROR AL ACTUALIZAR LAS SOLICITUDES PARA EL REPROCESO. " + e, "ERROR");
            } finally {
                PreparedStaCIE.close();
            }

        }
    }

    public String solicitudesOpen_Resolved() throws SQLException {
        String result = "";
        try {
            conexion = conexionmysql.conectar();
            String sql = "select wo.workorderid from workorder wo\n" +
                    //"LEFT JOIN workorder_fields wf\n" +
                    //"    ON wo.workorderid = wf.workorderid\n" +
                    "LEFT JOIN Request_Additional_Fields_2 raf2\n" +
                    "    ON wo.workorderid = raf2.workorderid\n" +
                    "LEFT JOIN WorkOrderStates Ws\n" +
                    "    ON wo.workorderid = ws.workorderid\n" +
                    "LEFT JOIN SDOrganization Sd\n" +
                    "    ON wo.siteid = Sd.org_id\n" +
                    "LEFT JOIN StatusDefinition std\n" +
                    "    ON ws.STATUSID = std.STATUSID\n" +
                    //"where wf.udf_char3 in ('VSP', 'VUF', 'VTI', 'CIE')\n" +
                    "where raf2.UDF_PICK9 in ('21627', '21630', '21629', '21603')\n" + //-- VSP 21627 -- VUF 21630 -- VTI 21629 -- CIE 21603
                    "and std.STATUSNAME in ('Open')\n" +
                    "order by wo.workorderid";
            Stados = conexion.createStatement();
            tempo = Stados.executeQuery(sql);

            while (tempo.next()) {
                result = result + tempo.getString(1) + ",";
                tools.crearLog("CONSULTA DE SOL ABIERTAS CON ESTADO AMK RESUELTO #" + tempo.getString(1), "INFO");
            }

            if (result.length() > 0) {
                result = result.substring(0, result.length() - 1);
            }

        } catch (SQLException ex) {
            ex.getMessage();
            tools.crearLog("ERR AL VALIDAR SI LA SOL EXISTE EN SERVIAMERIKA. ERR: " + ex, "FATAL");

        } catch (ParseException ex) {
            Logger.getLogger(ProcedimientosAPI.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            conexion.close();
        }
        return result;

    }
}
