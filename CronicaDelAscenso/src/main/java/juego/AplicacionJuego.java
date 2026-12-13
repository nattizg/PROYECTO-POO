package juego;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import juego.nucleo.Configuracion;
import juego.nucleo.PanelJuego;
import juego.nucleo.Recursos;

public class AplicacionJuego extends Application {

    @Override
    public void start(Stage ventana) {
        try {
            Recursos.cargarImagenes();                          
        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText(null);
            alerta.setContentText("No se pudieron cargar los recursos:\n" + e.getMessage());
            alerta.showAndWait();
            Platform.exit();
            return;
        }
        PanelJuego panel = new PanelJuego(ventana);
        Scene escena = new Scene(new Group(panel), Configuracion.VENTANA_ANCHO, Configuracion.VENTANA_ALTO);
        panel.instalarTeclado(escena);

        ventana.setTitle("Crónica del Ascenso: El Jardín de Cristal y Flores");
        ventana.setScene(escena);
        ventana.setResizable(false);
        ventana.sizeToScene();
        ventana.centerOnScreen();
        ventana.setOnCloseRequest(e -> {                        
            Platform.exit();
            System.exit(0);
        });
        ventana.show();
        panel.iniciar();                                        
    }
}
