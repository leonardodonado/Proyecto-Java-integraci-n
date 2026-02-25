package Conexiones;

import Servidesk_OT.Mail;
import Servidesk_OT.PropertiesApp;
import Servidesk_OT.Tools;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.text.ParseException;

/**
 *
 * @author estudiante.soporte
 */
public class ConexionOTM {

    //********Conexión a OTM********

    String msj;

    public static Connection conectOTMaster;
    private Tools tools = new Tools();
    public void iniciarConexionOT() throws SQLException, ParseException {
        if((conectOTMaster == null) || (conectOTMaster.isClosed()))
        {
            PropertiesApp dataApp = new PropertiesApp();

            try {
                Class.forName("oracle.jdbc.OracleDriver");
            } catch (ClassNotFoundException e) {
                e.getMessage();
            }
            try {
                conectOTMaster = DriverManager.getConnection(dataApp.urlOT, dataApp.userOT, dataApp.passOT);
                tools.crearLog("CONEXION CORRECTA A "+dataApp.urlOT, "INFO");
            }
            catch (SQLException e) {
                Mail mail = new Mail();
                tools.crearLog("ERROR AL CONECTAR A "+ dataApp.urlOT +" ERR AROJADO: "+e, "FATAL");
                mail.msjError("conectando()", e.getMessage(), "Conectar a la DB OT-MANAGER URL: "+dataApp.urlOT);
            }
        }
    }
}
