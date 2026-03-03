package com.projeto.security;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/projeto_redes";
    private static final String USER = "postgres";
    private static final String PASS = "mgl2609.";

    public static Connection conectar() throws SQLException {
    try {
        Class.forName("org.postgresql.Driver");
    } catch (ClassNotFoundException e) {
        System.err.println("Driver do PostgreSQL não encontrado na biblioteca!");
    }
    return DriverManager.getConnection(URL, USER, PASS);
    }   

    public static void salvarMensagem(String usuario, String texto) {
        String sql = "INSERT INTO mensagens (remetente, conteudo) VALUES (?, ?)";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuario);
            pstmt.setString(2, texto);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Erro ao persistir mensagem no banco: " + e.getMessage());
        }
    }

    public static boolean validarLogin(String user, String password) {
        String sql = "SELECT * FROM usuarios WHERE login = ? AND senha_hash = ?";
        
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            System.err.println("Erro ao acessar o banco: " + e.getMessage());
            return false;
        }
    }
    
    public static void registrarLogAcesso(String usuario, String ip, String status) {
    String sql = "INSERT INTO logs_acesso (login_usuario, ip_cliente, status_autenticacao) VALUES (?, ?, ?)";
    try (Connection conn = conectar(); 
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, usuario);
        pstmt.setString(2, ip);
        pstmt.setString(3, status);
        pstmt.executeUpdate();
    } catch (Exception e) {
        System.err.println("Erro ao registrar log no banco: " + e.getMessage());
    }
}

}