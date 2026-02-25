/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package Servidesk_OT;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author cristian.vergara
 */
public class PropertiesApp {
    public static String urlOT ="", userOT ="", passOT="";
    public static String urlSDESK = "", userSDESK = "", passSDESK = "";
    public static String asuntoMAIL = "", hostMAIL = "", tlsMail = "", authMail = "", portMAIL = "", emisorMAIL = "", passMAIL = "", destinatarioMAIL = "", ambienteMAIL = "";
    public static String ruta = "", rutaVarLog = "", borrarVarLog = "";

    private Properties propiedades;
    public void Properties() {
        try {
            //se crea una instancia a la clase Properties
            propiedades = new Properties();
            //se leen el archivo .properties
            //System.out.println("Cargando archivo de propiedades.");
            propiedades.load(getClass().getResourceAsStream("conf.credenciales.properties"));
            //System.out.println("Archivo de propiedades cargado con exito.");
            //credenciales OT-MANAGER
            urlOT = propiedades.getProperty("urlOTM");
            userOT = propiedades.getProperty("userOTM");
            passOT = propiedades.getProperty("passOTM");

            //credenciales Service AMERIKA.

            urlSDESK = propiedades.getProperty("urlSDESK");
            userSDESK = propiedades.getProperty("userSDEK");
            passSDESK = propiedades.getProperty("passSDEK");


            //MAIL

            asuntoMAIL = propiedades.getProperty("asuntoMAIL");
            hostMAIL = propiedades.getProperty("hostMAIL");
            portMAIL = propiedades.getProperty("portMAIL");
            emisorMAIL = propiedades.getProperty("emisorMAIL");
            passMAIL = propiedades.getProperty("passMAIL");
            tlsMail = propiedades.getProperty("tlsMail");
            authMail = propiedades.getProperty("authMail");
            destinatarioMAIL = propiedades.getProperty("destinatarioMAIL");
            ambienteMAIL = propiedades.getProperty("ambienteMAIL");


            //config log txt

            ruta = propiedades.getProperty("ruta");

            rutaVarLog = propiedades.getProperty("rutaVarLog");

            borrarVarLog = propiedades.getProperty("borrarVarLog");

            //si el archivo de propiedades NO esta vacio retornan las propiedes leidas
            if (!propiedades.isEmpty()) {
                //System.out.println("Propiedades encontradas.");
            } else {//sino  retornara NULL
                System.err.println("Propiedades no encontradas.");
            }
        } catch (IOException ex) {
            System.err.println("Error al llamar los valores del archivo de propiedades.");
        }
   }
}
