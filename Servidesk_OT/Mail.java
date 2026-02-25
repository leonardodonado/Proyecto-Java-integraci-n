package Servidesk_OT;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import javax.activation.CommandMap;
import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.activation.MailcapCommandMap;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

/**
 * @author estudiante.soporte
 */
public class Mail {

    PropertiesApp dataApp = new PropertiesApp();
    Tools tools = new Tools();

    public void enviarMensaje(String mensaje, String asunto, String destinatario) {
        try {
            // La configuración para enviar correo
            Properties properties = new Properties();
            properties.put("mail.smtp.host", dataApp.hostMAIL);
            properties.put("mail.smtp.starttls.enable", dataApp.tlsMail);
            properties.put("mail.smtp.port", dataApp.portMAIL);
            properties.put("mail.smtp.auth", dataApp.authMail);
            // properties.put("mail.smtp.socketFactory.port", "465");
            // properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            properties.put("mail.smtp.ssl.protocols", "TLSv1.2");
            properties.put("mail.user", dataApp.emisorMAIL);
            properties.put("mail.password", dataApp.passMAIL);

            // Obtener la sesion
            Session session = Session.getInstance(properties, null);
            // Crear el cuerpo del mensaje
            MimeMessage mimeMessage = new MimeMessage(session);

            if (asunto == null) {
                // Agregar el asunto al correo
                mimeMessage.setSubject(dataApp.asuntoMAIL);
            } else {
                mimeMessage.setSubject(asunto);
            }

            // Agregar los destinatarios al mensaje
            if (destinatario == null) {
                mimeMessage.setRecipients(Message.RecipientType.TO, dataApp.destinatarioMAIL);
            } else {
                mimeMessage.setRecipients(Message.RecipientType.TO, destinatario);
            }

            // Creo la parte del mensaje
            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            mimeBodyPart.setContent(mensaje, "text/html; charset=utf-8");

            Multipart multipart = new MimeMultipart();

            multipart.addBodyPart(mimeBodyPart);

            mimeMessage.setContent(multipart);

            // Enviar el mensaje
            Transport transport = session.getTransport("smtp");
            transport.connect(dataApp.emisorMAIL, dataApp.passMAIL);
            //Thread.currentThread().SetContextClassLoader(getClass().GetClassLoader());
            //Thread.currentThread().setContextClassLoader(getClass().getClassLoader());

            MailcapCommandMap mc = (MailcapCommandMap) CommandMap.getDefaultCommandMap();
            mc.addMailcap("text/html;; x-java-content-handler=com.sun.mail.handlers.text_html");
            mc.addMailcap("text/xml;; x-java-content-handler=com.sun.mail.handlers.text_xml");
            mc.addMailcap("text/plain;; x-java-content-handler=com.sun.mail.handlers.text_plain");
            mc.addMailcap("multipart/*;; x-java-content-handler=com.sun.mail.handlers.multipart_mixed");
            mc.addMailcap("message/rfc822;; x-java-content- handler=com.sun.mail.handlers.message_rfc822");


            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();

            tools.crearLog("CORREO ENVIADO SIN PROBLEMAS", "INFO");

        } catch (Exception e) {
            System.err.println("Error enviarMensaje(): " + e);
            tools.crearLog("ERROR AL ENVIAR - CORREO ERR AROJADO " + e, "FATAL");
        }
    }

    public void msjError(String metodo, String strError, String sql_accion) {
        try {
            String mensajeError = "<h2>Ha ocurrido un error inesperado.</h2> <br/>" +
                    "\n <ul>" +
                    "<li>" +
                    "<p style='font-weight: bold;'> Mensaje del error: </p><br/>  " +
                    "<p style='color:red;'>" + strError + " </p><br/> " +
                    "</li> <br/>" +
                    "<li> " +
                    "<p style='font-weight: bold;'> Sentencia SQL o ACCION: </p><br/> " +
                    "" + sql_accion +
                    "</li>  <br/>" +
                    "<li>" +
                    "<p style='font-weight: bold;'> Ambiente: </p> " + dataApp.ambienteMAIL + "" +
                    "</li> <br/>" +
                    "</ul>";
            String asunto = "Error en el LOG_INTEGRACION, metodo #" + metodo;

            enviarMensaje(mensajeError, asunto, null);
        } catch (Exception ex) {
            System.out.println("Error msjError() " + ex);
        }
    }

    public boolean mandarCorreoLog(String nota) throws Exception {

        String mensaje = nota + " <br/> <br/>Favor revisar el archivo adjunto.";
        // La configuración para enviar correo
        Properties properties = new Properties();
        properties.put("mail.smtp.host", dataApp.hostMAIL);
        properties.put("mail.smtp.starttls.enable", dataApp.tlsMail);
        properties.put("mail.smtp.port", dataApp.portMAIL);
        properties.put("mail.smtp.auth", dataApp.authMail);
        // properties.put("mail.smtp.socketFactory.port", "465");
        // properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.put("mail.smtp.ssl.protocols", "TLSv1.2");
        properties.put("mail.user", dataApp.emisorMAIL);
        properties.put("mail.password", dataApp.passMAIL);

        // Obtener la sesion
        Session session = Session.getInstance(properties, null);

        try {
            // Crear el cuerpo del mensaje
            MimeMessage mimeMessage = new MimeMessage(session);

            // Agregar los destinatarios al mensaje
            mimeMessage.setRecipients(Message.RecipientType.TO, dataApp.destinatarioMAIL);

            // Agregar el asunto al correo
            Date fechaActual = new Date();
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String cadenaFecha = formato.format(fechaActual);

            mimeMessage.setSubject("REGISTRO LOG INTEGRACÓN - " + cadenaFecha);

            // Creo la parte del mensaje
            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            mimeBodyPart.setContent(mensaje, "text/html; charset=utf-8");
            //mimeBodyPart.setText(mensaje);

            Multipart multipart = new MimeMultipart();

            multipart.addBodyPart(mimeBodyPart);

            mimeMessage.setContent(multipart);

            BodyPart adjunto = new MimeBodyPart();
            adjunto.setDataHandler(new DataHandler(new FileDataSource(dataApp.ruta)));
            adjunto.setFileName("log_JAR_SERV_INT_WRAPPER.txt");
            multipart.addBodyPart(adjunto);

            // Enviar el mensaje
            Transport transport = session.getTransport("smtp");
            transport.connect(dataApp.emisorMAIL, dataApp.passMAIL);
            transport.sendMessage(mimeMessage, mimeMessage.getAllRecipients());
            transport.close();
            System.out.println("Correo enviado");

            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println(ex);
            return false;
        }
    }

    public boolean envioLog(String nota) throws Exception {
        String sFichero = dataApp.ruta;
        File fichero = new File(sFichero);
        int sizFichero = (int) fichero.length();
        if (sizFichero >= 26214400) //25 MB
        {
            enviarMensaje("Esta es una notificación de que el fichero encontrado en la ruta: " + dataApp.ruta +
                    " no pudo enviarse debido a que ha superado el tamaño definido. Tamaño actual del fichero , "
                    + "favor solicitar el fichero txt al Ing a cargo.", "NOTIFICACIÓN LOG INTEGRACION.", null);
            return false;
        } else {
            mandarCorreoLog(nota);
            return true;
        }
    }
}
