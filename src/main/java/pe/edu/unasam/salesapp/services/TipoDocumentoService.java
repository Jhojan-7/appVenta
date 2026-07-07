package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.TipoDocumento;
import java.util.List;
import java.util.Optional;

public interface TipoDocumentoService {

    List<TipoDocumento> listarTodos();

    Optional<TipoDocumento> buscarPorId(Integer id);

    TipoDocumento guardar(TipoDocumento tipoDocumento);
}
