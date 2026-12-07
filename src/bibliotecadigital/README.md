# Desafio 5 — Biblioteca Digital

Desafio de consolidação do curso Maratona Java (DevDojo), feito antes do bloco de **Streams**. Junta num único sistema os conteúdos de Coleções, Generics, Classes Internas, Lambdas, Method Reference e Optional.

Depois de estudar Streams, voltei a este desafio e **refatorei o código com Streams**, mantendo os mesmos métodos do `Repositorio<T>`. O resultado de cada etapa continua o mesmo (veja a seção [Refatoração com Streams](#refatoração-com-streams)).

## O problema

Uma biblioteca precisa cadastrar livros sem duplicados, consultar o acervo, emprestar livros, fazer buscas que podem não encontrar nada, contar livros por gênero e remover os mais antigos.

## Conceitos praticados

| Conceito | Onde foi usado |
|---|---|
| `enum` com atributo e construtor | `Genero`, com a descrição de cada gênero |
| `Comparable` | ordem natural do `Livro` por título |
| `equals()` e `hashCode()` | dois livros são iguais quando têm o mesmo ISBN |
| `LinkedHashSet` | remoção do livro duplicado, mantendo a ordem de chegada |
| Classe genérica `Repositorio<T>` | guarda itens de qualquer tipo |
| Método genérico `<R>` | `transformar` devolve uma lista de outro tipo |
| `Collections.unmodifiableList` | `listarTodos()` devolve uma lista só de leitura |
| `Predicate` | `filtrar`, `buscarPrimeiro` e `removerSe` |
| `Function` | `transformar` |
| `Consumer` / `forEach` | empréstimo e impressão |
| Method reference | `Livro::isDisponivel`, `Livro::getTitulo`, `repositorioLivros::adicionar`, `System.out::println` |
| `Optional` | buscas que podem não ter resultado, sem `get()` puro |
| Streams (`filter`, `map`, `findFirst`, `min`) | métodos do `Repositorio<T>` e busca do livro mais antigo |
| `Collectors.groupingBy` + `counting` | contagem por gênero, guardada num `TreeMap` em ordem alfabética |
| `removeIf` | remoção segura durante a repetição |

## Estrutura do projeto

```
bibliotecadigital
├── domain
│   ├── Genero.java
│   ├── Livro.java
│   └── Repositorio.java
└── teste
    └── LivroTeste.java
```

### `Repositorio<T>`

| Método | Recebe | Devolve |
|---|---|---|
| `adicionar(T item)` | um item | — |
| `listarTodos()` | — | lista **só de leitura** |
| `filtrar(Predicate<T>)` | uma regra | os itens que passam |
| `<R> transformar(Function<T, R>)` | uma transformação | lista de outro tipo |
| `buscarPrimeiro(Predicate<T>)` | uma regra | `Optional<T>`: o primeiro que passa, ou vazio |
| `removerSe(Predicate<T>)` | uma regra | — |

## Etapas

### Etapa 1 — Cadastro sem duplicados
Nove livros entram numa `List`, um deles com ISBN repetido. A lista passa por um `LinkedHashSet` e cada livro único vai para o repositório:

```java
Set<Livro> livrosUnicos = new LinkedHashSet<>(livros);
livrosUnicos.forEach(repositorioLivros::adicionar);
```

Resultado: **8 livros**. O segundo *Effective Java* é recusado pelo `equals`/`hashCode`.

### Etapa 2 — Consultas (Predicate)
- **Disponíveis:** `filtrar(Livro::isDisponivel)` → 6 livros.
- **Tecnologia a partir de 2015:** Effective Java e Refactoring. O Refactoring aparece mesmo emprestado, porque a regra não pergunta pela disponibilidade. O gênero é comparado com `==`, por ser enum.

### Etapa 3 — Transformações (Function)
- Títulos em ordem alfabética: o `transformar` devolve uma `List<String>`, ordenada com `Collections.sort`, que usa a ordem natural da String. **1984** vem primeiro, porque números vêm antes das letras.
- Fichas no formato `Clean Code - Robert Martin (2008)`, montadas com `String.format` dentro de uma lambda.

### Etapa 4 — Empréstimo (Consumer)
Os livros de Machado de Assis são filtrados e emprestados com `setDisponivel(false)`. Ao listar o repositório, eles aparecem como emprestados: **a lista filtrada é nova, mas os livros dentro dela são os mesmos objetos**.

### Etapa 5 — Buscas (Optional)

| Busca | Resultado |
|---|---|
| ISBN `004` | Effective Java |
| ISBN `999` | não encontrado |
| Mais antigo disponível | O Cortiço |

As buscas usam `map` para trocar o livro pelo título e `orElse` para abrir a caixa com segurança. Para o mais antigo disponível, uso `stream().min(Comparator.comparingInt(Livro::getAno))`, que já devolve um `Optional`. Os disponíveis são filtrados **de novo**: a lista da Etapa 2 foi criada antes do empréstimo e ainda continha livros emprestados.

### Etapa 6 — Contagem por gênero (Map)

```java
TreeMap<String, Long> contagemGeneros = repositorioLivros.listarTodos().stream()
        .collect(Collectors.groupingBy(l -> l.getGenero().getDescricao(), TreeMap::new, Collectors.counting()));
```

O `groupingBy` recebe três coisas: **como agrupar** (a descrição do gênero), **onde guardar** (`TreeMap::new`, para ficar em ordem alfabética) e **o que fazer com cada grupo** (`counting()`, que conta os livros). Como o `counting()` devolve `Long`, o mapa é `TreeMap<String, Long>`.

| Gênero | Quantidade |
|---|---|
| Ficção | 4 |
| História | 1 |
| Tecnologia | 3 |

A chave é a **descrição** (String). Com o enum como chave, o `TreeMap` ordenaria pela ordem de declaração, e não pela alfabética.

### Etapa 7 — Limpeza (removeIf)
`removerSe(l -> l.getAno() < 1950)` remove Dom Casmurro, 1984, O Cortiço e Memórias Póstumas, inclusive os emprestados. Ficam Clean Code, Sapiens, Effective Java e Refactoring.

## Refatoração com Streams

Na primeira versão, cada método do `Repositorio<T>` tinha um `for` que montava a lista de resultado item por item. Na refatoração, troquei esses laços por Streams, sem mudar o que cada método recebe e devolve.

**Antes:**

```java
public List<T> filtrar(Predicate<T> predicate) {
    List<T> result = new ArrayList<>();
    for (T t : itens) {
        if (predicate.test(t)) {
            result.add(t);
        }
    }
    return result;
}

public Optional<T> buscarPrimeiro(Predicate<T> regra) {
    for (T t : itens) {
        if (regra.test(t)) {
            return Optional.of(t);
        }
    }
    return Optional.empty();
}
```

**Depois:**

```java
public List<T> filtrar(Predicate<T> predicate) {
    return itens.stream().filter(predicate).collect(Collectors.toList());
}

public Optional<T> buscarPrimeiro(Predicate<T> regra) {
    return itens.stream().filter(regra).findFirst();
}
```

| Método / etapa | Antes | Depois |
|---|---|---|
| `filtrar` | `for` + `if` + `add` | `filter` + `collect` |
| `transformar` | `for` + `apply` + `add` | `map` + `collect` |
| `buscarPrimeiro` | `for` com `return` antecipado | `filter` + `findFirst` |
| Livro mais antigo (Etapa 5) | método auxiliar com `for` | `min` com `Comparator.comparingInt` |
| Contagem por gênero (Etapa 6) | `for` + `getOrDefault` | `groupingBy` + `counting` |
| `removerSe` | `removeIf` | `removeIf` (não mudou) |

O `removerSe` ficou igual de propósito: a stream não altera a lista de onde veio, e a ideia desse método é remover itens do próprio repositório.

## O que aprendi

- **Lista nova não é objeto novo.** Alterar um livro por uma lista filtrada altera o mesmo livro em todas as coleções.
- **Uma lista filtrada não se refiltra sozinha.** Se o estado dos objetos muda, é preciso filtrar de novo.
- **Remover de uma coleção não remove das outras.** Depois da Etapa 7, o Set `livrosUnicos` continua com 8 livros.
- **Optional serve para resultados que podem não existir**, e não simplesmente para métodos que devolvem um valor só.
- **`findFirst()` para no primeiro item que passa no `filter`**, como o `return` dentro do `for` fazia. A stream também percorre a lista, mas um item por vez, e encerra assim que encontra um resultado. Se nenhum item passar, devolve um `Optional` vazio.
- **Stream não altera a lista original.** `filter` e `map` geram uma lista nova. Por isso o `removerSe` continua usando `removeIf`, que remove da própria lista.
- **Lista só de leitura recusa alterações com exceção** (`UnsupportedOperationException`), enquanto o Set recusa duplicados em silêncio.
- **String se compara com `equals`; enum, com `==`.** Comparar um enum com um texto dá sempre `false`, sem erro.
- **Method reference só quando a lambda faz uma única chamada**, repassando o parâmetro. Com condições, contas ou textos fixos, fica como lambda.
- **Testar valores de fronteira** (2015, 1950) evita erros silenciosos de `>` e `>=`.

## Como executar

Abra o projeto no IntelliJ IDEA e execute a classe `bibliotecadigital.teste.LivroTeste`.