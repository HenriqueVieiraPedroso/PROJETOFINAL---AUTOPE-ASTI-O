package dao;

import connection.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public static boolean finalizarVenda(int idPrevenda, String condicao,
                                          double valorVenda, double valorFinal,
                                          double comissaoVendedor,
                                          String idProduto, int quantidade) {
        String sqlVenda = """
            INSERT INTO vendas_concluidas
              (id_prevenda, condicao_pagamento, valor_venda, valor_final, comissao_vendedor)
            VALUES (?, ?, ?, ?, ?)
            """;
        String sqlEstoque = """
            UPDATE produtos SET quantidade_estoque = quantidade_estoque - ?
            WHERE id_produto = ? AND quantidade_estoque >= ?
            """;
        String sqlStatus = "UPDATE pre_vendas SET status_venda = 'CONCLUIDA' WHERE id_prevenda = ?";

        try (Connection conn = ConexaoDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement psVenda = conn.prepareStatement(sqlVenda);
                psVenda.setInt(1, idPrevenda);
                psVenda.setString(2, condicao);
                psVenda.setDouble(3, valorVenda);
                psVenda.setDouble(4, valorFinal);
                psVenda.setDouble(5, comissaoVendedor);
                psVenda.executeUpdate();

                PreparedStatement psEst = conn.prepareStatement(sqlEstoque);
                psEst.setInt(1, quantidade);
                psEst.setString(2, idProduto);
                psEst.setInt(3, quantidade);
                int linhas = psEst.executeUpdate();
                if (linhas == 0) throw new SQLException("Estoque insuficiente para o produto " + idProduto);

                PreparedStatement psSt = conn.prepareStatement(sqlStatus);
                psSt.setInt(1, idPrevenda);
                psSt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            mostrarErro("finalizarVenda", e);
            return false;
        }
    }

    public static List<Object[]> relatorioComissoes() {
        List<Object[]> lista = new ArrayList<>();
        String sql = """
            SELECT u.username,
                   COUNT(vc.id_venda)          AS qtd_vendas,
                   SUM(vc.valor_final)          AS faturamento,
                   SUM(vc.comissao_vendedor)    AS total_comissao
            FROM vendas_concluidas vc
            JOIN pre_vendas pv ON vc.id_prevenda = pv.id_prevenda
            JOIN usuarios u    ON pv.id_vendedor  = u.id_usuario
            GROUP BY u.id_usuario, u.username
            ORDER BY total_comissao DESC
            """;
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("username"),
                    rs.getInt("qtd_vendas"),
                    rs.getDouble("faturamento"),
                    rs.getDouble("total_comissao")
                });
            }
        } catch (SQLException e) {
            mostrarErro("relatorioComissoes", e);
        }
        return lista;
    }


    public static double[] resumoFinanceiro() {
        String sql = """
            SELECT
              IFNULL(SUM(vc.valor_final), 0)                                     AS faturamento,
              IFNULL(SUM(vc.valor_final - (p.valor_custo * pv.quantidade)), 0)  AS lucro,
              IFNULL(SUM(vc.comissao_vendedor), 0)                               AS comissoes
            FROM vendas_concluidas vc
            JOIN pre_vendas pv ON vc.id_prevenda = pv.id_prevenda
            JOIN produtos p    ON pv.id_produto   = p.id_produto
            """;
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new double[]{
                    rs.getDouble("faturamento"),
                    rs.getDouble("lucro"),
                    rs.getDouble("comissoes")
                };
            }
        } catch (SQLException e) {
            mostrarErro("resumoFinanceiro", e);
        }
        return new double[]{0, 0, 0};
    }

    private static void mostrarErro(String metodo, SQLException e) {
        System.err.println("[VendaDAO:" + metodo + "] " + e.getMessage());
        javax.swing.JOptionPane.showMessageDialog(null,
            "Erro no banco de dados (" + metodo + "):\n" + e.getMessage(),
            "Erro DB", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
