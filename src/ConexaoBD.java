import javax.swing.*;
import java.sql.*;

public class ConexaoBD {
    public static Connection conectar() {
        try {
            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/seubanco", "root", "");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao conectar: " + e.getMessage());
            return null;
        }
    }
}