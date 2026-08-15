package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.naming.spi.DirStateFactory.Result;

import org.example.db.ConnectionFactory;

public class RelatorioDao {
    
    public List<String> listarEntregasMotorista() throws SQLException {
        String sql = """
                SELECT
                m.id
                , m.nome
                , COUNT(e.id) AS total_entregas
                FROM
                motorista m
                LEFT JOIN
                entrega e
                ON
                m.id = e.motorista_id
                GROUP BY
                m.id
                , m.nome
                """;
        
        List<String> lista = new ArrayList<>();
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql)){

                ResultSet rs = stmt.executeQuery();

                while(rs.next()){
                    String id = String.valueOf(rs.getInt("id"));
                    String nome = rs.getString("nome");
                    String total = String.valueOf(rs.getInt("total_entregas"));

                    lista.add(id);
                    lista.add(nome);
                    lista.add(total);
                }
            }
        return lista;
    }

    public List<String> listarClientesMaiorVolumeEntregue() throws SQLException{
        String sql = """
                SELECT
                c.id AS id_cliente
                , c.nome AS cliente
                , SUM(p.volume_m3) AS volume_total_entregue
                FROM cliente c
                INNER JOIN
                pedido p
                ON
                c.id = p.cliente_id
                INNER JOIN
                entrega e
                ON
                p.id = e.pedido_id
                WHERE
                e.status = 'ENTREGUE'
                GROUP BY
                id_cliente
                , cliente
                ORDER BY
                volume_total_entregue
                DESC
                """;
        List<String> lista = new ArrayList<>();
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql)){

                ResultSet rs = stmt.executeQuery();

                while(rs.next()){
                    String id = String.valueOf(rs.getInt("id_cliente"));
                    String nome = rs.getString("cliente");
                    String volume_total_entregue = String.valueOf(rs.getInt("volume_total_entregue"));

                    lista.add(id);
                    lista.add(nome);
                    lista.add(volume_total_entregue);
                }
            }
        return lista;
    }

    public List<String> listarPedidosPendentesEstados() throws SQLException {
        String sql = """
                SELECT
                c.estado AS estado
                , COUNT(p.id) AS total_pendentes
                FROM cliente c
                INNER JOIN
                pedido p
                ON
                c.id = p.cliente_id
                WHERE
                p.status = 'PENDENTE'
                GROUP BY
                estado
                """;
        List<String> lista = new ArrayList<>();
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql)){

                ResultSet rs = stmt.executeQuery();

                while(rs.next()){
                    String estado = rs.getString("estado");
                    String total_pendentes = String.valueOf(rs.getInt("total_pendentes"));

                    lista.add(estado);
                    lista.add(total_pendentes);
                }
            }
        return lista;
    }

    public List<String> listarEntregasAtrasadasCidade() throws SQLException{
        String sql = """
                SELECT
                c.cidade AS cidade
                , COUNT(e.id) AS total_entregas_atrasadas
                FROM
                entrega e
                INNER JOIN
                pedido p
                ON
                e.pedido_id = p.id
                INNER JOIN
                cliente c
                ON
                p.cliente_id = c.id
                WHERE e.status = 'ATRASADA'
                GROUP BY
                cidade
                ORDER BY
                total_entregas_atrasadas
                DESC
                """;
        List<String> lista = new ArrayList<>();
        try(Connection conn = ConnectionFactory.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql)){

                ResultSet rs = stmt.executeQuery();

                while(rs.next()){
                    String cidade = rs.getString("cidade");
                    String total = String.valueOf(rs.getInt("total_entregas_atrasadas"));

                    lista.add(cidade);
                    lista.add(total);
                }
            }
        return lista;
    }
}