package com.example.demo.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.CambioClaveDTO;
import com.example.demo.dto.CambioPlanDTO;
import com.example.demo.dto.InscripcionDTO;
import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.PerfilDTO;
import com.example.demo.dto.UsuarioDTO;
import com.example.demo.entidades.Plan;
import com.example.demo.entidades.Usuario;
import com.example.demo.excepcion.ReglaNegocioException;
import com.example.demo.repositorio.PlanRepository;
import com.example.demo.repositorio.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PlanRepository planRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private InscripcionDTO inscripcion(String correo, String clave) {
        return new InscripcionDTO(correo, clave, "999888777", 70.0, 175.0, 1, "Lima");
    }

    @Test
    void rechazaInscripcionConCorreoDuplicado() {
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(new Usuario());

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.inscribir(inscripcion("Ana@FitWeb.com", "123456")));

        assertEquals("Ese correo ya está registrado.", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void rechazaContrasenaMenorASeisCaracteres() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.inscribir(inscripcion("ana@fitweb.com", "12345")));

        assertEquals("La contraseña debe tener al menos 6 caracteres.", ex.getMessage());
        verifyNoInteractions(usuarioRepository, planRepository, passwordEncoder);
    }

    @Test
    void inscribeUsuarioValido() {
        Plan plan = new Plan();
        plan.setId(1);
        plan.setNombre("Basico");
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(null);
        when(planRepository.findById(1)).thenReturn(Optional.of(plan));
        when(passwordEncoder.encode("123456")).thenReturn("hash-bcrypt");

        UsuarioDTO resultado = authService.inscribir(inscripcion("Ana@FitWeb.com", "123456"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario guardado = captor.getValue();
        assertEquals("ana@fitweb.com", guardado.getCorreo());
        assertEquals("hash-bcrypt", guardado.getContrasena());
        assertEquals("USER", guardado.getRol());
        assertEquals("ana", resultado.nombre());
    }

    @Test
    void rechazaLoginConClaveIncorrecta() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("ana@fitweb.com");
        usuario.setContrasena("hash-bcrypt");
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);
        when(passwordEncoder.matches("incorrecta", "hash-bcrypt")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginDTO("ana@fitweb.com", "incorrecta")));

        verifyNoInteractions(jwtService);
    }

    @Test
    void rechazaLoginConCorreoInexistente() {
        when(usuarioRepository.findByCorreo("nadie@fitweb.com")).thenReturn(null);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginDTO("nadie@fitweb.com", "123456")));

        verifyNoInteractions(jwtService);
    }

    @Test
    void loginCorrectoDevuelveToken() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("ana@fitweb.com");
        usuario.setContrasena("hash-bcrypt");
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);
        when(passwordEncoder.matches("123456", "hash-bcrypt")).thenReturn(true);
        when(jwtService.generarToken(usuario)).thenReturn("token-jwt");

        assertEquals("token-jwt", authService.login(new LoginDTO("ana@fitweb.com", "123456")));
    }

    private Usuario usuarioConPlan() {
        Plan plan = new Plan();
        plan.setId(1);
        plan.setNombre("Basico");
        Usuario usuario = new Usuario();
        usuario.setCorreo("ana@fitweb.com");
        usuario.setContrasena("hash-bcrypt");
        usuario.setPlan(plan);
        usuario.setSede("FitWeb Norte");
        return usuario;
    }

    @Test
    void actualizaPerfilValido() {
        Usuario usuario = usuarioConPlan();
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);

        UsuarioDTO resultado = authService.actualizarPerfil("ana@fitweb.com", new PerfilDTO(" 987654321 ", 68.5, 170.0));

        verify(usuarioRepository).save(usuario);
        assertEquals("987654321", resultado.telefono());
        assertEquals(68.5, resultado.peso());
        assertEquals(170.0, resultado.talla());
    }

    @Test
    void rechazaPerfilConTallaFueraDeRango() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.actualizarPerfil("ana@fitweb.com", new PerfilDTO("987654321", 68.5, 20.0)));

        assertEquals("La talla debe estar entre 50 y 250 cm.", ex.getMessage());
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void cambiaMiClaveCorrectamente() {
        Usuario usuario = usuarioConPlan();
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);
        when(passwordEncoder.matches("123456", "hash-bcrypt")).thenReturn(true);
        when(passwordEncoder.encode("nueva123")).thenReturn("hash-nuevo");

        authService.cambiarMiClave("ana@fitweb.com", new CambioClaveDTO("123456", "nueva123"));

        verify(usuarioRepository).save(usuario);
        assertEquals("hash-nuevo", usuario.getContrasena());
    }

    @Test
    void rechazaCambioDeClaveConClaveActualIncorrecta() {
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuarioConPlan());
        when(passwordEncoder.matches("incorrecta", "hash-bcrypt")).thenReturn(false);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.cambiarMiClave("ana@fitweb.com", new CambioClaveDTO("incorrecta", "nueva123")));

        assertEquals("La contraseña actual no es correcta.", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void cambiaDePlanYMantieneLaSede() {
        Plan premium = new Plan();
        premium.setId(3);
        premium.setNombre("Plan Premium");
        Usuario usuario = usuarioConPlan();
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);
        when(planRepository.findById(3)).thenReturn(Optional.of(premium));

        UsuarioDTO resultado = authService.cambiarPlan("ana@fitweb.com", new CambioPlanDTO(3, null));

        verify(usuarioRepository).save(usuario);
        assertEquals("Plan Premium", resultado.plan());
        assertEquals("FitWeb Norte", resultado.sede());
    }

    @Test
    void rechazaCambioAlMismoPlanYSede() {
        Plan basico = new Plan();
        basico.setId(1);
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuarioConPlan());
        when(planRepository.findById(1)).thenReturn(Optional.of(basico));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.cambiarPlan("ana@fitweb.com", new CambioPlanDTO(1, "FitWeb Norte")));

        assertEquals("Ya tienes ese plan en esa sede.", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void darDeBajaQuitaPlanYSede() {
        Usuario usuario = usuarioConPlan();
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);

        UsuarioDTO resultado = authService.darDeBaja("ana@fitweb.com");

        verify(usuarioRepository).save(usuario);
        assertNull(resultado.plan());
        assertNull(resultado.sede());
    }

    @Test
    void rechazaBajaSinMembresia() {
        Usuario usuario = new Usuario();
        usuario.setCorreo("ana@fitweb.com");
        when(usuarioRepository.findByCorreo("ana@fitweb.com")).thenReturn(usuario);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> authService.darDeBaja("ana@fitweb.com"));

        assertEquals("No tienes una membresía activa.", ex.getMessage());
    }
}
