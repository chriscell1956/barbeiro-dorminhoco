package concorrencia;

/**
 * Representa a thread de um Cliente na simulação do Barbeiro Dorminhoco.
 * Cada cliente tenta entrar na barbearia. Se conseguir uma cadeira, aguarda
 * sua vez de ser atendido. Caso contrário, vai embora (desistência).
 */
public class Cliente implements Runnable {
    private final String nome;
    private final Barbearia barbearia;

    /**
     * Construtor da classe Cliente.
     * 
     * @param nome Nome identificador do cliente.
     * @param barbearia Instância da barbearia que o cliente visitará.
     */
    public Cliente(String nome, Barbearia barbearia) {
        this.nome = nome;
        this.barbearia = barbearia;
    }

    /**
     * Retorna o nome do cliente.
     * 
     * @return O nome do cliente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * Ciclo de vida da thread do cliente.
     * Tenta entrar na barbearia. Se obtiver sucesso, aguarda na fila de espera
     * até que seja sua vez e o corte de cabelo termine. Do contrário, desiste
     * e vai embora.
     */
    @Override
    public void run() {
        try {
            // Tenta entrar na barbearia (verifica se há cadeiras vazias ou se o barbeiro dorme)
            boolean conseguiuEntrar = barbearia.entrarNaBarbearia(this);
            
            if (conseguiuEntrar) {
                // Fica na fila de espera até ser atendido e o corte acabar
                barbearia.aguardarCorte(this);
            }
        } catch (InterruptedException e) {
            System.err.println("[Erro] Cliente " + nome + " teve sua espera interrompida: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
