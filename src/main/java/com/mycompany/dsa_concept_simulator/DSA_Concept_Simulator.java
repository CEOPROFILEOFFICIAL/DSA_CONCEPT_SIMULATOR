/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;


public final class DSA_Concept_Simulator {

    private DSA_Concept_Simulator() {
        
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseInitializer.initialize();

                LoginFrame loginFrame = new LoginFrame(() -> {
                    AppNavigator app = new AppNavigator();
                    app.setVisible(true);
                });

             loginFrame.setVisible(true);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "The application could not start because the database "
                        + "could not be initialized.\n\n"
                        + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
