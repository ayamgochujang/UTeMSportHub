
package main;

import controller.SportController;
import database.MySQLRepository;
import view.SportHubFrame;
import javax.swing.*;

public final class Main {

    public static void main(String[] args) {

        try {

            MySQLRepository repository =
                new MySQLRepository();

            SportController controller =
                new SportController(repository);

            try {
                repository.initialize(controller::seedDemo);
                controller.ensureUpcomingSlots();
            } catch (Exception e) {
                repository.close();
                throw e;
            }

            System.out.println("MySQL connected successfully!");
            System.out.println("Accounts: " + repository.accounts().size());
            System.out.println("Facilities: " + repository.facilities().size());
            System.out.println("Time slots: " + repository.slots().size());

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    repository.close();
                } catch (Exception e) {
                    System.err.println(e.getMessage());
                }
            }));

            SwingUtilities.invokeLater(() ->
                new SportHubFrame(controller).setVisible(true)
            );

        } catch (Exception e) {

            e.printStackTrace();

            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                )
            );
        }
    }
}
