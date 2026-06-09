========================================================================
             INSTRUÇÕES DE EXECUÇÃO - BARBEIRO DORMINHOCO
                      (Projeto IntelliJ IDEA)
========================================================================

LINK DA APRESENTAÇÃO ONLINE (PREZI):
https://prezi.com/view/bsUIzgt9tmqQRfcjDknX/?referral_token=7g6sJUlnB3FN

------------------------------------------------------------------------

Este projeto é uma simulação concorrente do clássico problema do
Barbeiro Dorminhoco (Sleeping Barber), implementado em Java utilizando
locks de monitor (synchronized, wait, notifyAll) para garantir a
exclusão mútua e a sincronização de threads de maneira robusta e livre
de deadlocks.

A aplicação conta com uma interface gráfica (GUI) desenvolvida em
Java Swing (sem dependências externas) que demonstra o fluxo de
concorrência e os estados do sistema em tempo real.

------------------------------------------------------------------------
ESTRUTURA DA PASTA
------------------------------------------------------------------------

BarbeiroDorminhoco/
├── src/
│   └── concorrencia/             -> Código-fonte (.java)
│       ├── Principal.java             (classe principal / main)
│       ├── Barbearia.java             (monitor - synchronized/wait/notifyAll)
│       ├── Barbeiro.java              (thread do barbeiro)
│       ├── Cliente.java               (thread do cliente)
│       ├── BarbeariaListener.java     (interface de atualização da GUI)
│       └── BarbeariaTela.java         (interface gráfica Swing)
├── out/
│   └── production/
│       └── BarbeiroDorminhoco/
│           └── concorrencia/      -> Binários (.class) compilados pela IDE
├── BarbeiroDorminhoco.iml        -> Arquivo de módulo do IntelliJ
├── acordado.png                  -> Imagem: barbeiro acordado e ocioso
├── cortando.png                  -> Imagem: barbeiro atendendo um cliente
├── dormindo.png                  -> Imagem: barbeiro dormindo
├── CapaRelatorio.png             -> Capa do relatório
├── TesteMesa1.png                -> Teste de mesa 1 (barbearia vazia)
├── TesteMesa2.png                -> Teste de mesa 2 (cliente em espera)
├── TesteMesa3.png                -> Teste de mesa 3 (fila cheia / balking)
├── BarbeiroDorminhoco.docx       -> Relatório técnico (Word)
├── BarbeiroDorminhoco.pdf        -> Relatório técnico (PDF)
└── README.txt                    -> Este arquivo

------------------------------------------------------------------------
REQUISITOS
------------------------------------------------------------------------

- IntelliJ IDEA (Community ou Ultimate) instalado.
- JDK 8 ou superior configurado na IDE.

------------------------------------------------------------------------
1. ABRIR O PROJETO NO INTELLIJ
------------------------------------------------------------------------

1. Abra o IntelliJ IDEA.
2. Clique em "Open" (Abrir).
3. Selecione a pasta "BarbeiroDorminhoco" (a pasta raiz, NÃO a "src").
4. Aguarde a IDE indexar e carregar o projeto.

   OBS.: como o projeto já vem com o arquivo .iml, o IntelliJ deve
   reconhecer "src" como pasta de código-fonte (Sources Root) e "out"
   como pasta de saída de compilação automaticamente.

------------------------------------------------------------------------
2. CONFIGURAR O JDK (caso a IDE peça)
------------------------------------------------------------------------

Se aparecer o aviso "Project SDK is not defined" ou erros nos imports:

1. Vá em: File > Project Structure > Project.
2. No campo "SDK", selecione um JDK 8 ou superior.
   (Se não houver nenhum, clique em "Add SDK" > "Download JDK" e
    baixe uma versão pela própria IDE.)
3. Em "Language level", deixe compatível com o JDK escolhido.
4. Confira também: Project Structure > Modules > aba "Sources".
   - A pasta "src" deve estar marcada como Sources (em azul).
   - A pasta "out" deve estar marcada como Excluded (ignorada).
5. Clique em "OK".

------------------------------------------------------------------------
3. EXECUTAR A APLICAÇÃO
------------------------------------------------------------------------

1. No painel de projeto (à esquerda), abra:
      src > concorrencia > Principal.java
2. Clique com o botão direito sobre "Principal.java".
3. Selecione "Run 'Principal.main()'".
   (Ou abra o arquivo e clique na seta verde ao lado do método main.)
4. A IDE compila os fontes (gerando os .class em "out") e abre a
   janela da simulação.

   ATALHO: com o Principal.java aberto, basta apertar Shift + F10.

------------------------------------------------------------------------
4. IMPORTANTE - EXIBIÇÃO DAS IMAGENS (PNG)
------------------------------------------------------------------------

A interface carrega as imagens de cena (acordado.png, cortando.png e
dormindo.png) por caminho relativo, a partir do DIRETÓRIO DE TRABALHO
(working directory) da execução.

No IntelliJ, o working directory padrão é a RAIZ do projeto - que é
exatamente onde os três .png estão. Portanto, as imagens devem aparecer
normalmente, sem nenhum ajuste.

Se a GUI exibir "Imagem não encontrada" no lugar das cenas:

1. Vá em: Run > Edit Configurations...
2. Selecione a configuração "Principal".
3. No campo "Working directory", confirme que aponta para a pasta raiz
   do projeto (onde estão os arquivos .png), e não para "src" ou "out".
4. Ajuste se necessário e clique em "OK".

OBS.: as imagens CapaRelatorio.png e TesteMesa1/2/3.png NÃO são usadas
pela aplicação - pertencem ao relatório. Apenas as três cenas acima
(acordado, cortando, dormindo) são carregadas pela interface.

------------------------------------------------------------------------
5. FUNCIONAMENTO DA INTERFACE GRÁFICA
------------------------------------------------------------------------

Ao abrir a janela da aplicação, você verá:

- Cadeira de Corte / Cena (lado esquerdo): mostra o estado atual do
  Barbeiro (Dormindo Zzz..., Acordado/aguardando, ou Atendendo um
  cliente específico), com a imagem correspondente.
- Sala de Espera (lado direito): mostra o estado das 5 cadeiras de
  espera (vazias ou ocupadas, e por qual cliente).
- Console de Eventos (parte inferior): exibe os logs detalhados de
  cada transição de estado da barbearia.

Botões de Ação:

- "Adicionar Cliente": cria e inicia uma thread de cliente único, que
  tentará entrar na barbearia de forma concorrente.
- "Iniciar/Parar Simulação Automática": inicia ou para um gerador em
  segundo plano que simula a chegada contínua de clientes em intervalos
  aleatórios, forçando situações de barbearia cheia, desistências
  (balking) e barbeiro dormindo de forma contínua.
- "Limpar Log": limpa a caixa de texto dos logs de eventos.

------------------------------------------------------------------------
6. DOCUMENTAÇÃO DO PROJETO
------------------------------------------------------------------------

- BarbeiroDorminhoco.docx / .pdf : relatório técnico completo, com a
  fundamentação teórica, a arquitetura das classes e os testes de mesa.
- TesteMesa1.png, TesteMesa2.png, TesteMesa3.png : tabelas passo a passo
  da execução das threads em três cenários (atendimento imediato,
  espera na fila e desistência por fila cheia).

========================================================================