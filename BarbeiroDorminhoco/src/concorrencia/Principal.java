package concorrencia;

import javax.swing.UIManager;

/**
 * Classe principal de inicialização da simulação do Barbeiro Dorminhoco.
 * Configura o Look and Feel do sistema operacional para a interface gráfica,
 * instancia a Barbearia monitor, inicia a thread do Barbeiro e abre a
 * BarbeariaTela (Swing GUI) permitindo controle interativo e visualização.
 */
public class Principal {
    /**
     * Ponto de entrada da aplicação.
     * 
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Configura o Look and Feel nativo do sistema para a interface Swing
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Caso ocorra falha, prossegue com o Look and Feel padrão do Java
        }

        // Inicializa a barbearia compartilhada com 5 cadeiras de espera
        Barbearia barbearia = new Barbearia(5);

        // Inicializa e inicia a thread daemon do Barbeiro
        Barbeiro barbeiro = new Barbeiro(barbearia);
        Thread threadBarbeiro = new Thread(barbeiro, "Thread-Barbeiro");
        threadBarbeiro.setDaemon(true); // Garante que a thread encerre ao fechar a janela GUI
        threadBarbeiro.start();

        // Inicia a Interface Gráfica de forma segura na Event Dispatch Thread (EDT)
        java.awt.EventQueue.invokeLater(() -> {
            BarbeariaTela tela = new BarbeariaTela(barbearia);
            tela.setVisible(true);
        });
    }
}
