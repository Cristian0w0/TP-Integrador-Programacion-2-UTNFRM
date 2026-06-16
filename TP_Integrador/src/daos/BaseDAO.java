package daos;

import java.util.List;

public interface BaseDAO<T> {
    void guardar(T entidad);

    List<T> listar();

    T buscarPorId(Long id);

    void editar(Long id, T entidad);

    void eliminar(Long id);
}