import javax.swing.*;
import java.awt.event.*;

public class TelaEscolha extends JFrame {

    public TelaEscolha() {
        setTitle("Escolha uma opção");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton btnCliente = new JButton("Cadastrar Cliente");
        btnCliente.setBounds(60, 40, 160, 30);
        add(btnCliente);

        JButton btnProduto = new JButton("Cadastrar Produto");
        btnProduto.setBounds(60, 90, 160, 30);
        add(btnProduto);

        btnCliente.addActionListener(e -> {
            new TelaCliente();
            dispose();
        });

        btnProduto.addActionListener(e -> {
            new TelaProduto();
            dispose();
        });

        setVisible(true);
    }
}