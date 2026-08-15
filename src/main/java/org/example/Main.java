package org.example;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

import org.example.dao.ClienteDao;
import org.example.dao.EntregaDao;
import org.example.dao.HistoricoEntregaDao;
import org.example.dao.MotoristaDao;
import org.example.dao.PedidoDao;
import org.example.dao.RelatorioDao;
import org.example.enums.StatusEntrega;
import org.example.enums.StatusPedido;
import org.example.model.Cliente;
import org.example.model.Entrega;
import org.example.model.HistoricoEntrega;
import org.example.model.Motorista;
import org.example.model.Pedido;

public class Main {

    private static Scanner SC = new Scanner(System.in);
    public static void main(String[] args) {
       inicio();
    }

    public static void inicio(){

        int opcao;

        do{
            System.out.println("""
                \n---------------- Logística Entregas ----------------
                1 - Cadastrar cliente
                2 - Cadastrar motorista
                3 - Criar Pedido
                4 - Atribuir Pedido a Motorista (Gerar Entrega)
                5 - Registrar Evento de Entrega (Histórico)
                6 - Atualizar Status da Entrega
                7 - Listar Todas as Entregas com Cliente e Motorista
                8 - Relatório: Total de Entregas por Motorista
                9 - Relatório: Clientes com Maior Volume Entregue
                10 - Relatório: Pedidos Pendentes por Estado
                11 - Relatório: Entregas Atrasadas por Cidade
                12 - Buscar Pedido por CPF/CNPJ do Cliente
                0 - Sair
                    """);

        System.out.print("Digite uma opção: ");
        opcao = SC.nextInt();
        SC.nextLine();

        switch (opcao) {
            case 1 -> cadastrarCliente();
            case 2 -> cadastrarMotorista();
            case 3 -> criarPedido();    
            case 4 -> gerarEntrega();
            case 5 -> gerarEventoEntrega();
            case 6 -> atualizarStatusEntrega();
            case 7 -> listarEntregasClienteMotorista();
            case 8 -> listarEntregasMotorista();
            case 9 -> clientesMaiorVolumeEntregue();
            case 10 -> pedidosPendentesEstados();
            case 11 -> entregasAtrasadasCidade();
            case 0 -> System.out.println("Encerrando sistema...");
            default -> System.out.println("Opção inválida! Tente novamente.");
            }

        }while(opcao != 0);
    }

    public static void cadastrarCliente(){
        System.out.println("\n------ Cadastrar cliente ------");
        System.out.print("Digite o nome: ");
        String nome = SC.nextLine();

        System.out.print("Digite o CPF/CNPJ: ");
        String cpf_cnpj = SC.nextLine();

        System.out.print("Digite o endereço: ");
        String endereco = SC.nextLine();

        System.out.print("Digite a cidade: ");
        String cidade = SC.nextLine();

        System.out.print("Digite o estado: ");
        String estado = SC.nextLine();

        var cliente = new Cliente(0, nome, cpf_cnpj, endereco, cidade, estado);
        var classDao = new ClienteDao();

        try{
            classDao.salvar(cliente);
            System.out.println("\nCliente cadastrado com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void cadastrarMotorista(){
        System.out.println("\n------ Cadastrar motorista ------");
        System.out.print("Digite o nome: ");
        String nome = SC.nextLine();

        System.out.print("Digite a CNH: ");
        String cnh = SC.nextLine();

        System.out.print("Digite o veículo: ");
        String veiculo = SC.nextLine();

        System.out.print("Digite a cidade base: ");
        String cidade_base = SC.nextLine();

        var motorista = new Motorista(0, nome, cnh, veiculo, cidade_base);
        var motoristaDao = new MotoristaDao ();

        try{
            motoristaDao.salvar(motorista);
            System.out.println("\nMotorista cadastrado com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void criarPedido(){
        try {
            System.out.println(ClienteDao.listar());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.print("Digite o ID do cliente: ");
        int clienteId = SC.nextInt();
        SC.nextLine();

        System.out.print("Digite o volume(em metros cúbicos): ");
        double volume_m3 = SC.nextDouble();

        System.out.print("Digite o peso(Ex: 45,6): ");
        double peso_kg = SC.nextDouble();

        var pedido = new Pedido(0, clienteId, LocalDate.now(), volume_m3, peso_kg, StatusPedido.PENDENTE);
        var pedidoDao = new PedidoDao();

        try{
            pedidoDao.criarPedido(pedido);
            System.out.println("Pedido criado com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void gerarEntrega(){
        System.out.println("ID do pedido: ");
        int idPedido = SC.nextInt();
        SC.nextLine();

        System.out.println("ID do motorista: ");
        int idMotorista = SC.nextInt();
        SC.nextLine();

        var entrega = new Entrega(0, idPedido, idMotorista, LocalDate.now(), LocalDate.now(), StatusEntrega.EM_ROTA);
        var entregaDao = new EntregaDao();

        try{
            entregaDao.gerarEntrega(entrega);
            System.out.println("Entrega gerada com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
        
    }

    public static void gerarEventoEntrega(){
        System.out.print("Digite o ID da entrega: ");
        int idEntrega = SC.nextInt();
        SC.nextLine();

        System.out.print("Digite a descrição: ");
        String descricao = SC.nextLine();

        var historicoEntrega = new HistoricoEntrega(0, idEntrega, LocalDate.now(), descricao);
        var historicoEntregaDao = new HistoricoEntregaDao();

        try {
            historicoEntregaDao.registrarEvento(historicoEntrega);
            System.out.println("Evento da entrega registrado com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void atualizarStatusEntrega(){
        System.out.print("Digite o ID da entrega: ");
        int idEntrega = SC.nextInt();
        SC.nextLine();

        System.out.println("Status possíveis:");
        System.out.println("1 - EM_ROTA");
        System.out.println("2 - ENTREGUE");
        System.out.println("3 - ATRASADA");
        System.out.print("Escolha uma opção: ");
        int opcaoStatus = SC.nextInt();
        SC.nextLine();

        StatusEntrega novoStatus = null;

        if(opcaoStatus == 1) {
            novoStatus = StatusEntrega.EM_ROTA;
        }else if(opcaoStatus == 2) {
            novoStatus = StatusEntrega.ENTREGUE;
        }else if(opcaoStatus == 3) {
            novoStatus = StatusEntrega.ATRASADA;
        }else{
            System.out.println("Opção inválida");
        }

        var entregaDao = new EntregaDao();

        try{
            entregaDao.atualizarStatus(idEntrega, novoStatus);
            System.out.println("Status da entrega atualizado com sucesso!");
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void listarEntregasClienteMotorista(){
        EntregaDao entregaDao = new EntregaDao();
        try {
            entregaDao.listarEntregasClienteMotorista();
        } catch(SQLException e) {
            e.printStackTrace();
        }
        
    }

    public static void listarEntregasMotorista(){
        RelatorioDao relatorioDao = new RelatorioDao();
        try{
            System.out.println(relatorioDao.listarEntregasMotorista());
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void clientesMaiorVolumeEntregue(){
        RelatorioDao relatorioDao = new RelatorioDao();
        try{
            System.out.println(relatorioDao.listarClientesMaiorVolumeEntregue());
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void pedidosPendentesEstados(){
        RelatorioDao relatorioDao = new RelatorioDao();
        try{
            System.out.println(relatorioDao.listarPedidosPendentesEstados());
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void entregasAtrasadasCidade(){
        RelatorioDao relatorioDao = new RelatorioDao();
        try{
            System.out.println(relatorioDao.listarEntregasAtrasadasCidade());
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
}