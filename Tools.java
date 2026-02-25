/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package Servidesk_OT;

import Conexiones.ConexionOTM;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author cristian.vergara
 */
public class Tools {
    Connection conexion;
    //ConexionOTM clConexion = new ConexionOTM();
    Statement Stados;
    ResultSet tempo;
    public Object consultarVar(String sql) throws SQLException
    {
        try {
            //conexion = clConexion.conectando();

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(sql);
            Object var = null;
            if (tempo.next()) {
                var = tempo.getObject(1);
            }
            return var;
        } catch (Exception e) {
            System.out.println("Error ConsultarVar: "+e);
            return null;
        }
        finally{
            tempo.close();
            Stados.close();
        }
    }


    public Object[] consultar(String sql) throws SQLException
    {
        try {
            //conexion = clConexion.conectando();

            Stados = ConexionOTM.conectOTMaster.createStatement();
            tempo = Stados.executeQuery(sql);
            Object[] var = null;
            int colum = tempo.getMetaData().getColumnCount();
            var = new Object[colum];
            if (tempo.next()) {
                for (int i = 1; i < colum+1; i++) {
                    var[i-1] = tempo.getObject(i);
                }
            }
            return var;
        } catch (Exception e) {
            System.out.println("Error Consultar: "+e);
            return null;
        }
        finally{
            tempo.close();
            Stados.close();
        }
    }


     FileWriter archivo; //nuestro archivo log
     PropertiesApp dataApp = new PropertiesApp();

     public void crearLog(String operacion, String mss){
         try
         {
            //Pregunta el archivo existe, caso contrario crea uno con el nombre log.txt
            if (new File(dataApp.ruta).exists()==false)
            {
                System.out.println("creación del archivo log");
                archivo= new FileWriter(new File(dataApp.ruta),false);

                System.out.println("Ruta: "+dataApp.ruta);
            }
            archivo = new FileWriter(new File(dataApp.ruta), true);
            String cadenaFecha;
            Date fechaActual = new Date();
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            cadenaFecha = formato.format(fechaActual);
            //Empieza a escribir en el archivo
            archivo.write("["+cadenaFecha+"], ["+mss+"], ["+operacion+"] \r");
            archivo.close(); //Se cierra el archivo
            //Fin del metodo crearLog
         } catch (Exception e) {
            System.err.println("Error al crear el archivo "+e);
         }
     }



     public void vaciarFicheroLog()
     {
         try {

             File fichero = new File(dataApp.ruta);
             Mail mail = new Mail();

             int sizFichero = (int) fichero.length();
             if(sizFichero >= 24117248)// && (sizFichero < 26214400)) //si esta 24 MB y 25 MB se envia el log y se vacia.
             //if((sizFichero >= 46080) && (sizFichero < 48128)) //si esta 24 MB y 25 MB se envia el log y se vacia.
             {
                 if(mail.envioLog("1- Backups del fichero. <br/> 2- Fichero eliminado, supero el tamaño definido."))
                 {
                    if(fichero.delete())
                    {
                        System.out.println("Exito al eliminar fichero");
                    }
                    else
                    {
                        System.out.println("Error al eliminar fichero");
                    }
                 }
             }
         } catch (Exception e) {
         }
     }


     public void vaciarFicheroVarLogConsola()
     {
         if(dataApp.borrarVarLog.equals("true"))
         {
            try {

                File fichero = new File(dataApp.rutaVarLog);
                Mail mail = new Mail();
                if(fichero.exists())
                {
                    crearLog("LOG ENCONTRADO EN VAR LOG.", "INFO");
                    int sizFichero = (int) fichero.length();
                    crearLog("TAMAÑO DE LOG JAVA EN VAR LOG: " + sizFichero, "INFO");
                    if(sizFichero >= 26214400)// && (sizFichero < 26214400)) //si esta 24 MB y 25 MB se envia el log y se vacia.
                    //if((sizFichero >= 46080) && (sizFichero < 48128)) //si esta 24 MB y 25 MB se envia el log y se vacia.
                    {
                        if(fichero.delete())
                        {
                            String msj = "1- Log Consola de java. <br/> 2- Fichero eliminado, supero el tamaño definido. <br/>Tamaño: "+ sizFichero+" byte";
                            System.out.println("Exito al eliminar fichero");
                            mail.enviarMensaje(msj, "Eliminación de Archivo LOG de consola de JAVA.", null);
                        }
                        else
                        {
                            String msj = "No se pudo eliminar el Fichero 'Log Consola de java'. <br/>Tamaño: "+ sizFichero+" byte";
                            mail.enviarMensaje(msj, "Eliminación de Archivo LOG de consola de JAVA.", null);
                            System.out.println("Error al eliminar fichero");
                        }
                    }
                }
                else
                {
                    crearLog("LOG NO ENCONTRADO", "WARNING");
                }

            } catch (Exception e) {
                crearLog("ERROR AL ELIMINAR FICHERO EN LA RUTA: "+dataApp.rutaVarLog, "FATAL");
            }
         }
     }
}
