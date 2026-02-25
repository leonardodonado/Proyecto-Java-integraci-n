package Servidesk_OT;

import Conexiones.ConexionOTM;

import java.sql.SQLException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author estudiante.soporte
 */

//Clase principal
public class CrearSolicitud {

    public static void main(String args[]) {

        TimerTask timerTask;
        timerTask = new TimerTask() {

            Tools tools = new Tools();
            PropertiesApp dataApp = new PropertiesApp();
            ProcedimientosAPI ProcAPI = new ProcedimientosAPI();

            Reproceso re = new Reproceso(); // JB: Se añadio el llamado de la clase que hace el reproceso

            @Override
            public void run() {
                try {
                    dataApp.Properties();

                    tools.vaciarFicheroLog(); //Valida si sea superado el tamaño definido y se envia y restaura el LOG.
                    System.out.println("inicio #Vaciar log de java");
                    tools.vaciarFicheroVarLogConsola(); //Borrado de log consola de java.

                    System.out.println("Inicio proceso logIntegracion");
                    tools.crearLog("VUELTA DEL SERVICIO", "INFO");
                    ConexionOTM o = new ConexionOTM();
                    o.iniciarConexionOT();

                    if (ProcAPI.validar_errores()) {//Valida si hay errores en acciones.
                        //Si mas errores al definido en parametros se suspende la actividad del servicios
                        //--*Procesos para crear solicitud desde serviamerika hacia ot manager
                        tools.crearLog("PROCESO DE CREAR SOLICITUD EN OT-MG", "INFO");
                        Consecutivos c = new Consecutivos();
                        c.ConsecutivoSDW();
                        c.Consultar_Acueducto_TipoCons();
                        c.ConsecutivoOT(c.GuardarAcueducto, c.GuardarTipo_Consec);
                        c.Obtener_Lista();//creacion de solicitudes.

                        tools.crearLog("PROCESOS API - GESTION DE ACCIONES.", "INFO");
                        //--*Procesos de actualización de la api

                        ProcAPI.Sev_Pri_Comp();//OBSERVACIONES
                        ProcAPI.ActualizarEstadoSolicitudes();//FASE
                        ProcAPI.ActualizarAnulacionFases();//ANULACION DE FASE
                        ProcAPI.ActualizarTipo();//TIPO DE SOLICITUD
                        ProcAPI.ActualizarUsuarioMSP();//USUARIO
                        ProcAPI.actualizarEmpresa();//EMPRESA
                        ProcAPI.actualizarCategoria();//CATEGORIA
                        //--*ProcAPI.Actualizar_FECHA_ENTREGA();
                        ProcAPI.Actualizar_Fecha_estimada_entrega();//FECHA ESTIMADA DE ENTREGA.
                        //--*ProcAPI.Actualizar_FECHA_RESPUESTA();
                        ProcAPI.Actualizar_Fecha_duebytime_date();//FECHA ESTIMADA DE ENTREGA. -1
                        //--*ProcAPI.Actualizar_Tiempo_Solicitudes();
                        //--*ProcAPI.Actualizar_HorasPlanificadas();
                        //--*ProcAPI.Actualizar_HorasReales();
                        ProcAPI.re_procesoSolEntregadasStatusOpen();
                        re.proceso(); //JB: Se añadio el llamado del reproceso

                    }
                } catch (NullPointerException ex) {
                    System.out.println("SE PRESENTO UN ERROR INESPERADO: " + ex);
                    tools.crearLog("ERR INESPERADO. ERR" + ex, "FATAL");
                } catch (Exception e) {
                    System.out.println("SE PRESENTO UN ERROR INESPERADO: " + e);
                    tools.crearLog("ERR INESPERADO. ERR" + e, "FATAL");
                } finally {
                    try {
                        ConexionOTM.conectOTMaster.close();
                        System.out.println("Cierre de sesion");
                        //System.exit(1);
                    } catch (SQLException ex) {
                        Logger.getLogger(CrearSolicitud.class.getName()).log(Level.SEVERE, null, ex);
                        tools.crearLog("ERR INESPERADO AL CERRA CONEXION OT-MG. ERR" + ex, "FATAL");
                    }
                }
            }
        };
        //Se crea un objeto del tipo timer
        Timer timer = new Timer();
        //Se indica la tarea a ejecutar, el retardo y cada cuanto tiempo se tiene que repetir
        //timer.scheduleAtFixedRate(timerTask, 0, 20000); //Se ejecuta cada 20 segundos
        timer.schedule(timerTask, 100, 20000);

    }//fin main

}
