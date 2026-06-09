package concorrencia;

import java.util.Random;

/**
 * Representa a thread do Barbeiro na simulação do Barbeiro Dorminhoco.
 * O barbeiro passa a vida em loop: tenta chamar o próximo cliente. Se não
 * houver ninguém na fila, ele dorme. Quando chega um cliente, ele acorda,
 * corta o cabelo (simulado por uma espera aleatória fora do monitor) e
 * finaliza o atendimento, liberando a cadeira para o próximo.
 */
public class Barbeiro implements Runnable {
    private final Barbearia barbearia;
    private final Random random;

    /**
     * Construtor da classe Barbeiro.
     * 
     * @param barbearia Instância da barbearia onde o barbeiro trabalha.
     */
    public Barbeiro(Barbearia barbearia) {
        this.barbearia = barbearia;
        this.random = new Random();
    }

    /**
     * Ciclo de vida da thread do barbeiro.
     * Continuamente tenta atender o próximo cliente. Se a barbearia estiver vazia,
     * o método chamarProximoCliente() bloqueia a thread, simulando o sono do barbeiro.
     */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                // Aguarda um cliente estar disponível. Se a fila estiver vazia, o barbeiro dorme.
                Cliente cliente = barbearia.chamarProximoCliente();
                
                if (cliente != null) {
                    // O corte de cabelo é simulado FORA da seção crítica/métodos sincronizados.
                    // Isso permite que novos clientes cheguem e sentem nas cadeiras de espera
                    // de forma assíncrona, simulando o comportamento real de uma barbearia.
                    int tempoCorte = 1000 + random.nextInt(2000); // 1 a 3 segundos de corte
                    Thread.sleep(tempoCorte);
                    
                    // Finaliza o corte e aguarda o cliente se levantar e sair da cadeira
                    barbearia.finalizarCorte();
                }
            }
        } catch (InterruptedException e) {
            System.out.println("[Info] Barbeiro encerrando suas atividades (thread interrompida).");
            Thread.currentThread().interrupt();
        }
    }
}
