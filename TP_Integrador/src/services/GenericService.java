package services;

import daos.BaseDAO;
import java.util.List;

public abstract class GenericService<T> {

    protected BaseDAO<T> dao;

    public GenericService(BaseDAO<T> dao) {
        this.dao = dao;
    }

    public void guardar(T entidad) {
        dao.guardar(entidad);
    }

    public List<T> listar() {
        return dao.listar();
    }

    public T buscarPorId(Long id) {
        return dao.buscarPorId(id);
    }

    public void editar(Long id, T entidad) {
        dao.editar(id, entidad);
    }

    public void eliminar(Long id) {
        dao.eliminar(id);
    }
}