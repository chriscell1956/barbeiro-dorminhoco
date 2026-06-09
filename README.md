# 💈 Barbeiro Dorminhoco — Sleeping Barber Problem

> Implementação concorrente do clássico problema do Barbeiro Dorminhoco com Monitores em Java.

**Disciplina:** Sistemas Operacionais I (SO1)
**Professor:** Robson Augusto Siscoutto

---

## 📋 Sobre o Projeto

Simulação do problema proposto por Edsger Dijkstra (1965) utilizando:
- `synchronized`, `wait()` e `notifyAll()` — sem bibliotecas externas
- Interface gráfica em **Java Swing** com tema escuro
- Livre de deadlocks, race conditions e busy waiting

## 🎯 Regras do Algoritmo

| Situação | Comportamento |
|---|---|
| Sem clientes | Barbeiro dorme na cadeira |
| Barbeiro dormindo + cliente chega | Cliente acorda o barbeiro |
| Barbeiro ocupado + cadeira livre | Cliente senta e aguarda |
| Todas as 5 cadeiras ocupadas | Cliente desiste (balking) |

## 🚀 Como Executar

```bash
java -jar BarbeiroDorminhoco.jar
```

Ou compile e execute manualmente:

```bash
javac -d bin src/concorrencia/*.java
java -cp bin concorrencia.Principal
```

## 🔗 Links

- 🎨 [Apresentação no Prezi](https://prezi.com/view/bsUIzgt9tmqQRfcjDknX/)
- 📄 Relatório técnico com 3 testes de mesa incluído no repositório
