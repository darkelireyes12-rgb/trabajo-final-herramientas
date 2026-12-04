package com.example.demo.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.UsuarioAdminDTO;
import com.example.demo.dto.UsuarioDTO;
import com.example.demo.entidades.Usuario;
import com.example.demo.excepcion.ReglaNegocioException;
import com.example.demo.repositorio.PlanRepository;
import com.example.demo.repositorio.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    private static final String CORREO_ADMIN = "admin1@fitweb.com";

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PlanRepository planRepository;

    @InjectMocks
    private AdminService adminService;

    private Usuario admin;
    private Usuario socio;

    @BeforeEach
    void preparar() {
        admin = new Usuario();
        admin.setId(1);
        admin.setCorreo(CORREO_ADMIN);
        admin.setTelefono("900000001");

        socio = new Usuario();
        socio.setId(2);
        socio.setCorreo("socio@fitweb.com");
        socio.setTelefono("900000002");
    }

    @Test
    void impideQueElAdminEliminePropiaCuenta() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(admin));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> adminService.eliminar(1, CORREO_ADMIN));

        assertEquals("No puedes eliminar tu propia cuenta.", ex.getMessage());
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }

    @Test
    void permiteEliminarOtroUsuario() {
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(socio));

        adminService.eliminar(2, CORREO_ADMIN);

        verify(usuarioRepository).delete(socio);
    }

    @Test
    void impideQueElAdminCambieSuPropioCorreo() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(admin));
        UsuarioAdminDTO dto = new UsuarioAdminDTO("nuevo-admin@fitweb.com", "900000001", null);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> adminService.editar(1, dto, CORREO_ADMIN));

        assertEquals("No puedes cambiar tu propio correo desde el panel.", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void permiteEditarTelefonoDeOtroUsuario() {
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(socio));
        UsuarioAdminDTO dto = new UsuarioAdminDTO("socio@fitweb.com", " 955555555 ", null);

        UsuarioDTO resultado = adminService.editar(2, dto, CORREO_ADMIN);

        verify(usuarioRepository).save(socio);
        assertEquals("955555555", resultado.telefono());
    }
}
