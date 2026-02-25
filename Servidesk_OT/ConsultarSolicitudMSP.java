/*
    *consultaridtecOt - Actualizado por Cristian Vergara
    -Se realizo el cambio del query ya que la estructura de la tabla cambio.
    *extraer_Campos - Actualizo por Cristian Vergara
    -Se realzo el cambio del query ya que la estructura de la tabla cambio.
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
 * @author estudiante.soporte
 */
public class ConsultarSolicitudMSP {

    /**
     * Objeto de conexion
     *
     * @ Connection c // Objeto de conexion tipo_mysql
     */
    Connection c;

    String solicitud, guardarsolicitud;

    /**
     * Objeto Statemente
     *
     * @ Statement Stados //Objeto statement
     */
    Statement STsolicitud;

    /**
     * Objeto ResultSet
     *
     * @ RScliente //Objeto resultset para el nombre del cliente
     */
    ResultSet RSsolicitud;
    PreparedStatement ps;

    /**
     * Variables que guardan los valores devueltos de la consulta
     *
     * @ codso, idsolicitante, nomsolicitante, idtecnico, nomtecnico, medio,
     * Gmedio, subcat, Gsubcat. asunto
     * @ fecha, descripcioncorta, prioridad, nivel. solpadre, sitio,
     * descripcionlarga
     */
    String nomsolicitante,/*cambios* 3.blanquar variable 29-07-2016 */
            nomtecnico = "", medio, Gmedio, subcat, Gsubcat, asunto,
            fecha, hora, descripcioncorta, prioridad, nivel, solpadre, sitio,
            descripcionlarga, tipo, categoria, creadopor, estadosol, severidad;

    //variables para crear codigo de nuevo cliente a insertar
    String dia, mes, anio, emailCliente, queryNewTecnico;
    static int consecutivo = 0;

    int codso, idtecnico, idsitio, entcodigo, c1, codigo, TecOt_Default;
    String guardarTecOt, clienteot, Gclienteot, Gtpqcodigo, Gtecmsp, tecmsp, recursos,
            Gofam_codigo, Gsfam_codigo, Gomat_codigo, idempresa, Gidempresa, AsignarTec,
            ActTec, medio_recep, modulo, tecot;
    //otcodigo "Campo borrado el día 16/08/2018"

    String cantidad, guardar_tipoOT, activo, idsolicitante = "";
    boolean TecDefault_OK = false;
    boolean cons_ok;

    /// ////Creando los objetos correspondientes a cada una de las clases que se deben invocar///////
    ConexionSDesk SolServiamerika = new ConexionSDesk();
    LogIntegracion reglog = new LogIntegracion();
    private Tools tools = new Tools();
    //ConexionOTM consclient = new ConexionOTM();
    Mail mail = new Mail();

    //Método que extrae toda la información requerida de una solicitud desde servamerika
    public void consultando_SolServiamerika(int consec) throws SQLException, ParseException, Exception {
        codigo = consec;
        cons_ok = false;
        while (codigo > 0 && cons_ok == false) {
            try {
                c = SolServiamerika.conectar();
                solicitud = "SELECT wo.WORKORDERID IDWordOrder, " //1
                        + "to_timestamp(wo.CREATEDTIME) Fecha, " //2
                        + "wo.CREATEDTIME Hora, "//3
                        + "cd.CATEGORYNAME Categoria, " //4
                        + "scd.NAME Subcategoria, " //5
                        + "aau.FIRST_NAME Solicitante, " //6
                        //+ "sdu.employeeid IdSolicitante, " //7
                        + "aau.user_id IdSolicitante, " //7
                        + "wo.TITLE Asunto, " //8
                        + "wotodesc.FULLDESCRIPTION Descripcion, " //9
                        + "wo.DESCRIPTION DescripcionCorta, " //10
                        + "ti.FIRST_NAME Tecnico, " //11
                        + "ti.user_id user_id, " //12
                        + "cri.FIRST_NAME CreadoPor, " //13
                        + "std.STATUSNAME EstadoSolicitud, " //14
                        + "wo.SITEID IDSitio, " //15
                        + "sdo.NAME Sitio, " //16
                        //+ "wof.UDF_LONG1 OT_codigo, " //17
                        + "raf1.UDF_LONG1 OT_codigo, " //17 Request_Additional_Fields_1 UDF_LONG1
                        //+ "wof.UDF_LONG2 ENT_codigo, " //18
                        + "mdd.MODENAME Medio, " //19
                        //+ "wof.UDF_CHAR1 Severidad, " //20
                        + "raf2.UDF_PICK1 Severidad, " //20 Request_Additional_Fields_2 UDF_PICK1
                        //+ "wof.UDF_CHAR4 Modulo, " //21
                        + "raf2.UDF_PICK3 Modulo, " //21 Request_Additional_Fields_2 UDF_PICK3
                        + "rt.NAME TipoSolicitud, " //22
                        //+ "wof.UDF_CHAR21 solicitud_padre, " //23
                        + "raf1.UDF_CHAR21 solicitud_padre, " //23 Request_Additional_Fields_1 UDF_CHAR21
                        + "pd.PRIORITYNAME Prioridad, " //24
                        + "lvd.LEVELNAME Nivel, " //25
                        + "sdu.smsmailid emailCliente " //26
                        + "FROM workorderstates wot " // FROM WorkOrder_Threaded
                        + "INNER JOIN WorkOrder wo "
                        + "ON wot.WORKORDERID = wo.WORKORDERID "
                        + "LEFT JOIN ModeDefinition mdd "
                        + "ON wo.MODEID = mdd.MODEID "
                        + "LEFT JOIN SDUser sdu "
                        + "ON wo.REQUESTERID = sdu.USERID "
                        + "LEFT JOIN AaaUser aau "
                        + "ON sdu.USERID = aau.USER_ID "
                        + "LEFT JOIN SDUser crd "
                        + "ON wo.CREATEDBYID = crd.USERID "
                        + "LEFT JOIN AaaUser cri "
                        + "ON crd.USERID = cri.USER_ID "
                        + "LEFT JOIN WorkOrderToDescription wotodesc "
                        + "ON wo.WORKORDERID = wotodesc.WORKORDERID "
                        + "LEFT JOIN SiteDefinition siteDef "
                        + "ON wo.SITEID = siteDef.SITEID "
                        + "LEFT JOIN SDOrganization sdo "
                        + "ON siteDef.SITEID = sdo.ORG_ID "
                        + "LEFT JOIN WorkOrderStates wos "
                        + "ON wo.WORKORDERID = wos.WORKORDERID "
                        + "LEFT JOIN PriorityDefinition pd "
                        + "ON wos.PRIORITYID = pd.PRIORITYID "
                        + "LEFT JOIN LevelDefinition lvd "
                        + "ON wos.LEVELID = lvd.LEVELID "
                        + "LEFT JOIN CategoryDefinition cd "
                        + "ON wos.CATEGORYID = cd.CATEGORYID "
                        + "LEFT JOIN SubCategoryDefinition scd "
                        + "ON wos.SUBCATEGORYID = scd.SUBCATEGORYID "
                        + "LEFT JOIN SDUser td "
                        + "ON wos.OWNERID = td.USERID "
                        + "LEFT JOIN AaaUser ti "
                        + "ON td.USERID = ti.USER_ID "
                        + "LEFT JOIN StatusDefinition std "
                        + "ON wos.STATUSID = std.STATUSID "
                        //+ "LEFT JOIN WorkOrder_Fields wof "
                        //+ "ON wo.WORKORDERID = wof.WORKORDERID "
                        + "LEFT JOIN Request_Additional_Fields_1 raf1 "
                        + "ON wo.WORKORDERID = raf1.WORKORDERID "
                        + "LEFT JOIN Request_Additional_Fields_2 raf2 "
                        + "ON wo.WORKORDERID = raf2.WORKORDERID "
                        + "LEFT JOIN RequestTypeDefinition rt "
                        + "ON wos.REQUESTTYPEID=rt.REQUESTTYPEID "
                        + "WHERE wo.WORKORDERID = wot.WORKORDERID " // "WHERE wot.THD_WOID = wot.WORKORDERID "
                        + "and wo.WORKORDERID  = " + consec + "";
                STsolicitud = c.createStatement();
                RSsolicitud = STsolicitud.executeQuery(solicitud);
                if (RSsolicitud.next()) {
                    codso = RSsolicitud.getInt(1);
                    fecha = RSsolicitud.getString(2);
                    hora = RSsolicitud.getString(3);
                    categoria = RSsolicitud.getString(4);
                    subcat = RSsolicitud.getString(5);
                    nomsolicitante = RSsolicitud.getString(6);
                    idsolicitante = RSsolicitud.getString(7);
                    asunto = RSsolicitud.getString(8);
                    descripcionlarga = RSsolicitud.getString(9);
                    descripcioncorta = RSsolicitud.getString(10);
                    nomtecnico = RSsolicitud.getString(11);
                    idtecnico = RSsolicitud.getInt(12);
                    creadopor = RSsolicitud.getString(13);
                    estadosol = RSsolicitud.getString(14);
                    idsitio = RSsolicitud.getInt(15);
                    sitio = RSsolicitud.getString(16);
                    //otcodigo = RSsolicitud.getInt(17);
                    entcodigo = RSsolicitud.getInt(17);
                    medio = RSsolicitud.getString(18);
                    severidad = RSsolicitud.getString(19);
                    modulo = RSsolicitud.getString(20);
                    tipo = RSsolicitud.getString(21);
                    solpadre = RSsolicitud.getString(22);
                    prioridad = RSsolicitud.getString(23);
                    nivel = RSsolicitud.getString(24);
                    emailCliente = RSsolicitud.getString(25);
                    //Encripta el asunto y descripción larga si la subcategoria del la solicitud
                    //se encuentra parametrizada en la tabla de parametros.
                    encriptarDescripciones();
                    tools.crearLog("BUSQ DE CAMPOS DE LA SOL EN SERVIAMERIKA. #" + consec, "INFO");

                }
            } catch (SQLException | ParseException e) {
                reglog.Registrar_Log("CREACION", "1005", "Error Consultando Solicitud En Serviamerika",
                        "", Integer.toString(consec), Integer.toString(consec), "", consec);
                e.getMessage();
                tools.crearLog("ERR BUSQ DE CAMPOS DE LA SOL EN SERIVAMERIKA ERR: " + e, "FATAL");

            } finally {
                c.close();
            }

            if (tipo == null) {

                break;
            } else {
                consultar_oracle();
                if (guardar_tipoOT.equalsIgnoreCase("S") && activo.equalsIgnoreCase("S")) {
                    if (nomsolicitante != null) {
                        consultarclienteot();
                    } else {
                        break;
                    }

                    if (Gclienteot == null) {
                        break;
                    } else {
                        if (Gclienteot != null && nomtecnico == null) {
                            TecnicoDefault();

                            try {
                                c = SolServiamerika.conectar();
                                ActTec = "UPDATE WORKORDERSTATES SET OWNERID='"
                                        + TecOt_Default + "' where workorderid=" + codigo;

                                ps = c.prepareStatement(ActTec);
                                ps.executeUpdate();
                                TecDefault_OK = true;
                                if (TecDefault_OK == true) {
                                    //Toca modificarlo agregarele el tipo de solicitud OJO
                                    consultando_solicitud(codigo);
                                    consultaridtecnicoMSP();
                                } else {
                                    reglog.Log_RegistroError("CREACION", "1006",
                                            "ERR_ASIGNANDO_TECNICO_DEFAULT", "", Integer.toString(consec), Integer.toString(consec),
                                            "ESTA SOLICITUD NO TIENE ASIGNADA UN TECNICO, HA OCURRIDO "
                                                    + "UN ERROR AL TRATAR DE ASIGNAR EL TECNICO POR DEFECTO ", consec);

                                }
                            } catch (SQLException ex) {
                                ex.getMessage();
                                tools.crearLog("ERR AL ACTUALIZAR WORKORDERSTATES ERR: " + ex, "FATAL");
                            } finally {
                                c.close();
                            }
                        } else {
                            if (Gclienteot != null && nomtecnico != null) {
                                consultaridtecnicoMSP();
                            }
                        }
                    }
                    if (nomsolicitante != null && nomtecnico != null) {
                        consultaridtecOt();
                        familia_subfamilia_recurso();
                        consultarcodempresa();
                        extraer_Campos();
                        if ((guardarTecOt != null) && (Gofam_codigo != null) && (Gsfam_codigo != null) && (Gidempresa != null)
                                && (Gmedio != null) && (Gsubcat != null) && (asunto != null)) {
                            cons_ok = true;
                        } else {
                            cons_ok = false;
                            break;
                        }
                    }
                } else {
                    break;
                }
            }
        }
    }

    //Metodo para realizar la encriptación de las descripciones de las solicitudes en OT.
    public void encriptarDescripciones() throws SQLException, ParseException {
        String sql = "Select VALOR from parametros_servicio where id_param = 'SUB_SOL_ENCRIPTAR'";
        String valorParam = "";
        STsolicitud = ConexionOTM.conectOTMaster.createStatement();
        RSsolicitud = STsolicitud.executeQuery(sql);
        if (RSsolicitud.next()) {
            valorParam = RSsolicitud.getString("VALOR");
        }

        descripcionlarga = descripcionlarga.replaceAll("\\<.*?\\>", "");
        descripcionlarga = descripcionlarga.replaceAll("&nbsp;", " ");
        descripcionlarga = descripcionlarga.replaceAll("&aacute;", "á");
        descripcionlarga = descripcionlarga.replaceAll("&eacute;", "é");
        descripcionlarga = descripcionlarga.replaceAll("&iacute;", "í");
        descripcionlarga = descripcionlarga.replaceAll("&oacute;", "ó");
        descripcionlarga = descripcionlarga.replaceAll("&uacute;", "ú");
        descripcionlarga = descripcionlarga.replaceAll("&ntilde;", "ñ");
        descripcionlarga = descripcionlarga.replaceAll("&Ntilde;", "Ñ");

        String sqlEncript = "select  \n" +
                "   case when upper('" + subcat + "') in (" + valorParam.toUpperCase() + ") then\n" +
                "       msp.PK_INTEGRADOR.FB_ENCRIPTAR('" + asunto + "') || ''\n" +
                "   else\n" +
                "     '" + asunto + "'\n" +
                "    end ASUNTO,\n" +
                "    case when upper('" + subcat + "') in (" + valorParam.toUpperCase() + ") then\n" +
                "       msp.PK_INTEGRADOR.FB_ENCRIPTAR('" + descripcionlarga + "') || ''\n" +
                "   else\n" +
                "     '" + descripcionlarga + "'\n" +
                "    end DESCRIPCION\n" +
                "from dual";

        RSsolicitud = STsolicitud.executeQuery(sqlEncript);
        if (RSsolicitud.next()) {
            asunto = RSsolicitud.getString("ASUNTO");
            descripcionlarga = RSsolicitud.getString("DESCRIPCION");
        }

        STsolicitud.close();
        RSsolicitud.close();
    }

    //Método para consultar el código del cliente en Ot manager a partir del nombre que viene asignado desde serviamerika
    public void consultarclienteot() throws SQLException, ParseException {

        try {

            //c = consclient.conectando();
            clienteot = "SELECT CODIGO FROM CLIENTES WHERE upper(NOMBRE)='" + nomsolicitante.toUpperCase() + "'";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(clienteot);
            if (RSsolicitud.next()) {
                Gclienteot = RSsolicitud.getString("CODIGO");
            } else {

                tools.crearLog("CREACION DE NUEVO CLIENTE - " + nomsolicitante, "INFO");
                /*Si cliente no existe se crea uno nuevo*/
                String queryInsertNewCliente;

                int maxCodCliente = 0;
                String maxCliente = "select max(codigo) from clientes";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(maxCliente);
                if (RSsolicitud.next()) {
                    maxCodCliente = RSsolicitud.getInt(1) + 1;
                }
                queryInsertNewCliente = "insert into clientes (codigo, nombre, email)values "
                        + "(" + maxCodCliente + ", '" + nomsolicitante + "', '" + emailCliente + "')";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(queryInsertNewCliente);

                this.consultarclienteot();
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (SQLException | ParseException e) {
            String mensaje = "ERR_CLIENTE_NO_REGISTRADO_EN_OT: " + nomsolicitante;

            tools.crearLog("ERR AL CONSULTAR CLIENTE EN OT-MG ERR: " + e, "FATAL");

            reglog.Registrar_Log("CREACION", "1007", mensaje, "", Integer.toString(codigo), Integer.toString(codigo), "", codigo);

            mail.msjError("consultarclienteot()", e.getMessage(), mensaje);

        }
    }

    //Método para asignar un técnico a una solicitud
    public void TecnicoDefault() throws SQLException, ParseException {
        try {
            //c = consclient.conectando();
            AsignarTec = "SELECT \n" +
                    "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'TECNICO_DEFAULT') TECNICO_DEFAULT\n" +
                    "FROM DUAL";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(AsignarTec);
            if (RSsolicitud.next()) {
                TecOt_Default = RSsolicitud.getInt("TECNICO_DEFAULT");
                tools.crearLog("BUSQ TECNICO DEFAULT -" + TecOt_Default, "INFO");
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE TECNICO DEFAULT ERR: " + e, "FATAL");
        }
    }

    //Método que consulta el nombre del tecnico  apartir del código en serviamerika
    public void consultaridtecnicoMSP() throws SQLException, ParseException {
        try {
            c = SolServiamerika.conectar();
            tecmsp = "SELECT NAME FROM AAALOGIN WHERE USER_ID=" + idtecnico;
            STsolicitud = c.createStatement();
            RSsolicitud = STsolicitud.executeQuery(tecmsp);
            if (RSsolicitud.next()) {
                Gtecmsp = RSsolicitud.getString("NAME");

                tools.crearLog("BUSQ DE NOMBRE TECNICO ID: " + idtecnico + " RESULT " + Gtecmsp, "INFO");
            } else {
                tools.crearLog("NO SE ENCONTRO NOMBRE DE TECNICO EN SERVIAMERIKA ID: " + idtecnico, "WARNING");
                System.out.println("Error AAALOGIN 1111");
            }
        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE NOMBRE DE TECNICO EN SERVIAMERIKA ERR: " + e, "FATAL");

        } finally {
            c.close();
        }
    }

    //Método que consulta el código del tecnico en Ot apartir del nombre que viene de serviamerika
    public void consultaridtecOt() throws ParseException, SQLException {
        try {
            //ConexionOTM idtec = new ConexionOTM();
            //c = idtec.conectando();

            if (Gtecmsp.equals("proyectos")) {

                tecot = "SELECT \n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'NOMBRE_TEC') NOMBRE_TEC\n" +
                        "FROM DUAL";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(tecot);
            } else {
                tecot = "SELECT CODIGO  FROM USUARIOS WHERE CODIGO='" + Gtecmsp.toUpperCase() + "'";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(tecot);
            }

            if (RSsolicitud.next()) {
                if (Gtecmsp.equals("proyectos")) {
                    guardarTecOt = RSsolicitud.getString("NOMBRE_TEC");
                    Gtecmsp = guardarTecOt;

                } else {
                    guardarTecOt = RSsolicitud.getString("CODIGO");
                }
                tools.crearLog("TECNICO ENCONTRADO EN OT-MG -" + guardarTecOt, "INFO");
            } else {
                //System.out.println("Error 2222");
                tools.crearLog("TECNICO NO EXISTE EN OT-MG -" + Gtecmsp.toUpperCase(), "WARNING");
                reglog.Registrar_Log("USUARIO", "1009", "ERR_TECNICO_NO_EXISTE_EN_OT_MANAGER: "
                        + Gtecmsp, "", Integer.toString(codigo), Integer.toString(codigo), "", codigo);
                throw new Exception();
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR BUSQ DE TECNICO EN OT-MG ERR: " + e, "FATAL");
        }
    }

    //Método que consulta el recurso, familia y subfamilia del técnico que tiene asignada la solicitud
    public void familia_subfamilia_recurso() throws SQLException, ParseException {
        try {
            if (Gtecmsp != null && Gclienteot.length() > 0) {
                //c = consclient.conectando();
                recursos = "select ofam_codigo, sfam_codigo, omat_codigo from usuarios where codigo ='"
                        + Gtecmsp.toUpperCase() + "'";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(recursos);
                if (RSsolicitud.next()) {
                    Gofam_codigo = RSsolicitud.getString("ofam_codigo");
                    Gsfam_codigo = RSsolicitud.getString("sfam_codigo");
                    Gomat_codigo = RSsolicitud.getString("omat_codigo");
                    tools.crearLog("CONSULTA DE FAMILIA Y SUBMAILIA DEL RECURSO DE LA SOL ASIGNADA.", "INFO");
                }
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Error e) {
            e.getMessage();
            tools.crearLog("ERR TECNICO SIN FAMILIA Y SUBFAMILIA", "FATAL");
            reglog.Registrar_Log("CREACION", "", "ERR_TECNICO_SIN_FAMILIA_SUBFAMILIA_RECURSO",
                    "", Integer.toString(codigo), Integer.toString(codigo), "", codigo);

        }
    }

    //Método para consultar el codigo de la empresa en Ot manager
    public void consultarcodempresa() throws SQLException, ParseException, Exception {
        try {
            //c = consclient.conectando();
            idempresa = "select codigo from organizaciones where upper(descripcion) = upper('" + sitio + "')";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(idempresa);
            if (RSsolicitud.next()) {
                Gidempresa = RSsolicitud.getString("codigo");
                tools.crearLog("BUSQ DE EMPRESA EN OT-MG", "INFO");
            } else {

                String sql = "select * from parametros_Servicio p \n" +
                        "where p.id_param = '" + sitio.toUpperCase() + "'";

                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(sql);

                if (RSsolicitud.next()) {
                    Gidempresa = RSsolicitud.getString("VALOR");

                    tools.crearLog("BUSQ DE EMPRESA EN OT-MG PARAMETROS SERVICIOS", "INFO");
                } else {
                    tools.crearLog("EMPRESA NO ENCONTRADA EN OT-MG", "WARNING");
                    reglog.Registrar_Log("CREACION", "", "Organización no encontrada: "
                            + sitio, "", Integer.toString(codigo), Integer.toString(codigo), "", codigo);

                    mail.msjError("consultarcodempresa()", "Organización no encontrada", idempresa);

                    throw new Exception();
                }


            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (SQLException | ParseException | Error e) {
            e.getMessage();

            tools.crearLog("ERR EN BUSQ DE EMPRESA EN LA OT-MG ERR: " + e, "FATAL");

            reglog.Registrar_Log("CREACION", "", "ConsutarSolicitudMSP", "",
                    Integer.toString(codigo), Integer.toString(codigo), "", codigo);
        }
    }

    //Método para extraer el resto de los campos requeridos para hacer la inserción de la solicitud en el log
    public void extraer_Campos() throws SQLException, Exception {
        try {
            if (medio == null) {
                //c = consclient.conectando();
                medio_recep = "SELECT \n" +
                        "    (SELECT VALOR FROM PARAMETROS_SERVICIO WHERE ID_PARAM = 'MED_RECEP') MED_RECEP\n" +
                        "FROM DUAL";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(medio_recep);
                if (RSsolicitud.next()) {
                    Gmedio = RSsolicitud.getString("MED_RECEP");
                    tools.crearLog("BUSQ DE MED_RECEP RESULTADO - " + Gmedio, "INFO");
                }
            }
            //OJO LA SUBCATEGORIA Gsubcat = subcat.substring(0, 4);
            if (subcat != null) {
                //Gsubcat =  Gsubcat.trim();
                //Gsubcat =  Gsubcat.replace("-", "");
                Gsubcat = subcat.substring(0, 4);
            }
            if (asunto.length() > 150) {
                asunto = asunto.substring(0, 150);
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();
            tools.crearLog("ERR EN BUSQ DE MED_RECEP ERR: " + e, "FATAL");
        }
    }

    /*
     Método para consultar en la tabla parametros_sol los campos cearotm y
     activo que permiten identificar si se debe crear o no una solicitud,
     la consulta se hace a partir del tipo de solicitud.
     */
    public void consultar_oracle() throws Exception {
        try {
            //c = consclient.conectando();

            cantidad = "SELECT COUNT(1) FROM PARAMETROS_SOL WHERE ACTIVO='S' AND  TIPO='" + tipo
                    + "'AND CATEGORIA='" + categoria + "'AND SUBCATEGORIA='" + subcat + "'";
            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(cantidad);
            if (RSsolicitud.next()) {
                c1 = RSsolicitud.getInt("COUNT(1)");
            }
            //Si cont > 0 el tipo de solicitud que viene es de proyectos
            if (c1 > 0) {
                Gtpqcodigo = "SELECT CREAROTM, ACTIVO  FROM PARAMETROS_SOL WHERE ACTIVO='S' AND  TIPO='"
                        + tipo + "'AND CATEGORIA='" + categoria + "'AND SUBCATEGORIA='" + subcat + "'";
            } else {

                // Identificar si la solicitud que se va a crear es teniendo en cuenta solamente el tipo de solicitud y la categoria
                //Este caso es solo para las solicitudes de SQR
                //Inicio 05/05/2016
                cantidad = "SELECT COUNT(1) FROM PARAMETROS_SOL WHERE SUBCATEGORIA = 'NULL' and ACTIVO='S' AND  TIPO='" + tipo
                        + "'AND CATEGORIA='" + categoria + "'";
                STsolicitud = ConexionOTM.conectOTMaster.createStatement();
                RSsolicitud = STsolicitud.executeQuery(cantidad);
                if (RSsolicitud.next()) {
                    c1 = RSsolicitud.getInt("COUNT(1)");
                }
                if (c1 > 0) {

                    Gtpqcodigo = "SELECT CREAROTM, ACTIVO  FROM PARAMETROS_SOL WHERE SUBCATEGORIA = 'NULL' and ACTIVO='S' AND  TIPO='"
                            + tipo + "'AND CATEGORIA='" + categoria + "'";

                } else {
                    // Fin 05/05/2016
                    Gtpqcodigo = "SELECT CREAROTM, ACTIVO FROM PARAMETROS_SOL WHERE ACTIVO='S' AND TIPO='" + tipo + "'";
                }
            }

            STsolicitud = ConexionOTM.conectOTMaster.createStatement();
            RSsolicitud = STsolicitud.executeQuery(Gtpqcodigo);
            while (RSsolicitud.next()) {
                guardar_tipoOT = RSsolicitud.getString("CREAROTM");
                activo = RSsolicitud.getString("ACTIVO");
            }

            STsolicitud.close();
            RSsolicitud.close();

        } catch (Exception e) {
            e.getMessage();

            tools.crearLog("ERR AL VALIDAR SI SE DEBE CREAR LA SOLICITUD ERR: " + e, "FATAL");
        }
    }

    public void consultando_solicitud(int consecutivo) throws SQLException, ParseException {
        try {
            c = SolServiamerika.conectar();
            solicitud = "SELECT wo.workorderid IDWordOrder, "
                    + "wo.CREATEDTIME Fecha, "
                    + "wo.CREATEDTIME Hora, "
                    + "cd.CATEGORYNAME Categoria, "
                    + "scd.NAME Subcategoria, "
                    + "aau.FIRST_NAME Solicitante, "
                    //+ "sdu.employeeid IdSolicitante, "
                    + "aau.user_id IdSolicitante, "
                    + "wo.TITLE Asunto, "
                    + "wotodesc.FULLDESCRIPTION Descripcion, "
                    + "wo.DESCRIPTION DescripcionCorta, "
                    + "ti.FIRST_NAME Tecnico, "
                    + "ti.user_id user_id, "
                    + "cri.FIRST_NAME CreadoPor, "
                    + "std.STATUSNAME EstadoSolicitud, "
                    + "wo.SITEID IDSitio, "
                    + "sdo.NAME Sitio, "
                    //+ "wof.UDF_LONG1 OT_codigo, "
                    + "raf1.UDF_LONG1 OT_codigo, " //Request_Additional_Fields_1 UDF_LONG1
                    //+ "wof.UDF_LONG2 ENT_codigo, "
                    + "mdd.MODENAME Medio, "
                    //+ "wof.UDF_CHAR1 Severidad, "
                    + "raf2.UDF_PICK1 Severidad, " // Request_Additional_Fields_2 UDF_PICK1
                    //+ "wof.UDF_CHAR4 Modulo, "
                    + "raf2.UDF_PICK3 Modulo, " // Request_Additional_Fields_2 UDF_PICK3
                    + "rt.NAME TipoSolicitud, "
                    //+ "wof.UDF_CHAR21 solicitud_padre, "
                    + "raf1.UDF_CHAR21 solicitud_padre, " // Request_Additional_Fields_1 UDF_CHAR21
                    + "pd.PRIORITYNAME Prioridad, "
                    + "lvd.LEVELNAME Nivel, "
                    + "sdu.smsmailid emailCliente "
                    + "FROM workorderstates wot " // FROM WorkOrder_Threaded
                    + "INNER JOIN WorkOrder wo "
                    + "ON wot.WORKORDERID = wo.WORKORDERID "
                    + "LEFT JOIN ModeDefinition mdd "
                    + "ON wo.MODEID = mdd.MODEID "
                    + "LEFT JOIN SDUser sdu "
                    + "ON wo.REQUESTERID = sdu.USERID "
                    + "LEFT JOIN AaaUser aau "
                    + "ON sdu.USERID = aau.USER_ID "
                    + "LEFT JOIN SDUser crd "
                    + "ON wo.CREATEDBYID = crd.USERID "
                    + "LEFT JOIN AaaUser cri "
                    + "ON crd.USERID = cri.USER_ID "
                    + "LEFT JOIN WorkOrderToDescription wotodesc "
                    + "ON wo.WORKORDERID = wotodesc.WORKORDERID "
                    + "LEFT JOIN SiteDefinition siteDef "
                    + "ON wo.SITEID = siteDef.SITEID "
                    + "LEFT JOIN SDOrganization sdo "
                    + "ON siteDef.SITEID = sdo.ORG_ID "
                    + "LEFT JOIN WorkOrderStates wos "
                    + "ON wo.WORKORDERID = wos.WORKORDERID "
                    + "LEFT JOIN PriorityDefinition pd "
                    + "ON wos.PRIORITYID = pd.PRIORITYID "
                    + "LEFT JOIN LevelDefinition lvd "
                    + "ON wos.LEVELID = lvd.LEVELID "
                    + "LEFT JOIN CategoryDefinition cd "
                    + "ON wos.CATEGORYID = cd.CATEGORYID "
                    + "LEFT JOIN SubCategoryDefinition scd "
                    + "ON wos.SUBCATEGORYID = scd.SUBCATEGORYID "
                    + "LEFT JOIN SDUser td "
                    + "ON wos.OWNERID = td.USERID "
                    + "LEFT JOIN AaaUser ti "
                    + "ON td.USERID = ti.USER_ID "
                    + "LEFT JOIN StatusDefinition std "
                    + "ON wos.STATUSID = std.STATUSID "
                    //+ "LEFT JOIN WorkOrder_Fields wof "
                    //+ "ON wo.WORKORDERID = wof.WORKORDERID "
                    + "LEFT JOIN Request_Additional_Fields_1 raf1 "
                    + "ON wo.WORKORDERID = raf1.WORKORDERID "
                    + "LEFT JOIN Request_Additional_Fields_2 raf2 "
                    + "ON wo.WORKORDERID = raf2.WORKORDERID "
                    //Se agregaron estas 2 lineas para sacar el tipo de solicitud de la tabla RequestTypeDefinition
                    + "LEFT JOIN RequestTypeDefinition rt "
                    + "ON wos.REQUESTTYPEID=rt.REQUESTTYPEID "
                    + "WHERE wo.WORKORDERID = wot.WORKORDERID " // WHERE wot.THD_WOID = wot.WORKORDERID
                    + "and wo.WORKORDERID  = " + consecutivo + "";
            STsolicitud = c.createStatement();
            RSsolicitud = STsolicitud.executeQuery(solicitud);
            if (RSsolicitud.next()) {
                codso = RSsolicitud.getInt(1);
                fecha = RSsolicitud.getString(2);
                hora = RSsolicitud.getString(3);
                categoria = RSsolicitud.getString(4);
                subcat = RSsolicitud.getString(5);
                nomsolicitante = RSsolicitud.getString(6);
                idsolicitante = RSsolicitud.getString(7);
                asunto = RSsolicitud.getString(8);
                descripcionlarga = RSsolicitud.getString(9);
                descripcioncorta = RSsolicitud.getString(10);
                nomtecnico = RSsolicitud.getString(11);
                idtecnico = RSsolicitud.getInt(12);
                creadopor = RSsolicitud.getString(13);
                estadosol = RSsolicitud.getString(14);
                idsitio = RSsolicitud.getInt(15);
                sitio = RSsolicitud.getString(16);
                //otcodigo = RSsolicitud.getInt(17);
                entcodigo = RSsolicitud.getInt(17);
                medio = RSsolicitud.getString(18);
                severidad = RSsolicitud.getString(19);
                modulo = RSsolicitud.getString(20);
                tipo = RSsolicitud.getString(21);
                solpadre = RSsolicitud.getString(22);
                prioridad = RSsolicitud.getString(23);
                nivel = RSsolicitud.getString(24);
                cons_ok = true;
                tools.crearLog("BUSQ DE DATOS DE SOL EN SERVIAMERIKA #" + consecutivo, "INFO");
            } else {
                cons_ok = false;
                tools.crearLog("BUSQ DE DATOS DE SOL EN SERVIAMERIKA SIN RESULTADO #" + consecutivo, "WARNING");
            }
        } catch (SQLException | ParseException ex) {
            reglog.Registrar_Log("CREACION", "1005", "Error Consultando Solicitud En Serviamerika",
                    "", Integer.toString(consecutivo), Integer.toString(consecutivo), "", consecutivo);
            ex.getMessage();
            tools.crearLog("ERR BUSQ DE DATOS SERVIAMERIKA ERR: " + consecutivo, "FATAL");
        } finally {
            c.close();
        }
    }
}
