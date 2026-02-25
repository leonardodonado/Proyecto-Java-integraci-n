package Servidesk_OT;

import Conexiones.ConexionOTM;
import Conexiones.ConexionSDesk;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.*;
import java.sql.ResultSet;
import java.text.ParseException;

/**
 *
 * @author estudiante.soporte
 */
public class TipoSolicitud {

    /**
     * Variables que guardan las consultas a Mysql
     *
     * @ guardar_subcategoria //Variable que guarda la consulta de subcategoria,
     * si la solicitud es de proyectos
     * @ Tipo //Variable que guardar la consulta del tipo de solicitud
     * @ guardar_categoria //Variable que guarda la consulta de la categoria de
     * la solicitud
     * @ consultar_nomcat; //Consultamos el nombre de la categoria, apartir del
     * codigo obtenido
     * @ consultar_nomsubcat //Consultando el nombre de la subcategoria, apartir
     * de la categoria obtenida
     */
    String guardar_subcategoria;
    String Tipo; //
    String guardar_categoria;

    /**
     * Objeto de conexion
     *
     * @ Connection conn // Objeto de conexion tipo_mysql
     */
    Connection connSDK;

    /**
     * Objeto Statement
     *
     * @ Statement stipo //Objeto statement
     */
    Statement stipo;

    /**
     * Objeto ResultSet
     *
     * @ ResultSet r_mysql //Objeto resultset para el tipo
     */
    ResultSet r_mysql;

    /**
     * Variables que guardan valores devueltos en serviamerika
     *
     * @ String guardar_tipo //Variable que guarda el valor, del tipo de
     * solciitud devuelto
     * @ guardar_catego //Variable que guarda el valor, de la categoria devuelto
     * @ guardar_subcatego //Variable que guarda el valor, de la subcategoria
     * devuelto
     * @ guardar_nomcatego; // Variable que guarda el valor, del nombre de la
     * categoria devuelto
     * @ guardar_nomsubcatego //Variable que guarda el valor, del nombre de la
     * subcategoria devuelto
     */
    String guardar_tipo, cantidad, guardar_catego, guardar_subcatego, Gtpqcodigo, OTMFase, tipoDano,tpqcodigo;
    int cant;

    //////Creando los objetos correspondientes a cada una de las clases que se deben invocar//////
    ConexionSDesk conexionmysql = new ConexionSDesk();
    private Tools tools = new Tools();
    //ConexionOTM oracle = new ConexionOTM();

    //Método que consulta y valida el tipo de solicitud en serviamerika
    public void Consultar_tipo_Mysql(int numsol) throws SQLException, Exception {
        // Método para consultar el tipo de solicitud a partir del codigo solicitud en mysql
        guardar_tipo = null;
        while (numsol > 0 && guardar_tipo == null) {
            try {
                connSDK = conexionmysql.conectar();
                //Tipo = "SELECT UDF_CHAR2 FROM WORKORDER_FIELDS WHERE WORKORDERID =" + numsol;
                Tipo = "select name from  RequestTypeDefinition rt,WorkOrderStates  wos  where wos.REQUESTTYPEID=rt.REQUESTTYPEID and WORKORDERID=" + numsol;
                stipo = connSDK.createStatement();
                r_mysql = stipo.executeQuery(Tipo);
                if (r_mysql.next()) {
                   //guardar_tipo = r_mysql.getString("UDF_CHAR2");
                    guardar_tipo = r_mysql.getString("name");

                    tools.crearLog("BUSQ DE TIPO DE SOL RESULTADO- "+guardar_tipo, "INFO");
                }

                ///////SACAMOS LA CATEGORIA Y SUBCATEGORIA////////
                guardar_categoria = "SELECT  CATEGORYNAME FROM CATEGORYDEFINITION cd "
                        + "INNER JOIN WORKORDERSTATES ws ON cd.CATEGORYID = ws.CATEGORYID WHERE WORKORDERID=" + numsol;
                stipo = connSDK.createStatement();
                r_mysql = stipo.executeQuery(guardar_categoria);
                if (r_mysql.next()) {
                    guardar_catego = r_mysql.getString("CATEGORYNAME"); // hemos obtenido el nombre de la categoria

                    tools.crearLog("BUSQ DE CATEGORIA RESULTADO-"+guardar_catego, "INFO");
                }
                 /*Si efectivamente la categoria corresponde a la solicitud de proyectos,
                 se consulta la subcategoria en serviamerika*/
                guardar_subcategoria = "SELECT NAME FROM SUBCATEGORYDEFINITION sd "
                        + "INNER JOIN WORKORDERSTATES ws ON sd.SUBCATEGORYID = ws.SUBCATEGORYID WHERE WORKORDERID=" + numsol;
                stipo = connSDK.createStatement();
                r_mysql = stipo.executeQuery(guardar_subcategoria);
                if (r_mysql.next()) {
                    guardar_subcatego = r_mysql.getString("NAME"); //Obteniendo nombre de la subcategoria
                    tools.crearLog("BUSQ DE SUBCATE RESULTADO- "+guardar_subcatego, "INFO");
                }

                try {
                    //conn = oracle.conectando();
                    cantidad = "SELECT COUNT(*) FROM PARAMETROS_SOL WHERE  ACTIVO='S' and TIPO='" + guardar_tipo
                            + "' AND CATEGORIA='" + guardar_catego + "' AND SUBCATEGORIA='" + guardar_subcatego + "'";

                    stipo = ConexionOTM.conectOTMaster.createStatement();
                    r_mysql = stipo.executeQuery(cantidad);
                    if (r_mysql.next()) {
                        cant = r_mysql.getInt("COUNT(*)");
                    }

                    //Si cant > 0, el tipo de solicitud que viene es de proyectos
                    if (cant > 0) {
                        Gtpqcodigo = "SELECT TPQ_CODIGO, TPD_CODIGO, FASE_INICIAL "
                                + "FROM PARAMETROS_SOL WHERE ACTIVO='S' AND TIPO='" + guardar_tipo
                                + "' AND CATEGORIA='" + guardar_catego + "' AND SUBCATEGORIA='" + guardar_subcatego + "'";
                    } else {

                      //Saber si la solicitud que voy a crear es de SQL y solo trae el tipo de solicitud y la categoria
                      //Ini 05/05/2016
                        cantidad = "SELECT COUNT(*) FROM PARAMETROS_SOL WHERE  SUBCATEGORIA = 'NULL' and ACTIVO='S' and TIPO='" + guardar_tipo
                            + "' AND CATEGORIA='" + guardar_catego + "'";

                        stipo = ConexionOTM.conectOTMaster.createStatement();
                        r_mysql = stipo.executeQuery(cantidad);
                        if (r_mysql.next())
                            {
                            cant = r_mysql.getInt("COUNT(*)");
                            }

                            if (cant > 0) {

                               Gtpqcodigo = "SELECT TPQ_CODIGO, TPD_CODIGO, FASE_INICIAL "
                                           + "FROM PARAMETROS_SOL WHERE SUBCATEGORIA = 'NULL' and ACTIVO='S' AND TIPO='" + guardar_tipo
                                           + "' AND CATEGORIA='" + guardar_catego + "'";

                            }else{
                            //Fin 05/05/2016
                                    Gtpqcodigo = "SELECT TPQ_CODIGO, TPD_CODIGO, FASE_INICIAL "
                                               + "FROM PARAMETROS_SOL WHERE ACTIVO='S' AND  TIPO='" + guardar_tipo + "'";

                             }
                    }
                    stipo = ConexionOTM.conectOTMaster.createStatement();
                    r_mysql = stipo.executeQuery(Gtpqcodigo);
                    while (r_mysql.next()) {
                        tpqcodigo = r_mysql.getString("TPQ_CODIGO");
                        tipoDano = r_mysql.getString("TPD_CODIGO");
                        OTMFase = r_mysql.getString("FASE_INICIAL");
                    }

                    stipo.close();
                    r_mysql.close();

                } catch (SQLException ex) {
                    ex.getMessage();
                    tools.crearLog("ERR BUSQ DE TIPO, TIPO DAÑO Y FASE ERR: "+ex, "FATAL");
                }

            } catch (SQLException | ParseException e) {
                e.getMessage();

                tools.crearLog("ERR BUSQ DE TIPO, CATEGORIA Y SUBCATE ERR: "+e, "FATAL");

            } finally {
                connSDK.close();
            }
        }
    }
}
