package cl.duoc.agencia_ahhw.dao;

import cl.duoc.agencia_ahhw.conexion.ConexionBD;
import cl.duoc.agencia_ahhw.model.AgenteTactico;
import cl.duoc.agencia_ahhw.model.UnidadATP;
import cl.duoc.agencia_ahhw.model.MercenarioNevada;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class MercenarioNevadaDAOImpl implements MercenarioNevadaDAO
{
    private static final int TIPO_TACTICO = 1;
    private static final int TIPO_ATP = 2;

    @Override
    public List<MercenarioNevada> obtenerTodos() throws PersistenciaException
    {
        String sql = """
                SELECT id, id_tipo, alias, sector_despliegue, nivel_peligro,
                       especialidad, misiones_completadas,
                       nivel_implante, implante_activo
                FROM mercenario
                ORDER BY id
                """;

        List<MercenarioNevada> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String alias = rs.getString("alias");
                String sector = rs.getString("sector_despliegue");
                int nivelPeligro = rs.getInt("nivel_peligro");

                MercenarioNevada mercenarioNevada;
                if (idTipo == TIPO_TACTICO) {
                    mercenarioNevada = new AgenteTactico(
                            alias,
                            sector,
                            nivelPeligro,
                            rs.getString("especialidad"),
                            rs.getInt("misiones_completadas")
                    );
                } else {
                    mercenarioNevada = new UnidadATP(
                            alias,
                            sector,
                            nivelPeligro,
                            rs.getInt("nivel_implante"),
                            rs.getBoolean("implante_activo")
                    );
                }
                mercenarioNevada.setId(id);
                lista.add(mercenarioNevada);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de los artefactos desde la base de datos.", e);
        }
    }
    @Override
    public void insertar(MercenarioNevada mercenarioNevada) throws PersistenciaException
    {
        String sql = """
                INSERT INTO mercenario (id_tipo, alias, sector_despliegue, nivel_peligro,
                                            especialidad, misiones_completadas,
                                            nivel_implante, implante_activo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (mercenarioNevada instanceof AgenteTactico tactico) {
                ps.setInt(1, TIPO_TACTICO);
                ps.setString(2, tactico.getAlias());
                ps.setString(3, tactico.getSectorDespliegue());
                ps.setInt(4, tactico.getNivelPeligro());
                ps.setString(5, tactico.getEspecialidad());
                ps.setInt(6, tactico.getMisionesCompletadas());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.BOOLEAN);
            } else if (mercenarioNevada instanceof UnidadATP atp) {
                ps.setInt(1, TIPO_ATP);
                ps.setString(2, atp.getAlias());
                ps.setString(3, atp.getSectorDespliegue());
                ps.setInt(4, atp.getNivelPeligro());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setInt(7, atp.getNivelImplante());
                ps.setBoolean(8, atp.isImplanteActivo());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    mercenarioNevada.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del artefacto.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el artefacto en la base de datos.", e);
        }
    }
    @Override
    public void actualizar(MercenarioNevada mercenarioNevada) throws PersistenciaException
    {

        String sql = """
                UPDATE mercenario
                SET id_tipo = ?, alias = ?, sector_despliegue = ?, nivel_peligro = ?,
                    especialidad = ?, misiones_completadas = ?,
                    nivel_implante = ?, implante_activo = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (mercenarioNevada instanceof AgenteTactico tactico) {
                ps.setInt(1, TIPO_TACTICO);
                ps.setString(2, tactico.getAlias());
                ps.setString(3, tactico.getSectorDespliegue());
                ps.setInt(4, tactico.getNivelPeligro());
                ps.setString(5, tactico.getEspecialidad());
                ps.setInt(6, tactico.getMisionesCompletadas());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.BOOLEAN);
            } else if (mercenarioNevada instanceof UnidadATP atp) {
                ps.setInt(1, TIPO_ATP);
                ps.setString(2, atp.getAlias());
                ps.setString(3, atp.getSectorDespliegue());
                ps.setInt(4, atp.getNivelPeligro());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setInt(7, atp.getNivelImplante());
                ps.setBoolean(8, atp.isImplanteActivo());
            }
            ps.setInt(9, mercenarioNevada.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos de los artefactos.", e);
        }
    }
    @Override
    public void eliminar(int id) throws PersistenciaException
    {

        String sql = "DELETE FROM mercenario WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el artefacto.", e);
        }
    }

}
