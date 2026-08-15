package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.example.db.ConnectionFactory;
import org.example.model.Cliente;

public class ClienteDao {
    
    public void salvar(Cliente cliente) throws SQLException{
        String command = """
                INSERT INTO cliente
                (nome, cpf_cnpj, endereco, cidade, estado)
                VALUES
                (?,?,?,?,?)
                """;

        try(Connection conn = ConnectionFactory.conectar();
        PreparedStatement stmt = conn.prepareStatement(command)){
            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf_cnpj());
            stmt.setString(3, cliente.getEndereco());
            stmt.setString(4, cliente.getCidade());
            stmt.setString(5, cliente.getEstado());
            stmt.executeUpdate();
        }
    }

    public static List<Cliente> listar() throws SQLException{
        String query = """
                SELECT
                id
                , nome
                , cpf_cnpj
                , endereco
                , cidade
                , estado
                FROM cliente
                """;
                
        List<Cliente> listaClientes = new ArrayList<>();

        try(Connection conn = ConnectionFactory.conectar();
        PreparedStatement stmt = conn.prepareStatement(query)){
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String cpf_cnpj = rs.getString("cpf_cnpj");
                String endereco = rs.getString("endereco");
                String cidade = rs.getString("cidade");
                String estado = rs.getString("estado");

                var cliente = new Cliente(id, nome, cpf_cnpj, endereco, cidade, estado);
                listaClientes.add(cliente);
            }
            return listaClientes;
        }
    }        

}