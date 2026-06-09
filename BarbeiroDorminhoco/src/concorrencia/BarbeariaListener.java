package concorrencia;

import java.util.List;

/**
 * Interface de listener para notificar mudanças no estado interno da Barbearia.
 * Permite que a interface gráfica seja atualizada de forma reativa a cada evento
 * de concorrência.
 */
public interface BarbeariaListener {
    /**
     * Chamado sempre que o estado da barbearia é alterado.
     * 
     * @param barbeiroDormindo Indica se o barbeiro está dormindo.
     * @param clienteNaCadeira Nome do cliente na cadeira de corte (null se vazia).
     * @param nomesNaFila Lista com os nomes dos clientes sentados nas cadeiras de espera.
     * @param logMensagem Mensagem descritiva do evento ocorrido.
     */
    void onEstadoAlterado(boolean barbeiroDormindo, String clienteNaCadeira, List<String> nomesNaFila, String logMensagem);
}
