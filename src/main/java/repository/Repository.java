package repository;

import java.util.ArrayList;

public interface Repository<T> {

    void adicionar(T objeto);

    T buscarPorId(int id);

    ArrayList<T> listar();
    
    boolean remover(int id);
}
