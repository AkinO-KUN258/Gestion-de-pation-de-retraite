package com.pension.retraites;

import com.pension.retraites.ui.MainFrame;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;

@SpringBootApplication
public class PensionApplication {

    public static void main(String[] args) {
        // Désactiver le mode headless pour autoriser l'affichage de l'interface Swing Desktop
        System.setProperty("java.awt.headless", "false");

        ConfigurableApplicationContext context = new SpringApplicationBuilder(PensionApplication.class)
                .headless(false)
                .run(args);

        // Lancer l'interface Swing dans le Thread d'Événements Swing (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = context.getBean(MainFrame.class);
            mainFrame.setVisible(true);
        });
    }
}
