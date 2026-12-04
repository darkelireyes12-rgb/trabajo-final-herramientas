package com.example.demo.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.ReservaCrearDTO;
import com.example.demo.dto.ReservaDTO;
import com.example.demo.entidades.Plan;
import com.example.demo.entidades.Reserva;
import com.example.demo.entidades.Servicio;
import com.example.demo.entidades.Usuario;
import com.example.demo.excepcion.ReglaNegocioException;
import com.example.demo.repositorio.ReservaRepository;
import com.example.demo.repositorio.ServicioRepository;
import com.example.demo.repositorio.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    private static final String CORREO = "socio@fitweb.com";

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ReservaService reservaService;

    private Usuario usuario;
    private Servicio servicio;

    @BeforeEach
    void preparar() {
        usuario = new Usuario();
        usuario.setId(7);
        usuario.setCorreo(CORREO);
        usuario.setPlan(new Plan());

        servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Clase de Spinning");
        servicio.setPrecio(15.0);
    }

    @Test
    void crearReservaValida() {
        LocalDateTime fecha = LocalDateTime.now().plusDays(2);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(usuario);
        when(servicioRepository.findById(1)).thenReturn(Optional.of(servicio));
        when(reservaRepository.existsByUsuarioIdAndServicioIdAndFechaHoraAndEstado(7, 1, fecha, Reserva.ACTIVA))
                .thenReturn(false);

        ReservaDTO resultado = reservaService.crear(CORREO, new ReservaCrearDTO(1, fecha));

        ArgumentCaptor<Reserva> captor = ArgumentCaptor.forClass(Reserva.class);
        verify(reservaRepository).save(captor.capture());
        Reserva guardada = captor.getValue();
        assertEquals(Reserva.ACTIVA, guardada.getEstado());
        assertEquals(fecha, guardada.getFechaHora());
        assertEquals(usuario, guardada.getUsuario());
        assertEquals(servicio, guardada.getServicio());

        assertEquals(CORREO, resultado.cliente());
        assertEquals("Clase de Spinning", resultado.servicio());
        assertEquals(Reserva.ACTIVA, resultado.estado());
    }

    @Test
    void rechazaFechaPasada() {
        ReservaCrearDTO dto = new ReservaCrearDTO(1, LocalDateTime.now().minusHours(1));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> reservaService.crear(CORREO, dto));

        assertEquals("La fecha de la reserva debe ser futura.", ex.getMessage());
        verifyNoInteractions(reservaRepository, servicioRepository, usuarioRepository);
    }

    @Test
    void rechazaReservaSinMembresia() {
        usuario.setPlan(null);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(usuario);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> reservaService.crear(CORREO, new ReservaCrearDTO(1, LocalDateTime.now().plusDays(2))));

        assertEquals("Necesitas una membresía activa para reservar.", ex.getMessage());
        verifyNoInteractions(servicioRepository);
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void rechazaReservaActivaDuplicada() {
        LocalDateTime fecha = LocalDateTime.now().plusDays(2);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(usuario);
        when(servicioRepository.findById(1)).thenReturn(Optional.of(servicio));
        when(reservaRepository.existsByUsuarioIdAndServicioIdAndFechaHoraAndEstado(7, 1, fecha, Reserva.ACTIVA))
                .thenReturn(true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> reservaService.crear(CORREO, new ReservaCrearDTO(1, fecha)));

        assertEquals("Ya tienes una reserva activa para ese servicio en esa fecha y hora.", ex.getMessage());
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void cancelaReservaActiva() {
        Reserva reserva = reservaDe(usuario, Reserva.ACTIVA);
        when(reservaRepository.findById(5)).thenReturn(Optional.of(reserva));

        ReservaDTO resultado = reservaService.cancelar(5, CORREO);

        assertEquals(Reserva.CANCELADA, reserva.getEstado());
        assertEquals(Reserva.CANCELADA, resultado.estado());
        verify(reservaRepository).save(reserva);
    }

    @Test
    void rechazaCancelarReservaYaCancelada() {
        Reserva reserva = reservaDe(usuario, Reserva.CANCELADA);
        when(reservaRepository.findById(5)).thenReturn(Optional.of(reserva));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> reservaService.cancelar(5, CORREO));

        assertEquals("La reserva ya estaba cancelada.", ex.getMessage());
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void rechazaCancelarReservaAjena() {
        Reserva reserva = reservaDe(usuario, Reserva.ACTIVA);
        when(reservaRepository.findById(5)).thenReturn(Optional.of(reserva));

        assertThrows(ReglaNegocioException.class, () -> reservaService.cancelar(5, "otro@fitweb.com"));

        assertEquals(Reserva.ACTIVA, reserva.getEstado());
        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    private Reserva reservaDe(Usuario dueno, String estado) {
        Reserva reserva = new Reserva();
        reserva.setId(5);
        reserva.setUsuario(dueno);
        reserva.setServicio(servicio);
        reserva.setFechaHora(LocalDateTime.now().plusDays(1));
        reserva.setEstado(estado);
        return reserva;
    }
}
