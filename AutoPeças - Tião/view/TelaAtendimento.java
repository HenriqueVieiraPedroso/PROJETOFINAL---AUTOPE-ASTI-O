package view;

import dao.ProdutoDAO;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaAtendimento extends JFrame {

    public TelaAtendimento() {
        setTitle("Autoatendimento - Auto Peças Tião");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(240, 240, 240));

        // titulo
        JLabel lblTitulo = new JLabel("Consulta de Peças - Auto Peças Tião");
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(0, 120, 215));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 30, 0, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // painel central
        JPanel pnlCentral = new JPanel(new BorderLayout(20, 20));
        pnlCentral.setBackground(new Color(240, 240, 240));
        pnlCentral.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // tabela de pecas (sem custo, sem lucro - so preco de venda e qtd)
        String[] colPecas = {"SKU", "Peça", "Montadora", "Preço de Venda", "Disponível", "ID_INTERNO"};
        DefaultTableModel mdlPecas = new DefaultTableModel(colPecas, 0);

        // carrega do banco
        List<Object[]> produtos = ProdutoDAO.listarProdutos();
        if (produtos != null) {
            for (Object[] p : produtos) {
                // p: [0:codigo_ref, 1:nome, 2:montadora, 3:custo, 4:venda, 5:qtd, 6:id_interno]
                String disponivel = (int) p[5] > 0 ? "Sim" : "Não";
                mdlPecas.addRow(new Object[]{
                    p[0], // SKU (Código Referência)
                    p[1], // Peça
                    p[2], // Montadora
                    String.format("R$ %.2f", (double) p[4]), // Preço Venda
                    disponivel,
                    p[6]  // ID Interno
                });
            }
        }

        JTable tblPecas = new JTable(mdlPecas);
        tblPecas.setFont(new Font("Monospaced", Font.PLAIN, 13));
        tblPecas.setRowHeight(30);
        tblPecas.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 13));
        tblPecas.setEnabled(false);
        // Oculta ID_INTERNO
        tblPecas.getColumnModel().getColumn(5).setMinWidth(0);
        tblPecas.getColumnModel().getColumn(5).setMaxWidth(0);
        tblPecas.getColumnModel().getColumn(5).setWidth(0);

        JScrollPane scrollPecas = new JScrollPane(tblPecas);
        scrollPecas.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Catálogo de Peças",
            0, 0,
            new Font("Monospaced", Font.BOLD, 13),
            new Color(0, 120, 215)
        ));

        pnlCentral.add(scrollPecas, BorderLayout.CENTER);

        // painel card lateral - busca
        JPanel pnlCard = new JPanel();
        pnlCard.setLayout(new BoxLayout(pnlCard, BoxLayout.Y_AXIS));
        pnlCard.setBackground(Color.WHITE);
        pnlCard.setPreferredSize(new Dimension(350, 0));
        pnlCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblCardTitulo = new JLabel("Buscar Peça");
        lblCardTitulo.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblCardTitulo.setForeground(new Color(0, 120, 215));
        lblCardTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMontadora = new JLabel("Montadora:");
        lblMontadora.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblMontadora.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbMontadora = new JComboBox<>(new String[]{"Todas"});
        cmbMontadora.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cmbMontadora.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMontadora.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JLabel lblNome = new JLabel("Nome ou SKU:");
        lblNome.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblNome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtBusca = new JTextField();
        txtBusca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtBusca.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtBusca.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnBuscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBuscar.setBackground(new Color(0, 120, 215));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFont(new Font("Monospaced", Font.BOLD, 14));
        btnBuscar.setFocusPainted(false);
        btnBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnLimpar = new JButton("Limpar Filtros");
        btnLimpar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLimpar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLimpar.setBackground(new Color(180, 180, 180));
        btnLimpar.setForeground(Color.WHITE);
        btnLimpar.setFont(new Font("Monospaced", Font.BOLD, 13));
        btnLimpar.setFocusPainted(false);
        btnLimpar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblResultado = new JLabel(" ");
        lblResultado.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblResultado.setForeground(new Color(0, 150, 0));
        lblResultado.setAlignmentX(Component.LEFT_ALIGNMENT);

        // popula o combo de montadoras com os dados do banco
        for (Object[] p : produtos) {
            String mont = p[2].toString();
            boolean jaExiste = false;
            for (int i = 0; i < cmbMontadora.getItemCount(); i++) {
                if (cmbMontadora.getItemAt(i).equals(mont)) { jaExiste = true; break; }
            }
            if (!jaExiste) cmbMontadora.addItem(mont);
        }

        btnBuscar.addActionListener(e -> {
            String filtroNome = txtBusca.getText().toLowerCase().trim();
            String filtroMont = (String) cmbMontadora.getSelectedItem();
            mdlPecas.setRowCount(0);
            int encontrados = 0;
            for (Object[] p : produtos) {
                String disponivel = (int) p[5] > 0 ? "Sim" : "Não";
                boolean nomeOk = filtroNome.isEmpty()
                    || p[0].toString().toLowerCase().contains(filtroNome)
                    || p[1].toString().toLowerCase().contains(filtroNome);
                boolean montOk = "Todas".equals(filtroMont)
                    || p[2].toString().contains(filtroMont);
                if (nomeOk && montOk) {
                    mdlPecas.addRow(new Object[]{
                        p[0], p[1], p[2],
                        String.format("R$ %.2f", (double) p[4]),
                        disponivel
                    });
                    encontrados++;
                }
            }
            lblResultado.setText(encontrados + " peça(s) encontrada(s).");
        });

        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cmbMontadora.setSelectedIndex(0);
            mdlPecas.setRowCount(0);
            for (Object[] p : produtos) {
                String disponivel = (int) p[5] > 0 ? "Sim" : "Não";
                mdlPecas.addRow(new Object[]{
                    p[0], p[1], p[2],
                    String.format("R$ %.2f", (double) p[4]),
                    disponivel
                });
            }
            lblResultado.setText(" ");
        });

        // aviso de somente leitura
        JLabel lblAviso = new JLabel("<html><center>Este terminal é apenas para<br>consulta de preços e disponibilidade.</center></html>");
        lblAviso.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblAviso.setForeground(new Color(150, 150, 150));
        lblAviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblAviso.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        pnlCard.add(lblCardTitulo);
        pnlCard.add(Box.createVerticalStrut(20));
        pnlCard.add(lblMontadora);
        pnlCard.add(Box.createVerticalStrut(5));
        pnlCard.add(cmbMontadora);
        pnlCard.add(Box.createVerticalStrut(15));
        pnlCard.add(lblNome);
        pnlCard.add(Box.createVerticalStrut(5));
        pnlCard.add(txtBusca);
        pnlCard.add(Box.createVerticalStrut(20));
        pnlCard.add(btnBuscar);
        pnlCard.add(Box.createVerticalStrut(8));
        pnlCard.add(btnLimpar);
        pnlCard.add(Box.createVerticalStrut(15));
        pnlCard.add(lblResultado);
        pnlCard.add(Box.createVerticalGlue());
        pnlCard.add(lblAviso);

        pnlCentral.add(pnlCard, BorderLayout.WEST);
        add(pnlCentral, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            TelaAtendimento tela = new TelaAtendimento();
            tela.setVisible(true);
        });
    }
}