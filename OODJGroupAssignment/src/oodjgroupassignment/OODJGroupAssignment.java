//
package oodjgroupassignment;

import javax.swing.SwingUtilities;
import gui.LoginFrame;
import util.DataInitializer;

public class OODJGroupAssignment {

    public static void main(String[] args) {
        DataInitializer.init();   // bikin data/users.txt & data/payments.txt kalau belum ada

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
