package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.TipoDocumento;
import pe.edu.unasam.salesapp.repository.TipoDocumentoRepository;
import pe.edu.unasam.salesapp.services.TipoDocumentoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TipoDocumentoServiceImpl implements TipoDocumentoService {

    private final TipoDocumentoRepository tipoDocumentoRepository;

    @Override
    public List<TipoDocumento> listarTodos() {
        return tipoDocumentoRepository.findAll();
    }

    @Override
    public Optional<TipoDocumento> buscarPorId(Integer id) {
        return tipoDocumentoRepository.findById(id);
    }

    @Override
    public TipoDocumento guardar(TipoDocumento tipoDocumento) {
        return tipoDocumentoRepository.save(tipoDocumento);
    }
}