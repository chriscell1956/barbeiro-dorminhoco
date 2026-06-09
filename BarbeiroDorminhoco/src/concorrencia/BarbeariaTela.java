package concorrencia;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Interface Gráfica moderna baseada em Java Swing para a simulação do Barbeiro Dorminhoco.
 * Implementa BarbeariaListener para atualizar os componentes visuais reativamente
 * conforme o estado da Barbearia muda.
 */
public class BarbeariaTela extends JFrame implements BarbeariaListener {
    private final Barbearia barbearia;
    
    // Componentes Visuais
    private JLabel lblStatusBarbeiro;
    private JPanel pnlCadeiraCorte;
    private JLabel lblClienteCorte;
    private JPanel[] pnlCadeirasEspera;
    private JLabel[] lblCadeirasEspera;
    private JTextArea txtLog;
    private JButton btnAddCliente;
    private JButton btnAutoSimulacao;
    private JLabel lblCenaVisual; // Exibição da cena gráfica em tempo real (Imagens AI)
    
    // Controle da Simulação Automática
    private Thread threadGerador;
    private boolean rodandoSimulacao = false;
    private int contadorClientes = 1;
    private final Random random = new Random();

    // Cores do Tema Escuro Premium
    private final Color COLOR_BG = new Color(30, 30, 46);         // Fundo principal
    private final Color COLOR_CARD = new Color(37, 37, 56);       // Fundo de cartões
    private final Color COLOR_TEXT = new Color(205, 214, 244);     // Texto geral
    private final Color COLOR_TEXT_DIM = new Color(147, 153, 178); // Texto secundário (cinza claro)
    private final Color COLOR_GREEN = new Color(166, 227, 161);    // Estado ativo/atendendo
    private final Color COLOR_RED = new Color(243, 139, 168);      // Estado dormindo/desistência
    private final Color COLOR_BLUE = new Color(137, 180, 250);     // Espera
    private final Color COLOR_ACCENT = new Color(137, 220, 235);   // Botão / Acento
    
    /**
     * Construtor da interface gráfica.
     * 
     * @param barbearia A instância compartilhada da Barbearia.
     */
    public BarbeariaTela(Barbearia barbearia) {
        this.barbearia = barbearia;
        
        configurarJanela();
        inicializarComponentes();
        
        // Registra esta tela como ouvinte das alterações de estado
        barbearia.setListener(this);
    }

    private void configurarJanela() {
        setTitle("Simulador SO - Barbeiro Dorminhoco (Monitores)");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(15, 15));
        ((JPanel)getContentPane()).setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    private void inicializarComponentes() {
        // --- PAINEL SUPERIOR: TÍTULO E STATUS DO BARBEIRO ---
        JPanel pnlHeader = new JPanel(new BorderLayout(10, 10));
        pnlHeader.setBackground(COLOR_BG);
        
        JLabel lblTitulo = new JLabel("Problema do Barbeiro Dorminhoco");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXT);
        pnlHeader.add(lblTitulo, BorderLayout.WEST);
        
        lblStatusBarbeiro = new JLabel("Barbeiro: Iniciando...");
        lblStatusBarbeiro.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblStatusBarbeiro.setForeground(COLOR_BLUE);
        lblStatusBarbeiro.setBorder(new EmptyBorder(5, 10, 5, 10));
        pnlHeader.add(lblStatusBarbeiro, BorderLayout.EAST);
        
        add(pnlHeader, BorderLayout.NORTH);

        // --- PAINEL CENTRAL: LAYOUT VISUAL DO SALÃO ---
        JPanel pnlCentral = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlCentral.setBackground(COLOR_BG);
        
        // 1. Painel da Cadeira do Barbeiro (Corte / Cena Visual)
        pnlCadeiraCorte = new JPanel(new BorderLayout());
        pnlCadeiraCorte.setBackground(COLOR_CARD);
        pnlCadeiraCorte.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(COLOR_BLUE, 2, true), "Cena em Tempo Real",
                0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXT));
        
        lblCenaVisual = new JLabel("Imagens não carregadas na raiz", SwingConstants.CENTER);
        lblCenaVisual.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblCenaVisual.setForeground(COLOR_TEXT_DIM);
        pnlCadeiraCorte.add(lblCenaVisual, BorderLayout.CENTER);
        
        lblClienteCorte = new JLabel("STATUS DO ATENDIMENTO", SwingConstants.CENTER);
        lblClienteCorte.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblClienteCorte.setForeground(COLOR_TEXT);
        lblClienteCorte.setBorder(new EmptyBorder(8, 8, 8, 8));
        pnlCadeiraCorte.add(lblClienteCorte, BorderLayout.SOUTH);
        
        pnlCentral.add(pnlCadeiraCorte);
        
        // 2. Painel da Sala de Espera (5 Cadeiras)
        JPanel pnlEspera = new JPanel(new BorderLayout(10, 10));
        pnlEspera.setBackground(COLOR_BG);
        pnlEspera.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(COLOR_BLUE, 2, true), "Sala de Espera (5 Cadeiras Livres)",
                0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXT));
        
        JPanel pnlGridCadeiras = new JPanel(new GridLayout(5, 1, 8, 8));
        pnlGridCadeiras.setBackground(COLOR_BG);
        pnlGridCadeiras.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        pnlCadeirasEspera = new JPanel[5];
        lblCadeirasEspera = new JLabel[5];
        
        for (int i = 0; i < 5; i++) {
            pnlCadeirasEspera[i] = new JPanel(new BorderLayout());
            pnlCadeirasEspera[i].setBackground(COLOR_CARD);
            pnlCadeirasEspera[i].setBorder(new LineBorder(COLOR_TEXT_DIM, 1, true));
            
            lblCadeirasEspera[i] = new JLabel("  Cadeira " + (i + 1) + ": [ Vazia ]");
            lblCadeirasEspera[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblCadeirasEspera[i].setForeground(COLOR_TEXT_DIM);
            pnlCadeirasEspera[i].add(lblCadeirasEspera[i], BorderLayout.CENTER);
            
            pnlGridCadeiras.add(pnlCadeirasEspera[i]);
        }
        pnlEspera.add(pnlGridCadeiras, BorderLayout.CENTER);
        
        pnlCentral.add(pnlEspera);
        
        add(pnlCentral, BorderLayout.CENTER);

        // --- PAINEL INFERIOR: LOGS E CONTROLES ---
        JPanel pnlSul = new JPanel(new BorderLayout(10, 10));
        pnlSul.setBackground(COLOR_BG);
        pnlSul.setPreferredSize(new Dimension(850, 230));
        
        // Área de Log
        txtLog = new JTextArea();
        txtLog.setBackground(new Color(24, 24, 37));
        txtLog.setForeground(new Color(166, 227, 161));
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtLog.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setBorder(new LineBorder(COLOR_CARD, 1, true));
        pnlSul.add(scrollLog, BorderLayout.CENTER);
        
        // Controles de Simulação
        JPanel pnlControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlControles.setBackground(COLOR_BG);
        
        btnAddCliente = new JButton("Adicionar Cliente");
        estilizarBotao(btnAddCliente);
        btnAddCliente.addActionListener(e -> adicionarClienteManual());
        pnlControles.add(btnAddCliente);
        
        btnAutoSimulacao = new JButton("Iniciar Simulação Automática");
        estilizarBotao(btnAutoSimulacao);
        btnAutoSimulacao.addActionListener(e -> alternarSimulacaoAutomatica());
        pnlControles.add(btnAutoSimulacao);
        
        JButton btnLimpar = new JButton("Limpar Log");
        estilizarBotao(btnLimpar);
        btnLimpar.addActionListener(e -> txtLog.setText(""));
        pnlControles.add(btnLimpar);
        
        pnlSul.add(pnlControles, BorderLayout.SOUTH);
        
        add(pnlSul, BorderLayout.SOUTH);
    }

    private void estilizarBotao(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(COLOR_CARD);
        btn.setForeground(COLOR_TEXT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_ACCENT, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efeitos de Hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_ACCENT);
                btn.setForeground(COLOR_BG);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_CARD);
                btn.setForeground(COLOR_TEXT);
            }
        });
    }

    private void adicionarClienteManual() {
        String nome = "Cliente-" + (contadorClientes++);
        Cliente c = new Cliente(nome, barbearia);
        new Thread(c, "Thread-" + nome).start();
    }

    private void alternarSimulacaoAutomatica() {
        if (rodandoSimulacao) {
            rodandoSimulacao = false;
            btnAutoSimulacao.setText("Iniciar Simulação Automática");
            if (threadGerador != null) {
                threadGerador.interrupt();
            }
        } else {
            rodandoSimulacao = true;
            btnAutoSimulacao.setText("Parar Simulação Automática");
            
            threadGerador = new Thread(() -> {
                try {
                    while (rodandoSimulacao) {
                        adicionarClienteManual();
                        // Gera clientes com tempo variado entre 0.3s e 2s
                        int delay = 300 + random.nextInt(1700);
                        Thread.sleep(delay);
                    }
                } catch (InterruptedException e) {
                    // Simulação interrompida
                }
            }, "Thread-GeradorClientes");
            threadGerador.start();
        }
    }

    /**
     * Auxiliar para carregar e redimensionar imagens de cena.
     */
    private ImageIcon carregarImagem(String caminho, int largura, int altura) {
        java.io.File file = new java.io.File(caminho);
        if (!file.exists()) {
            return null;
        }
        try {
            ImageIcon icon = new ImageIcon(caminho);
            Image img = icon.getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Recebe notificações das alterações de estado do Monitor da Barbearia
     * e atualiza a interface gráfica na Thread do Swing (EDT).
     */
    @Override
    public void onEstadoAlterado(boolean barbeiroDormindo, String clienteNaCadeira, List<String> nomesNaFila, String logMensagem) {
        // Garante que a atualização ocorra de forma segura na Thread de Desenho do Swing (EDT)
        SwingUtilities.invokeLater(() -> {
            // Append log
            txtLog.append(logMensagem + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
            
            // Determina qual imagem de cena carregar
            String imgPath;
            if (barbeiroDormindo) {
                imgPath = "dormindo.png";
            } else if (clienteNaCadeira != null) {
                imgPath = "cortando.png";
            } else {
                imgPath = "acordado.png";
            }
            
            // Carrega e redimensiona a imagem para caber no painel (390 x 240 pixels)
            ImageIcon icon = carregarImagem(imgPath, 390, 240);
            if (icon != null) {
                lblCenaVisual.setIcon(icon);
                lblCenaVisual.setText(""); // Limpa o texto alternativo
            } else {
                lblCenaVisual.setIcon(null);
                lblCenaVisual.setText("Imagem '" + imgPath + "' não encontrada na raiz.");
            }
            
            // Atualiza status superior do Barbeiro e bordas
            if (barbeiroDormindo) {
                lblStatusBarbeiro.setText("Barbeiro: DORMINDO Zzz... ");
                lblStatusBarbeiro.setForeground(COLOR_RED);
                
                pnlCadeiraCorte.setBorder(new LineBorder(COLOR_RED, 2, true));
                lblClienteCorte.setText("BARBEIRO DORMINHOCO Zzz...");
                lblClienteCorte.setForeground(COLOR_RED);
            } else {
                if (clienteNaCadeira != null) {
                    lblStatusBarbeiro.setText("Barbeiro: TRABALHANDO  ");
                    lblStatusBarbeiro.setForeground(COLOR_GREEN);
                    
                    pnlCadeiraCorte.setBorder(new LineBorder(COLOR_GREEN, 2, true));
                    lblClienteCorte.setText("ATENDENDO: " + clienteNaCadeira);
                    lblClienteCorte.setForeground(COLOR_GREEN);
                } else {
                    lblStatusBarbeiro.setText("Barbeiro: ACORDADO (Aguardando) ");
                    lblStatusBarbeiro.setForeground(COLOR_BLUE);
                    
                    pnlCadeiraCorte.setBorder(new LineBorder(COLOR_BLUE, 2, true));
                    lblClienteCorte.setText("CADEIRA DE CORTE VAZIA");
                    lblClienteCorte.setForeground(COLOR_TEXT_DIM);
                }
            }
            
            // Atualiza as 5 cadeiras de espera
            int numEsperando = nomesNaFila.size();
            for (int i = 0; i < 5; i++) {
                if (i < numEsperando) {
                    pnlCadeirasEspera[i].setBackground(new Color(43, 43, 69));
                    pnlCadeirasEspera[i].setBorder(new LineBorder(COLOR_BLUE, 1, true));
                    lblCadeirasEspera[i].setText("  Cadeira " + (i + 1) + ": " + nomesNaFila.get(i));
                    lblCadeirasEspera[i].setForeground(COLOR_TEXT);
                } else {
                    pnlCadeirasEspera[i].setBackground(COLOR_CARD);
                    pnlCadeirasEspera[i].setBorder(new LineBorder(COLOR_BG, 1, true));
                    lblCadeirasEspera[i].setText("  Cadeira " + (i + 1) + ": [ Vazia ]");
                    lblCadeirasEspera[i].setForeground(COLOR_TEXT_DIM);
                }
            }
            
            // Atualiza o título do painel de espera para mostrar cadeiras disponíveis
            int cadeirasLivres = 5 - numEsperando;
            TitledBorder border = (TitledBorder) ((JPanel)pnlCadeiraCorte.getParent().getComponent(1)).getBorder();
            border.setTitle("Sala de Espera (" + cadeirasLivres + " Cadeiras Livres)");
        });
    }
}
