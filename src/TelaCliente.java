import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.ParseException;

public class TelaCliente extends JFrame {

    private JTextField campoNome, campoEndereco, campoRua;
    private JFormattedTextField campoNascimento, campoCPF;
    private JTable tabela;
    private DefaultTableModel modelo;
    private int idSelecionado = -1;

    public TelaCliente() {
        setTitle("Cadastro de Cliente");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                new TelaEscolha();
                dispose();
            }
        });

        JLabel titulo = new JLabel("Cadastro de Cliente");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBounds(250, 10, 300, 30);
        add(titulo);

        JLabel lblNome = new JLabel("Nome Completo:");
        lblNome.setBounds(20, 70, 120, 25);
        add(lblNome);

        campoNome = new JTextField();
        campoNome.setBounds(150, 70, 200, 25);
        add(campoNome);

        JLabel lblNascimento = new JLabel("Nascimento:");
        lblNascimento.setBounds(20, 110, 120, 25);
        add(lblNascimento);

        // MÁSCARA DATA
        try {
            MaskFormatter maskData = new MaskFormatter("##/##/####");
            maskData.setPlaceholderCharacter('_');
            campoNascimento = new JFormattedTextField(maskData);
        } catch (ParseException e) {
            campoNascimento = new JFormattedTextField();
        }
        campoNascimento.setBounds(150, 110, 200, 25);
        add(campoNascimento);

        JLabel lblCPF = new JLabel("CPF:");
        lblCPF.setBounds(20, 150, 120, 25);
        add(lblCPF);

        // MÁSCARA CPF
        try {
            MaskFormatter maskCPF = new MaskFormatter("###.###.###-##");
            maskCPF.setPlaceholderCharacter('_');
            campoCPF = new JFormattedTextField(maskCPF);
        } catch (ParseException e) {
            campoCPF = new JFormattedTextField();
        }
        campoCPF.setBounds(150, 150, 200, 25);
        add(campoCPF);

        JLabel lblEndereco = new JLabel("Endereço:");
        lblEndereco.setBounds(20, 190, 120, 25);
        add(lblEndereco);

        campoEndereco = new JTextField();
        campoEndereco.setBounds(150, 190, 200, 25);
        add(campoEndereco);

        JLabel lblRua = new JLabel("Rua:");
        lblRua.setBounds(20, 230, 120, 25);
        add(lblRua);

        campoRua = new JTextField();
        campoRua.setBounds(150, 230, 200, 25);
        add(campoRua);

        JButton btnSalvar = new JButton("Cadastrar");
        btnSalvar.setBounds(20, 280, 120, 30);
        add(btnSalvar);

        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.setBounds(135, 280, 120, 30);
        add(btnAtualizar);

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setBounds(250, 280, 120, 30);
        add(btnExcluir);

        modelo = new DefaultTableModel(new String[]{"ID", "Nome", "Nascimento", "CPF", "Endereço", "Rua"}, 0);
        tabela = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(380, 70, 330, 360);
        add(scroll);

        carregarClientes();

        btnSalvar.addActionListener(e -> salvarCliente());
        btnAtualizar.addActionListener(e -> atualizarCliente());
        btnExcluir.addActionListener(e -> excluirCliente());

        tabela.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int linha = tabela.getSelectedRow();
                idSelecionado = Integer.parseInt(modelo.getValueAt(linha, 0).toString());

                campoNome.setText(modelo.getValueAt(linha, 1).toString());
                campoNascimento.setText(modelo.getValueAt(linha, 2).toString());
                campoCPF.setText(modelo.getValueAt(linha, 3).toString());
                campoEndereco.setText(modelo.getValueAt(linha, 4).toString());
                campoRua.setText(modelo.getValueAt(linha, 5).toString());
            }
        });

        setVisible(true);
    }

    private void carregarClientes() {
        modelo.setRowCount(0);
        try (Connection con = ConexaoBD.conectar();
             PreparedStatement stmt = con.prepareStatement("SELECT * FROM clientes");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nome_completo"),
                        rs.getString("nascimento"),
                        rs.getString("cpf"),
                        rs.getString("endereco"),
                        rs.getString("rua")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar: " + e.getMessage());
        }
    }

    private void salvarCliente() {
        try (Connection con = ConexaoBD.conectar()) {

            String sql = "INSERT INTO clientes (nome_completo, nascimento, cpf, endereco, rua) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setString(1, campoNome.getText());
            stmt.setString(2, campoNascimento.getText());
            stmt.setString(3, campoCPF.getText());
            stmt.setString(4, campoEndereco.getText());
            stmt.setString(5, campoRua.getText());

            stmt.executeUpdate();
            carregarClientes();
            limparCampos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao salvar cliente: " + e.getMessage());
        }
    }

    private void atualizarCliente() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(null, "Selecione um cliente primeiro!");
            return;
        }

        try (Connection con = ConexaoBD.conectar()) {

            String sql = "UPDATE clientes SET nome_completo=?, nascimento=?, cpf=?, endereco=?, rua=? WHERE id=?";
            PreparedStatement stmt = con.prepareStatement(sql);

            stmt.setString(1, campoNome.getText());
            stmt.setString(2, campoNascimento.getText());
            stmt.setString(3, campoCPF.getText());
            stmt.setString(4, campoEndereco.getText());
            stmt.setString(5, campoRua.getText());
            stmt.setInt(6, idSelecionado);

            stmt.executeUpdate();
            carregarClientes();
            limparCampos();
            idSelecionado = -1;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar: " + e.getMessage());
        }
    }

    private void excluirCliente() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(null, "Selecione um cliente primeiro!");
            return;
        }

        try (Connection con = ConexaoBD.conectar()) {

            String sql = "DELETE FROM clientes WHERE id=?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, idSelecionado);
            stmt.executeUpdate();

            carregarClientes();
            limparCampos();
            idSelecionado = -1;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao excluir: " + e.getMessage());
        }
    }

    private void limparCampos() {
        campoNome.setText("");
        campoNascimento.setText("");
        campoCPF.setText("");
        campoEndereco.setText("");
        campoRua.setText("");
    }
}
