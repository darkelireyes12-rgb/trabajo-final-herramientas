package com.example.demo.util;

import com.example.demo.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidacionesTest {

    @Test
    void normalizaCorreoEliminandoEspaciosYMayusculas() {
        assertEquals("usuario@fitweb.com", Validaciones.normalizarCorreo("  Usuario@FitWeb.COM  "));
    }

    @Test
    void rechazaClaveMenorASeisCaracteres() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.validarClave("12345"));
    }

    @Test
    void rechazaClaveConSoloEspacios() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.validarClave("      "));
    }
}