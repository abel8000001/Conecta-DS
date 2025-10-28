package Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class RedSocialTest {

    private RedSocial red;

    @BeforeEach
    void setUp() {
        RedSocial.usuarios = new HashMap<>();
        red = new RedSocial();
    }

    @AfterEach
    void tearDown() {
        RedSocial.usuarios = null;
    }

    @Test
    void crearYBuscarPerfil() {
        Perfil p = new Perfil(1, "Ana", 22, "F");
        red.crearPerfil(p);
        assertSame(p, RedSocial.buscarPerfil(1));
        assertNull(RedSocial.buscarPerfil(-1));
    }

    @Test
    void eliminarPerfilExistente() {
        Perfil p = new Perfil(2, "Carlos", 30, "M");
        red.crearPerfil(p);
        red.eliminarPerfil(2);
        assertNull(RedSocial.buscarPerfil(2));
    }

    @Test
    void generarLazoAmistadBidireccional() {
        Perfil a = new Perfil(1, "A", 20, "X");
        Perfil b = new Perfil(2, "B", 21, "Y");
        red.crearPerfil(a);
        red.crearPerfil(b);

        red.generarLazoAmistad(1, 2, 4);
        assertEquals(4, a.getAmigos().get(2));
        assertEquals(4, b.getAmigos().get(1));
    }

    @Test
    void cargarPerfilesDesdeRecurso() {
        // Uses src/main/resources/perfiles.json
        red.cargarPerfilesDelArchivo();
        assertNotNull(RedSocial.usuarios);
        assertTrue(RedSocial.usuarios.size() >= 10);
        // spot check one known profile
        Perfil ana = RedSocial.buscarPerfil(1);
        assertNotNull(ana);
        assertEquals("Ana López", ana.getNombre());
        assertTrue(ana.getAmigos().containsKey(2));
    }
}
