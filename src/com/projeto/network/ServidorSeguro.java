package com.projeto.network;

import com.projeto.security.DatabaseManager;
import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.security.KeyStore;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServidorSeguro {
    private static final int PORTA = 5050;

    private static List<PrintWriter> clientesOnline = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        try {
            // KeyStore
            KeyStore ks = KeyStore.getInstance("JKS");
            ks.load(new FileInputStream("certs/meu_keystore.jks"), "123456".toCharArray());

            //KeyManagerFactory
            KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, "123456".toCharArray());

            // SSL/TLS
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(), null, null);

            // Server Socket
            SSLServerSocketFactory ssf = sslContext.getServerSocketFactory();
            SSLServerSocket serverSocket = (SSLServerSocket) ssf.createServerSocket(PORTA);

            System.out.println("[SERVIDOR] Chat Seguro Online e monitorando a porta " + PORTA);

            while (true) {
                SSLSocket cliente = (SSLSocket) serverSocket.accept();
                new Thread(() -> tratarCliente(cliente)).start();
            }
        } catch (Exception e) {
            System.err.println("Erro fatal no servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void tratarCliente(SSLSocket socket) {
        String ipCliente = socket.getInetAddress().getHostAddress();
        
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter saida = new PrintWriter(socket.getOutputStream(), true)) {

            String dados = entrada.readLine();
            
            if (dados != null && dados.contains(":")) {
                String[] partes = dados.split(":");
                String user = partes[0];
                String pass = partes[1];

                if (DatabaseManager.validarLogin(user, pass)) {
                    DatabaseManager.registrarLogAcesso(user, ipCliente, "SUCESSO");
                    
                    saida.println("SUCESSO: Conectado ao chat!");
                    clientesOnline.add(saida); 
                    System.out.println("[LOGIN] Usuário '" + user + "' conectado de " + ipCliente);

                    String msg;
                    while ((msg = entrada.readLine()) != null) {
                        DatabaseManager.salvarMensagem(user, msg);
                        
                        for (PrintWriter outro : clientesOnline) {
                            outro.println(user + ": " + msg);
                        }
                    }
                    clientesOnline.remove(saida);
                    
                } else {
                    DatabaseManager.registrarLogAcesso(user, ipCliente, "FALHA");
                    saida.println("ERRO: Falha na autenticação.");
                    System.out.println("[ALERTA] Tentativa de login negada para: " + user + " em " + ipCliente);
                }
            }
            socket.close();
        } catch (IOException e) {
            System.out.println("[SESSÃO] Conexão encerrada com o cliente " + ipCliente);
        }
    }
}