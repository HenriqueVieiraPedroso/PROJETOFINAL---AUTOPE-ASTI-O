package dao;

import connection.ConexaoDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    /**
     * Lista todos os produtos com dados da montadora.
     * Retorna: id_produto, nome_produto, nome_montadora, valor_custo,
     *          preco_venda (custo*1.4), quantidade_estoque, codigo_referencia
     */
    public static List<Object[]> listarProdutos() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.*, COALESCE(m.nome_montadora, 'N/A') AS nome_montadora " +
                     "FROM produtos p " +
                     "LEFT JOIN montadoras m ON p.id_montadora = m.id_montadora " +
                     "ORDER BY p.codigo_referencia ASC";
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("codigo_referencia"),
                    rs.getString("nome_produto"),
                    rs.getString("nome_montadora"),
                    rs.getDouble("valor_custo"),
                    rs.getDouble("valor_custo") * 1.4,
                    rs.getInt("quantidade_estoque"),
                    rs.getString("id_produto")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Busca produto pelo id_produto.
     * Retorna os mesmos campos de listarProdutos(), ou null.
     */
    public static Object[] buscarProdutoPorId(String idProduto) {
        String sql = "SELECT * FROM produtos WHERE id_produto = ?";
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idProduto);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double custo = rs.getDouble("valor_custo");
                return new Object[]{
                    rs.getString("codigo_referencia"),
                    rs.getString("nome_produto"),
                    "N/A",
                    custo,
                    custo * 1.4,
                    rs.getInt("quantidade_estoque"),
                    rs.getString("id_produto")
                };
            }
        } catch (SQLException e) {
            mostrarErro("buscarProdutoPorId", e);
        }
        return null;
    }

    /**
     * Insere novo produto no estoque.
     * @return true se inserido com sucesso
     */
    public static boolean inserirProduto(String idProduto, int idMontadora,
                                          String nomeProduto, String codigoRef,
                                          String aplicacao, double valorCusto,
                                          int quantidade) {
        String sql = """
            INSERT INTO produtos
              (id_produto, id_montadora, nome_produto, codigo_referencia,
               aplicacao_sugerida, valor_custo, quantidade_estoque)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idProduto);
            ps.setInt(2, idMontadora);
            ps.setString(3, nomeProduto);
            ps.setString(4, codigoRef);
            ps.setString(5, aplicacao);
            ps.setDouble(6, valorCusto);
            ps.setInt(7, quantidade);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            mostrarErro("inserirProduto", e);
            return false;
        }
    }

    /**
     * Atualiza produto existente.
     * @return true se atualizado com sucesso
     */
    public static boolean atualizarProduto(String idProduto, int idMontadora,
                                            String nomeProduto, String codigoRef,
                                            String aplicacao, double valorCusto,
                                            int quantidade) {
        String sql = """
            UPDATE produtos SET
              id_montadora = ?, nome_produto = ?, codigo_referencia = ?,
              aplicacao_sugerida = ?, valor_custo = ?, quantidade_estoque = ?
            WHERE id_produto = ?
            """;
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMontadora);
            ps.setString(2, nomeProduto);
            ps.setString(3, codigoRef);
            ps.setString(4, aplicacao);
            ps.setDouble(5, valorCusto);
            ps.setInt(6, quantidade);
            ps.setString(7, idProduto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("atualizarProduto", e);
            return false;
        }
    }

    /**
     * Remove produto pelo id_produto.
     * @return true se removido com sucesso
     */
    public static boolean removerProduto(String idProduto) {
        String sql = "DELETE FROM produtos WHERE id_produto = ?";
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idProduto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            mostrarErro("removerProduto", e);
            return false;
        }
    }

    private static void mostrarErro(String metodo, SQLException e) {
        System.err.println("[ProdutoDAO:" + metodo + "] " + e.getMessage());
        javax.swing.JOptionPane.showMessageDialog(null,
            "Erro no banco de dados (" + metodo + "):\n" + e.getMessage(),
            "Erro DB", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
