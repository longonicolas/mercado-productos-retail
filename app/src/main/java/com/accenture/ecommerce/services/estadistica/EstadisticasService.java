package com.accenture.ecommerce.services.estadistica;
import com.accenture.ecommerce.dtos.PersonaRankingOutputDTO;
import com.accenture.ecommerce.models.entities.estadisticas.CreadorEstadistica;
import com.accenture.ecommerce.models.entities.estadisticas.MayoresComprasStrategy;
import com.accenture.ecommerce.models.entities.estadisticas.MayoresVentasStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class EstadisticasService implements IEstadisticasService {
    @Autowired
    private CreadorEstadistica creadorEstadistica;
    @Autowired
    private MayoresVentasStrategy mayoresVentasStrategy;
    @Autowired
    private MayoresComprasStrategy mayoresComprasStrategy;

    public List<PersonaRankingOutputDTO> generarRankingVendedores(LocalDate fechaInicial, LocalDate fechaFinal, Integer cantidad) {
        creadorEstadistica.setEstrategia(mayoresVentasStrategy);
        return creadorEstadistica.crearEstadistica(fechaInicial, fechaFinal, cantidad);
    }

    public List<PersonaRankingOutputDTO> generarRankingCompradores(LocalDate fechaInicial, LocalDate fechaFinal, Integer cantidad) {
        creadorEstadistica.setEstrategia(mayoresComprasStrategy);
        return creadorEstadistica.crearEstadistica(fechaInicial, fechaFinal, cantidad);
    }
}
