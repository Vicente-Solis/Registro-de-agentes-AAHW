package cl.duoc.agencia_ahhw.dao;

import cl.duoc.agencia_ahhw.model.MercenarioNevada;
import java.util.List;

/**
 * Operaciones de almacenamiento de mercenarios que utiliza la ventana.
 */
public interface MercenarioNevadaDAO {

    List<MercenarioNevada> obtenerTodos() throws PersistenciaException;

    void insertar(MercenarioNevada mercenario) throws PersistenciaException;

    void actualizar(MercenarioNevada mercenario) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
