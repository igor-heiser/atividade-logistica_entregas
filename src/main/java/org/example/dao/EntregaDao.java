package org.example.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.example.db.ConnectionFactory;
import org.example.enums.StatusEntrega;
import org.example.model.Entrega;

public class EntregaDao {
    
    public void gerarEntrega(Entrega entrega) throws SQLException{
        String command = """
                INSERT INTO entrega
                (pedido_id
                , motorista_id
                , data_saida
                , data_entrega
                , status)
                VALUES
                (?,?,?,?,?)
                """;
        try(Connection conn = ConnectionFactory.conectar();
        PreparedStatement stmt = conn.prepareStatement(command)){
            stmt.setInt(1, entrega.getPedido_id());
            stmt.setInt(2, entrega.getMotorista_id());
            stmt.setDate(3, Date.valueOf(entrega.getData_saida()));
            stmt.setDate(4, Date.valueOf(entrega.getData_entrega()));
            stmt.setString(5, entrega.getStatus().name());
            stmt.executeUpdate();
        }
    }

    public void atualizarStatus(int id, StatusEntrega novoStatus) throws SQLException{
        String command = """
                UPDATE entrega
                SET status = ?
                WHERE id = ?
                """;
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(command)){
                stmt.setString(1, novoStatus.name());
                stmt.setInt(2, id);
                stmt.executeUpdate();
        }
    }

    public List<String> listarEntregasClienteMotorista() throws SQLException{
        String sql = """
                SELECT
                e.id AS id_entrega
                , c.id AS cliente
                , c.nome as cliente_nome
                , m.id AS motorista
                , m.nome as motorista_nome
                FROM cliente c
                INNER JOIN
                pedido p
                ON
                c.id = p.cliente_id
                INNER JOIN
                entrega e
                ON
                p.id = e.pedido_id
                INNER JOIN
                motorista m
                ON
                e.motorista_id = m.id
                """;
        List<String> lista = new ArrayList<>();
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql)){
                
                ResultSet rs = stmt.executeQuery();

                while(rs.next()){
                    String id = String.valueOf(rs.getInt("id_entrega"));
                    String cliente_id = String.valueOf(rs.getInt("cliente"));
                    String clienteNome = rs.getString("cliente_nome");
                    String motorista_id = String.valueOf(rs.getInt("motorista"));
                    String motoristaNome = rs.getString("motorista_nome");

                    lista.add(id);
                    lista.add(cliente_id);
                    lista.add(clienteNome);
                    lista.add(motorista_id);
                    lista.add(motoristaNome);
                }
            }
        return lista;
    }

}