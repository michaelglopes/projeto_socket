Projeto de Infraestrutura de Redes: Chat Seguro Multi-cliente
Este projeto consiste em um sistema de mensagens instantâneas distribuído, focado na segurança da camada de transporte e persistência de dados. A aplicação implementa comunicação via Sockets Java protegidos por TLS/SSL e integração com banco de dados PostgreSQL.

Tecnologias Utilizadas
Linguagem: Java (JDK 21 LTS)

Segurança: SSL/TLS com certificados JKS (Java KeyStore)

Banco de Dados: PostgreSQL 17

Driver JDBC: PostgreSQL JDBC Driver 42.7.9

Concorrência: Java Threads e CopyOnWriteArrayList

 Arquitetura do Sistema
1. Camada de Rede e Segurança
A comunicação é estabelecida sobre o protocolo TCP, utilizando a porta 5050. Para garantir a confidencialidade e integridade dos dados, foi implementada uma camada de SSL/TLS.

Handshake: O servidor utiliza um certificado autoassinado para autenticar o nó.

Criptografia: Todo tráfego entre clientes e servidor é cifrado, impedindo a leitura de pacotes via sniffing na rede local (WLAN).

2. Fluxo de Autenticação e Log
O servidor não permite conexões anônimas. O fluxo segue a ordem:

O socket SSL é estabelecido.

O cliente envia credenciais no formato login:senha.

O servidor consulta a tabela usuarios no PostgreSQL.

Independentemente do resultado, uma entrada é gerada na tabela logs_acesso contendo: IP do Cliente, Horário e Status da Tentativa.

3. Gerenciamento de Mensagens (Broadcast)
O servidor mantém uma lista dinâmica de PrintWriters utilizando CopyOnWriteArrayList. Essa escolha técnica visa garantir a Thread-Safety, permitindo que o servidor realize o broadcast de mensagens simultaneamente enquanto novos clientes entram ou saem da lista sem causar exceções de modificação concorrente.

 Estrutura do Banco de Dados
O banco projeto_redes deve conter as seguintes tabelas:

SQL
-- Tabela para histórico de conversa
CREATE TABLE mensagens (
    id SERIAL PRIMARY KEY,
    remetente VARCHAR(50),
    conteudo TEXT,
    data_envio TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela para auditoria de rede
CREATE TABLE logs_acesso (
    id SERIAL PRIMARY KEY,
    login_usuario VARCHAR(50),
    ip_cliente VARCHAR(45),
    data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status_autenticacao VARCHAR(20)
);

-- Criação da tabela de usuários
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    nome_exibicao VARCHAR(100)
);

 Como Executar
Pré-requisitos
Possuir o PostgreSQL instalado e rodando.

Colocar o driver .jar do Postgres na pasta lib.

Garantir que o arquivo meu_keystore.jks esteja na pasta src/certs.

Compilação e Execução
A partir da pasta src:

Servidor:

Bash
javac -cp ".;../lib/postgresql-42.7.9.jar" com/projeto/security/DatabaseManager.java com/projeto/network/ServidorSeguro.java
java -cp ".;../lib/postgresql-42.7.9.jar" com.projeto.network.ServidorSeguro
Cliente:

Bash
javac com/projeto/network/ClienteSeguro.java
java com.projeto.network.ClienteSeguro [IP_DO_SERVIDOR]

 Detalhes de Implementação
Multithreading no Cliente: O cliente utiliza uma thread dedicada para escuta de mensagens do servidor, permitindo que a interface do terminal receba dados em tempo real sem bloquear o input do usuário.

Persistência: Todas as mensagens trafegadas são salvas antes da retransmissão, permitindo futuras auditorias ou carregamento de histórico.