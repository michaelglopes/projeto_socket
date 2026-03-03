package com.projeto.network;

import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.security.KeyStore;
import java.util.Scanner;

public class ClienteSeguro {
    private static final int PORTA = 5050;

    public static void main(String[] args) {
        String ipServidor = (args.length > 0) ? args[0] : "192.168.100.17";
        
        String senhaKS = "123456";
        String caminhoKS = "certs/meu_keystore.jks";

        try {
            System.out.println("[CLIENTE] Tentando conexão segura em: " + ipServidor + ":" + PORTA);

            KeyStore trustStore = KeyStore.getInstance("JKS");
            File fileKS = new File(caminhoKS);
            
            if (!fileKS.exists()) {
                System.err.println("Erro: Arquivo '" + caminhoKS + "' não encontrado!");
                return;
            }

            try (FileInputStream fis = new FileInputStream(fileKS)) {
                trustStore.load(fis, senhaKS.toCharArray());
            }

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(trustStore);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, tmf.getTrustManagers(), null);

            SSLSocketFactory ssf = sslContext.getSocketFactory();
            SSLSocket socket = (SSLSocket) ssf.createSocket(ipServidor, PORTA);
            
            socket.startHandshake();
            System.out.println("[CLIENTE] Túnel SSL estabelecido com sucesso!");

            PrintWriter saida = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner teclado = new Scanner(System.in);

            System.out.println("\n--- AUTENTICAÇÃO DO CHAT ---");
            System.out.print("Login: ");
            String user = teclado.nextLine();
            System.out.print("Senha: ");
            String pass = teclado.nextLine();
            
            saida.println(user + ":" + pass);

            String authResp = entrada.readLine();
            
            if (authResp != null && authResp.startsWith("SUCESSO")) {
                System.out.println(authResp);

                // THREAD DE ESCUTA
                Thread escutaThread = new Thread(() -> {
                    try {
                        String mensagemRecebida;
                        while ((mensagemRecebida = entrada.readLine()) != null) {
                            System.out.println("\n" + mensagemRecebida);
                            System.out.print("> ");
                        }
                    } catch (IOException e) {
                        System.err.println("\nConexão encerrada pelo servidor.");
                    }
                });
                escutaThread.setDaemon(true);
                escutaThread.start();

                System.out.println("Chat iniciado! Digite sua mensagem e pressione Enter.");
                while (true) {
                    System.out.print("> ");
                    String msgParaEnviar = teclado.nextLine();
                    if (msgParaEnviar.equalsIgnoreCase("sair")) break;
                    saida.println(msgParaEnviar);
                }
            } else {
                System.err.println((authResp != null ? authResp : "Falha na conexão."));
            }

            socket.close();
            System.out.println("Você saiu do chat.");

        } catch (ConnectException e) {
            System.err.println("Erro: Não foi possível alcançar o servidor. Verifique o IP e o Firewall.");
        } catch (SSLHandshakeException e) {
            System.err.println("Erro de Segurança: O certificado SSL é inválido ou a senha está incorreta.");
        } catch (Exception e) {
            System.err.println("Erro inesperado:");
            e.printStackTrace();
        }
    }
}