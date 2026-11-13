package oodjgroupassignment;

import gui.LoginFrame;

import javax.swing.*;

/** Entry point. Run from the project root (the folder that contains /data). */
public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}