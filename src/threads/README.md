# Threads — Exercícios de fixação

Exercícios feitos depois do bloco de **Threads** do curso Maratona Java (DevDojo). Cada classe resolve um problema clássico de programação concorrente: esperar threads terminarem, evitar condição de corrida, usar um pool de threads e buscar o resultado de uma tarefa feita em outra thread.

## Conceitos praticados

| Conceito | Onde foi usado |
|---|---|
| `Runnable` com lambda | criação das tarefas em todos os exercícios |
| `start()` e `join()` | `ThreadTest01`, `ThreadTest02` e `ThreadTest05` |
| `synchronized` | `ContadorSincronizado` e `emprestar()` |
| `AtomicInteger` | `ContadorAtomico` |
| `ExecutorService` com pool fixo | `ThreadTest03` e `ThreadTest04` |
| `Callable` e `Future` | `ThreadTest04` |
| Streams dentro de uma tarefa | soma com `reduce(0, Integer::sum)` |

## Exercícios

### `ThreadTest01` — Esperar todas as threads
Três threads (`T1`, `T2` e `T3`) imprimem o próprio nome. O `main` chama `join()` em cada uma antes de imprimir **"Todas terminaram"**.

- A ordem dos nomes **muda a cada execução**: quem decide a vez de cada thread é o sistema, e não a ordem do `start()`.
- **"Todas terminaram" sempre sai por último**, porque o `join()` faz o `main` esperar.

### `ThreadTest02` — Condição de corrida resolvida de dois jeitos
Duas threads somam 10.000 cada uma no mesmo contador. Sem proteção, o `valor++` pode perder incrementos, porque ele é feito em três passos (ler, somar, gravar), e duas threads podem ler o mesmo valor ao mesmo tempo.

| Solução | Como funciona |
|---|---|
| `ContadorSincronizado` | métodos `synchronized`: só uma thread por vez entra no método |
| `ContadorAtomico` | `AtomicInteger.getAndIncrement()`: o incremento acontece numa única operação, sem bloqueio |

Resultado: **20000** nos dois contadores, em todas as execuções.

### `ThreadTest03` — Pool de threads
Um `ExecutorService` com **2 threads** recebe **5 tarefas**. As duas threads do pool vão pegando as tarefas conforme ficam livres, então nomes como `pool-1-thread-1` se repetem.

O `shutdown()` encerra o executor do jeito certo: ele **não aceita tarefas novas, mas termina as que já recebeu**. Sem ele, o programa não fecha.

### `ThreadTest04` — Resultado de outra thread com `Callable` e `Future`
Um `Callable<Integer>` soma a lista `1, 2, 3, 4, 5` com Stream. O `submit()` devolve um `Future`, que funciona como uma **ficha de retirada**: o resultado ainda não existe quando a tarefa é enviada. O `get()` faz o `main` esperar até a soma ficar pronta.

Resultado: **15**.

| | `Runnable` | `Callable` |
|---|---|---|
| Devolve valor? | não (`void`) | sim |
| Pode lançar exceção checada? | não | sim |

### `ThreadTest05` — Empréstimo de livro ao mesmo tempo
Situação real ligada ao [Desafio 5 — Biblioteca Digital](../bibliotecadigital): duas pessoas clicam em "emprestar" no mesmo instante, cada uma na sua thread.

```java
public synchronized void emprestar() {
    if (disponivel) {
        disponivel = false;
        System.out.println("Emprestado para " + Thread.currentThread().getName());
    }
}
```

**O bug sem `synchronized`:** as duas threads podem passar pelo `if (disponivel)` antes de qualquer uma mudar o valor para `false`. As duas "emprestam" o mesmo livro. Esse erro se chama **verificar-e-agir** (*check-then-act*): entre a verificação e a ação, outra thread pode entrar.

**A correção:** com `synchronized`, a verificação e a mudança viram um bloco só. A segunda thread espera a primeira terminar e, quando entra, já encontra `disponivel == false`.

Resultado: **apenas uma** mensagem "Emprestado para…".

## O que aprendi

- **`start()` não garante ordem.** Quem decide quando cada thread roda é o sistema operacional.
- **`join()` faz uma thread esperar outra terminar.** Sem ele, o `main` pode imprimir antes das outras threads.
- **`valor++` não é uma operação única.** Por isso duas threads podem perder incrementos.
- **`synchronized` e `AtomicInteger` resolvem o mesmo problema de jeitos diferentes:** o primeiro bloqueia o método inteiro; o segundo torna só o incremento seguro.
- **Executor precisa de `shutdown()`**, senão as threads do pool mantêm o programa aberto.
- **`Future.get()` bloqueia** até o resultado ficar pronto.
- **Verificar e depois agir é perigoso com várias threads.** As duas partes precisam estar no mesmo bloco protegido.

## Como executar

Abra o projeto no IntelliJ IDEA e execute qualquer classe da pasta `Threads/test`. Nos exercícios 01 e 03, rode mais de uma vez para ver a ordem mudar.