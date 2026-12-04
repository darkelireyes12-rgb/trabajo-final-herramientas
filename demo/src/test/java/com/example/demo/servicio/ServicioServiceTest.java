package com.example.demo.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.ServicioDTO;
import com.example.demo.entidades.Servicio;
import com.example.demo.excepcion.ReglaNegocioException;
import com.example.demo.repositorio.ReservaRepository;
import com.example.demo.repositorio.ServicioRepository;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private ServicioService servicioService;

    private Servicio servicioExistente() {
        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Entrenador personal");
        servicio.setPrecio(60.0);
        return servicio;
    }

    @Test
    void crearServicioValido() {
        ServicioDTO dto = new ServicioDTO(null, "  Clase de Spinning  ",
                "Clase grupal de ciclismo indoor de 45 minutos", 15.0);

        ServicioDTO resultado = servicioService.crear(dto);

        ArgumentCaptor<Servicio> captor = ArgumentCaptor.forClass(Servicio.class);
        verify(servicioRepository).save(captor.capture());
        assertEquals("Clase de Spinning", captor.getValue().getNombre());
        assertEquals(15.0, captor.getValue().getPrecio().doubleValue());
        assertEquals("Clase de Spinning", resultado.nombre());
    }

    @Test
    void rechazaCrearServicioSinNombre() {
        assertThrows(ReglaNegocioException.class,
                () -> servicioService.crear(new ServicioDTO(null, " ", "desc", 10.0)));

        verify(servicioRepository, never()).save(any(Servicio.class));
    }

    @Test
    void eliminaServicioSinReservas() {
        Servicio servicio = servicioExistente();
        when(servicioRepository.findById(1)).thenReturn(Optional.of(servicio));
        when(reservaRepository.existsByServicioId(1)).thenReturn(false);

        servicioService.eliminar(1);

        verify(servicioRepository).delete(servicio);
    }

    @Test
    void rechazaEliminarServicioConReservas() {
        when(servicioRepository.findById(1)).thenReturn(Optional.of(servicioExistente()));
        when(reservaRepository.existsByServicioId(1)).thenReturn(true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> servicioService.eliminar(1));

        assertEquals("No se puede eliminar: el servicio ya tiene reservas.", ex.getMessage());
        verify(servicioRepository, never()).delete(any(Servicio.class));
    }
}
