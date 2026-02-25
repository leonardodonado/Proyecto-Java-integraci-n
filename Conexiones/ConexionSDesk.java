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
public class ConexionSDesk {

    //********Conexión a Servidesk********
     String msj;
    Tools tools = new Tools();
    public Connection conectar() throws SQLException, ParseException {

        PropertiesApp dataApp = new PropertiesApp();
        {
            Connection link = null;
            try {
                Class.forName("org.postgresql.Driver");
                link = DriverManager.getConnection(dataApp.urlSDESK, dataApp.userSDESK, dataApp.passSDESK);
                tools.crearLog("CONEXION CORRECTA A "+dataApp.urlSDESK, "INFO");
            } catch (ClassNotFoundException | SQLException e) {
                tools.crearLog("ERROR AL CONECTAR A "+dataApp.urlSDESK +" ERR ARROJADO "+e, "FATAL");
                Mail mail = new Mail();
                mail.msjError("conectar()", e.getMessage(), "Conectar a la DB Serviamerika URL "+dataApp.urlSDESK);
            }
            return link;
        }
    }
}
