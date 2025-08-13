package com.accenture.ecommerce.services.estadistica;
import com.accenture.ecommerce.dtos.PersonaRankingOutputDTO;
import java.time.LocalDate;
import java.util.List;

public interface IEstadisticasService {
    public List<PersonaRankingOutputDTO> generarRankingVendedores(LocalDate fechaInicial, LocalDate fechaFinal, Integer cantidad);
    public List<PersonaRankingOutputDTO> generarRankingCompradores(LocalDate fechaInicial, LocalDate fechaFinal, Integer cantidad);
}
