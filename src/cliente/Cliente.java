package cliente;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

import static ui.TabuleiroUI.imprimirTabuleiro;

public class Cliente {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        

        // Configuração de conexão
        System.out.print("Digite o IP do Servidor (ex: 192.168.0.10 ou localhost): ");
        String ipServidor = sc.nextLine();
        int porta = 12345;

        try {
            System.out.println("Conectando ao servidor...");
            Socket socket = new Socket(ipServidor, porta);

            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream saida = new DataOutputStream(socket.getOutputStream());

            // Recebe o símbolo (X ou O)
            String comandoInicial = entrada.readUTF();

            if (comandoInicial.equals("ESCOLHER_SIMBOLO")) {
                System.out.println("--- CONFIGURAÇÃO ---");
                System.out.println("1. ( X )");
                System.out.println("2. ( O )");
                System.out.print("Escolha seu símbolo: ");
                byte op = sc.nextByte();
                saida.writeByte(op);
            } else {
                // Caso receba "AGUARDANDO_OPONENTE" ou qualquer outra coisa
                System.out.println("\nOponente está escolhendo o símbolo... aguarde.");
            }

            // Agora recebe a confirmação final de qual símbolo você ficou
            char meuSimbolo = entrada.readChar();
            System.out.println("\nO jogo começou! Você é o jogador: " + meuSimbolo);

            boolean jogoAtivo = true;

            while (jogoAtivo) {
                // Receber o estado do tabuleiro ou mensagem de fim
                String dadosServidor = entrada.readUTF();

                // Se a mensagem começar com "FIM", o jogo acabou
                if (dadosServidor.startsWith("FIM")) {
                    System.out.println("\n***************************");
                    System.out.println(dadosServidor.substring(4));
                    System.out.println("***************************");
                    break;
                }

                // Se não for fim, os dados são o mapa do tabuleiro (String de 9 chars)
                imprimirTabuleiro(dadosServidor);

                // Receber do servidor se é a minha vez de jogar
                boolean minhaVez = entrada.readBoolean();

                if (minhaVez) {
                    System.out.print("\nSUA VEZ (" + meuSimbolo + ")! Digite a posição (1-9): ");
                    int pos = sc.nextInt();

                    // Enviar a jogada para o servidor
                    saida.writeInt(pos);
                } else {
                    System.out.println("\nAguardando a jogada do oponente...");
                }
            }

            System.out.println("Desconectando...");
            socket.close();
            sc.close();

        } catch (IOException e) {
            System.err.println("Erro de conexão: " + e.getMessage());
        }
    }

}
