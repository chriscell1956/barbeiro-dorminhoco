package concorrencia;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Representa a Barbearia na simulação do Barbeiro Dorminhoco.
 * Esta classe atua como o Monitor (recurso compartilhado concorrente), definindo
 * a exclusão mútua e as condições de sincronização entre as threads dos Clientes
 * e do Barbeiro usando blocos sincronizados e wait/notifyAll.
 * 
 * Integra o padrão Listener para notificar modificações de estado para a GUI.
 */
public class Barbearia {
    private final int totalCadeirasEspera;
    private final Queue<Cliente> filaEspera;
    
    // Estados da simulação
    private boolean barbeiroDormindo;
    private Cliente clienteNaCadeira;
    private boolean corteFinalizado;
    private boolean clienteSaiu;

    // Listener para atualização da GUI
    private BarbeariaListener listener;

    /**
     * Construtor da Barbearia.
     * 
     * @param totalCadeirasEspera Número de cadeiras na sala de espera.
     */
    public Barbearia(int totalCadeirasEspera) {
        this.totalCadeirasEspera = totalCadeirasEspera;
        this.filaEspera = new LinkedList<>();
        this.barbeiroDormindo = false;
        this.clienteNaCadeira = null;
        this.corteFinalizado = false;
        this.clienteSaiu = false;
    }

    /**
     * Define o listener para receber atualizações de estado.
     * 
     * @param listener O listener que será registrado.
     */
    public synchronized void setListener(BarbeariaListener listener) {
        this.listener = listener;
        // Envia estado inicial
        notificar("[Sistema] Barbearia aberta com " + totalCadeirasEspera + " cadeiras de espera.");
    }

    /**
     * Auxiliar para notificar mudanças de estado no console e para o listener.
     */
    private void notificar(String mensagemLog) {
        System.out.println(mensagemLog);
        if (listener != null) {
            List<String> nomes = new ArrayList<>();
            for (Cliente c : filaEspera) {
                nomes.add(c.getNome());
            }
            String naCadeira = (clienteNaCadeira != null) ? clienteNaCadeira.getNome() : null;
            listener.onEstadoAlterado(barbeiroDormindo, naCadeira, nomes, mensagemLog);
        }
    }

    /**
     * Chamado pelo Cliente para tentar entrar na barbearia.
     * Método sincronizado para garantir exclusão mútua na verificação de vagas.
     * 
     * @param cliente O cliente que está chegando.
     * @return true se conseguiu entrar/acordar barbeiro, false se desistiu.
     */
    public synchronized boolean entrarNaBarbearia(Cliente cliente) {
        notificar(String.format("[Chegada] Cliente %s chegou à barbearia.", cliente.getNome()));

        // Se o barbeiro estiver dormindo, o cliente o acorda e entra na fila
        if (barbeiroDormindo) {
            barbeiroDormindo = false;
            filaEspera.add(cliente);
            notificar(String.format("[Acordar] Cliente %s encontrou o barbeiro dormindo e o acordou.", cliente.getNome()));
            notifyAll(); // Acorda o barbeiro bloqueado no wait de chamarProximoCliente
            return true;
        }

        // Se houver cadeira de espera livre, o cliente senta
        if (filaEspera.size() < totalCadeirasEspera) {
            filaEspera.add(cliente);
            notificar(String.format("[Espera] Cliente %s sentou na cadeira de espera. Fila: %d/%d.",
                    cliente.getNome(), filaEspera.size(), totalCadeirasEspera));
            notifyAll();
            return true;
        }

        // Se todas as cadeiras estiverem ocupadas, o cliente desiste e vai embora
        notificar(String.format("[Desistência] Cliente %s encontrou a barbearia cheia e foi embora.", cliente.getNome()));
        return false;
    }

    /**
     * Chamado pelo Cliente para esperar sua vez de ser atendido e aguardar
     * a conclusão do corte de cabelo.
     */
    public synchronized void aguardarCorte(Cliente cliente) throws InterruptedException {
        // Bloqueia o cliente enquanto ele não for o cliente ativo na cadeira do barbeiro
        while (clienteNaCadeira != cliente) {
            wait();
        }

        // O cliente agora está na cadeira do barbeiro. Aguarda até o barbeiro finalizar o corte.
        notificar(String.format("[Corte] Cliente %s sentou na cadeira de corte. Iniciando o corte...", cliente.getNome()));
        while (!corteFinalizado) {
            wait();
        }

        // O barbeiro terminou. O cliente sinaliza que desocupou a cadeira e sai da barbearia.
        notificar(String.format("[Saída] Cliente %s teve seu cabelo cortado e está saindo da barbearia.", cliente.getNome()));
        clienteSaiu = true;
        notifyAll(); // Notifica o barbeiro de que a cadeira de corte foi desocupada
    }

    /**
     * Chamado pelo Barbeiro para chamar o próximo cliente da fila.
     * Se a fila de espera estiver vazia, o barbeiro dorme.
     */
    public synchronized Cliente chamarProximoCliente() throws InterruptedException {
        // Se não houver clientes na fila, o barbeiro dorme
        while (filaEspera.isEmpty()) {
            barbeiroDormindo = true;
            clienteNaCadeira = null;
            corteFinalizado = false;
            clienteSaiu = false;
            notificar("[Barbeiro] Sem clientes na fila. O barbeiro resolveu dormir Zzz...");
            wait(); // Bloqueia a thread do barbeiro até que um cliente chegue
        }

        // Retira o próximo cliente da fila de espera e o coloca na cadeira de corte
        Cliente proximo = filaEspera.poll();
        clienteNaCadeira = proximo;
        corteFinalizado = false;
        clienteSaiu = false;

        notificar(String.format("[Barbeiro] Chamou o cliente %s para a cadeira de corte. Fila restante: %d.",
                proximo.getNome(), filaEspera.size()));
        
        notifyAll(); // Acorda clientes esperando na fila
        return proximo;
    }

    /**
     * Chamado pelo Barbeiro para finalizar o corte do cliente atual.
     * Bloqueia o barbeiro até que o cliente desocupe a cadeira.
     */
    public synchronized void finalizarCorte() throws InterruptedException {
        if (clienteNaCadeira != null) {
            notificar(String.format("[Barbeiro] Concluiu o corte de cabelo do cliente %s.", clienteNaCadeira.getNome()));
            corteFinalizado = true;
            notifyAll(); // Notifica o cliente ativo na cadeira de que o corte terminou

            // Aguarda o cliente se levantar e desocupar a cadeira
            while (!clienteSaiu) {
                wait();
            }

            // Reseta as variáveis de estado da cadeira de corte para o próximo cliente
            clienteNaCadeira = null;
            corteFinalizado = false;
            clienteSaiu = false;
            notifyAll();
        }
    }
}
