import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TelaProduto extends JFrame {

    JTextField campoNome, campoDescricao, campoPreco, campoTarifa;
    JTable tabela;
    DefaultTableModel modelo;

    public TelaProduto() {
        setTitle("Product Registrado");
        setSize(600, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                new TelaEscolha();
            }
        });

        JLabel lblTitulo = new JLabel("Produtos", SwingConstants.CENTER);
        lblTitulo.setBounds(180, 10, 200, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel lblNome = new JLabel("Nome:");
        lblNome.setBounds(30, 60, 150, 25);
        campoNome = new JTextField();
        campoNome.setBounds(150, 60, 200, 25);

        JLabel lblDesc = new JLabel("Descrição:");
        lblDesc.setBounds(30, 100, 150, 25);
        campoDescricao = new JTextField();
        campoDescricao.setBounds(150, 100, 200, 25);

        JLabel lblPreco = new JLabel("Preço:");
        lblPreco.setBounds(30, 140, 150, 25);
        campoPreco = new JTextField();
        campoPreco.setBounds(150, 140, 200, 25);

        JLabel lblTarifa = new JLabel("Tarifa:");
        lblTarifa.setBounds(30, 180, 150, 25);
        campoTarifa = new JTextField();
        campoTarifa.setBounds(150, 180, 200, 25);

        JButton btnAdd = new JButton("Adicionar");
        btnAdd.setBounds(380, 60, 150, 35);

        JButton btnUpdate = new JButton("Atualizar");
        btnUpdate.setBounds(380, 105, 150, 35);

        JButton btnDelete = new JButton("Deletar");
        btnDelete.setBounds(380, 150, 150, 35);

        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setBounds(380, 195, 150, 35);

        modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "Descrição", "Preço", "Tarifa"}, 0);
        tabela = new JTable(modelo);
        JScrollPane painel = new JScrollPane(tabela);
        painel.setBounds(30, 250, 520, 200);

        carregarTabela();

        tabela.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tabela.getSelectedRow();
                campoNome.setText(tabela.getValueAt(row, 1).toString());
                campoDescricao.setText(tabela.getValueAt(row, 2).toString());
                campoPreco.setText(tabela.getValueAt(row, 3).toString());
                campoTarifa.setText(tabela.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(e -> salvarProduto());
        btnUpdate.addActionListener(e -> atualizarProduto());
        btnDelete.addActionListener(e -> deletarProduto());
        btnCancel.addActionListener(e -> { new TelaEscolha(); dispose(); });

        add(lblTitulo);
        add(lblNome); add(campoNome);
        add(lblDesc); add(campoDescricao);
        add(lblPreco); add(campoPreco);
        add(lblTarifa); add(campoTarifa);
        add(btnAdd); add(btnUpdate); add(btnDelete); add(btnCancel);
        add(painel);

        setVisible(true);
    }

    private void salvarProduto() {
        try {
            Connection con = ConexaoBD.conectar();
            String sql = "INSERT INTO produtos (nome, descricao, preco, tarifa) VALUES (?,?,?,?)";
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setString(1, campoNome.getText());
            stmt.setString(2, campoDescricao.getText());
            stmt.setDouble(3, Double.parseDouble(campoPreco.getText()));
            stmt.setDouble(4, Double.parseDouble(campoTarifa.getText()));

            stmt.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this, "Produto Adicionado!");
            carregarTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao Adicionar Produto: " + e.getMessage());
        }
    }

    private void atualizarProduto() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um Produto!");
            return;
        }

        int id = Integer.parseInt(tabela.getValueAt(row, 0).toString());

        try {
            Connection con = ConexaoBD.conectar();
            String sql = "UPDATE produtos SET nome=?, descricao=?, preco=?, tarifa=? WHERE id=?";
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setString(1, campoNome.getText());
            stmt.setString(2, campoDescricao.getText());
            stmt.setDouble(3, Double.parseDouble(campoPreco.getText()));
            stmt.setDouble(4, Double.parseDouble(campoTarifa.getText()));
            stmt.setInt(5, id);

            stmt.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this, "Produto Atualizado!");
            carregarTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ap Atualizar: " + e.getMessage());
        }
    }

    private void deletarProduto() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um Produto!");
            return;
        }

        int id = Integer.parseInt(tabela.getValueAt(row, 0).toString());

        try {
            Connection con = ConexaoBD.conectar();
            String sql = "DELETE FROM produtos WHERE id=?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, id);

            stmt.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this, "Produto Deletado!");
            carregarTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao Deletar: " + e.getMessage());
        }
    }

    private void carregarTabela() {
        try {
            Connection con = ConexaoBD.conectar();
            String sql = "SELECT * FROM produtos";
            PreparedStatement stmt = con.prepareStatement(sql);

            ResultSet rs = stmt.executeQuery();
            modelo.setRowCount(0);

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getDouble("tarifa")
                });
            }

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading table: " + e.getMessage());
        }
    }
}
