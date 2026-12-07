package bibliotecadigital.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Repositorio<T> {
    private List<T> itens = new ArrayList<>();

    public void adicionar(T item) {
        itens.add(item);

    }

    public <R> List<R> transformar(Function<T, R> function) {
        return itens.stream().map(function).collect(Collectors.toList());
    }


    public List<T> listarTodos() {
        return Collections.unmodifiableList(itens);
    }

    public List<T> filtrar(Predicate<T> predicate) {
        return itens.stream().filter(predicate).collect(Collectors.toList());
    }



    public Optional<T> buscarPrimeiro(Predicate<T> regra) {
        return itens.stream().filter(regra).findFirst();
    }

    public void removerSe(Predicate<T> regra) {
        itens.removeIf(regra);
    }

}