package view;

import dao.ProdutoDAO;
import dao.PreVendaDAO;
import model.SessionManager;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TelaVendedor extends JFrame {

    // Catálogo (sem custo — segurança: custo só visível ao gerente)
    private String[] colCatalogo = {"SKU", "Peça", "Montadora", "Preço Venda", "Estoque", "ID_INTERNO"};
    private DefaultTableModel mdlCatalogo = new DefaultTableModel(colCatalogo, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable tblCatalogo = new JTable(mdlCatalogo);
    private TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(mdlCatalogo);

    // Orçamento (pré-venda)
    private String[] colOrcamento = {"ID", "SKU", "Peça", "Montadora", "Preço Unit.", "Qtd", "Subtotal", "ID_INTERNO"};
    private DefaultTableModel mdlOrcamento = new DefaultTableModel(colOrcamento, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable tblOrcamento = new JTable(mdlOrcamento);

    private JTextField txtBuscaSKU  = new JTextField();
    private JTextField txtQtd       = new JTextField();
    private JLabel     lblTotal      = new JLabel("Total do Orçamento: R$ 0,00");

    public TelaVendedor() {
        setTitle("Vendedor - Auto Peças Tião");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 240, 240));

        // Topo
        JPanel pnlTopo = new JPanel(new BorderLayout());
        pnlTopo.setBackground(new Color(240, 240, 240));
        pnlTopo.setBorder(BorderFactory.createEmptyBorder(20, 30, 0, 20));

        JLabel lblTitulo = new JLabel("Orçamento / Pré-Venda");
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(0, 120, 215));

        String nomeVendedor = model.SessionManager.getInstance().getUsuarioLogado() != null
            ? model.SessionManager.getInstance().getUsuarioLogado().getUsername() : "vendedor";
        JLabel lblUsuario = new JLabel("Olá, " + nomeVendedor + "  |  Perfil: Vendedor");
        lblUsuario.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblUsuario.setForeground(Color.GRAY);

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(new Color(200, 50, 50));
        btnSair.setForeground(Color.WHITE);
        btnSair.setFont(new Font("Monospaced", Font.BOLD, 12));
        btnSair.setBorderPainted(false);
        btnSair.setFocusPainted(false);
        btnSair.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSair.addActionListener(e -> { dispose(); new TelaLogin().setVisible(true); });

        JPanel pnlTopoDir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlTopoDir.setBackground(new Color(240, 240, 240));
        pnlTopoDir.add(lblUsuario);
        pnlTopoDir.add(btnSair);

        pnlTopo.add(lblTitulo, BorderLayout.WEST);
        pnlTopo.add(pnlTopoDir, BorderLayout.EAST);
        add(pnlTopo, BorderLayout.NORTH);

        // Painel lateral esquerdo
        JPanel pnlCard = new JPanel();
        pnlCard.setLayout(new BoxLayout(pnlCard, BoxLayout.Y_AXIS));
        pnlCard.setBackground(Color.WHITE);
        pnlCard.setPreferredSize(new Dimension(350, 0));
        pnlCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Busca no catálogo
        pnlCard.add(rotulo("Buscar por Nome ou SKU:"));
        pnlCard.add(Box.createVerticalStrut(5));
        txtBuscaSKU.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtBuscaSKU.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtBuscaSKU.setFont(new Font("Monospaced", Font.PLAIN, 14));
        pnlCard.add(txtBuscaSKU);
        pnlCard.add(Box.createVerticalStrut(5));

        txtBuscaSKU.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filtrar() {
                String t = txtBuscaSKU.getText().trim();
                sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + t, 0, 1));
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });

        JButton btnLimparBusca = criarBotao("Limpar Busca", new Color(150, 150, 150));
        btnLimparBusca.addActionListener(e -> { txtBuscaSKU.setText(""); sorter.setRowFilter(null); });
        pnlCard.add(btnLimparBusca);
        pnlCard.add(Box.createVerticalStrut(20));

        // Adicionar ao orçamento
        pnlCard.add(rotuloCinza("── Adicionar ao Orçamento ──"));
        pnlCard.add(Box.createVerticalStrut(10));
        pnlCard.add(rotulo("Quantidade:"));
        pnlCard.add(Box.createVerticalStrut(5));
        txtQtd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtQtd.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtQtd.setFont(new Font("Monospaced", Font.PLAIN, 14));
        pnlCard.add(txtQtd);
        pnlCard.add(Box.createVerticalStrut(10));

        JButton btnAdicionar = criarBotao("Adicionar Item Selecionado", new Color(0, 180, 80));
        JButton btnRemover   = criarBotao("Remover do Orçamento", new Color(200, 50, 50));
        JButton btnCancelar  = criarBotao("Cancelar Orçamento", Color.GRAY);

        pnlCard.add(btnAdicionar);
        pnlCard.add(Box.createVerticalStrut(8));
        pnlCard.add(btnRemover);
        pnlCard.add(Box.createVerticalStrut(8));
        pnlCard.add(btnCancelar);
        pnlCard.add(Box.createVerticalStrut(20));

        lblTotal.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblTotal.setForeground(new Color(0, 130, 0));
        lblTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlCard.add(lblTotal);
        pnlCard.add(Box.createVerticalStrut(20));

        JButton btnEnviarCaixa = criarBotao("Enviar ao Caixa ✓", new Color(0, 100, 200));
        btnEnviarCaixa.setFont(new Font("Monospaced", Font.BOLD, 15));
        pnlCard.add(btnEnviarCaixa);

        add(pnlCard, BorderLayout.WEST);

        // Painel central com as duas tabelas
        JPanel pnlCentral = new JPanel(new GridLayout(2, 1, 0, 10));
        pnlCentral.setBackground(new Color(240, 240, 240));
        pnlCentral.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

        tblCatalogo.setFont(new Font("Monospaced", Font.PLAIN, 13));
        tblCatalogo.setRowHeight(28);
        tblCatalogo.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 13));
        tblCatalogo.setRowSorter(sorter);
        tblCatalogo.setSelectionBackground(new Color(180, 215, 255));
        tblCatalogo.getColumnModel().getColumn(5).setMinWidth(0);
        tblCatalogo.getColumnModel().getColumn(5).setMaxWidth(0);
        tblCatalogo.getColumnModel().getColumn(5).setWidth(0);

        tblOrcamento.setFont(new Font("Monospaced", Font.PLAIN, 13));
        tblOrcamento.setRowHeight(28);
        tblOrcamento.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 13));
        tblOrcamento.setSelectionBackground(new Color(255, 220, 180));
        tblOrcamento.getColumnModel().getColumn(7).setMinWidth(0);
        tblOrcamento.getColumnModel().getColumn(7).setMaxWidth(0);
        tblOrcamento.getColumnModel().getColumn(7).setWidth(0);

        pnlCentral.add(painelTabela("Catálogo de Peças", tblCatalogo));
        pnlCentral.add(painelTabela("Orçamento Atual (Pré-Venda)", tblOrcamento));
        add(pnlCentral, BorderLayout.CENTER);

        // --- Ações ---

        // Adicionar item selecionado no catálogo ao orçamento
        btnAdicionar.addActionListener(e -> {
            int linha = tblCatalogo.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma peça no catálogo!"); return;
            }
            if (txtQtd.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe a quantidade!"); return;
            }
            try {
                int qtd = Integer.parseInt(txtQtd.getText().trim());
                if (qtd <= 0) throw new NumberFormatException();

                int modeloLinha = tblCatalogo.convertRowIndexToModel(linha);
                String sku      = mdlCatalogo.getValueAt(modeloLinha, 0).toString();
                String peca     = mdlCatalogo.getValueAt(modeloLinha, 1).toString();
                String mont     = mdlCatalogo.getValueAt(modeloLinha, 2).toString();
                double preco    = Double.parseDouble(
                    mdlCatalogo.getValueAt(modeloLinha, 3).toString()
                        .replace("R$ ", "").replace(",", "."));
                int estoque = Integer.parseInt(mdlCatalogo.getValueAt(modeloLinha, 4).toString());
                String idProd = mdlCatalogo.getValueAt(modeloLinha, 5).toString();

                if (qtd > estoque) {
                    JOptionPane.showMessageDialog(this,
                        "Quantidade solicitada (" + qtd + ") maior que o estoque (" + estoque + ")!");
                    return;
                }

                // Adiciona na tabela local primeiro (não grava no banco ainda para permitir cancelar)
                mdlOrcamento.addRow(new Object[]{
                    "Novo", sku, peca, mont,
                    String.format("R$ %.2f", preco),
                    qtd,
                    String.format("R$ %.2f", preco * qtd),
                    idProd
                });
                txtQtd.setText("");
                atualizarTotal();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantidade inválida!");
            }
        });

        // Remover item do orçamento local
        btnRemover.addActionListener(e -> {
            int linha = tblOrcamento.getSelectedRow();
            if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um item do orçamento!"); return; }
            mdlOrcamento.removeRow(linha);
            atualizarTotal();
        });

        // Cancelar orçamento inteiro
        btnCancelar.addActionListener(e -> {
            if (mdlOrcamento.getRowCount() == 0) return;
            int r = JOptionPane.showConfirmDialog(this, "Cancelar todo o orçamento?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                mdlOrcamento.setRowCount(0);
                atualizarTotal();
            }
        });

        // Enviar ao caixa — Grava todos os itens no banco com o mesmo id_orcamento
        btnEnviarCaixa.addActionListener(e -> {
            if (mdlOrcamento.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Orçamento vazio!"); return;
            }
            
            int idVendedor = SessionManager.getInstance().getUsuarioLogado().getIdUsuario();
            int idOrcamento = PreVendaDAO.gerarNovoIdOrcamento();
            
            boolean sucesso = true;
            for (int i = 0; i < mdlOrcamento.getRowCount(); i++) {
                String idProd = mdlOrcamento.getValueAt(i, 7).toString();
                int qtd = Integer.parseInt(mdlOrcamento.getValueAt(i, 5).toString());
                if (PreVendaDAO.inserirPreVenda(idVendedor, idProd, qtd, idOrcamento) == -1) {
                    sucesso = false;
                    break;
                }
            }
            
            if (sucesso) {
                JOptionPane.showMessageDialog(this,
                    "Orçamento #" + idOrcamento + " enviado ao caixa!\n" + mdlOrcamento.getRowCount() + " item(s) registrado(s).",
                    "Enviado", JOptionPane.INFORMATION_MESSAGE);
                mdlOrcamento.setRowCount(0);
                atualizarTotal();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao registrar orçamento no banco!", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Carregar catálogo do banco
        carregarCatalogo();
    }

    private void carregarCatalogo() {
        mdlCatalogo.setRowCount(0);
        List<Object[]> produtos = ProdutoDAO.listarProdutos();
        if (produtos != null) {
            for (Object[] p : produtos) {
                mdlCatalogo.addRow(new Object[]{
                    p[0], // SKU
                    p[1], // Peça
                    p[2], // Montadora
                    String.format("R$ %.2f", (double) p[4]), // Venda
                    p[5], // Qtd
                    p[6]  // ID Interno
                });
            }
        }
    }

    private void atualizarTotal() {
        double total = 0;
        for (int i = 0; i < mdlOrcamento.getRowCount(); i++) {
            total += Double.parseDouble(
                mdlOrcamento.getValueAt(i, 6).toString().replace("R$ ", "").replace(",", "."));
        }
        lblTotal.setText(String.format("Total do Orçamento: R$ %.2f", total));
    }

    private JPanel painelTabela(String titulo, JTable tabela) {
        JPanel pnl = new JPanel(new BorderLayout(5, 5));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 13));
        lbl.setForeground(new Color(0, 120, 215));
        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return pnl;
    }

    private JButton criarBotao(String texto, Color cor) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel rotulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 13));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel rotuloCinza(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 100, 100));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new TelaVendedor().setVisible(true));
    }
}
