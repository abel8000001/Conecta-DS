package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MotorSugerenciasTest {

    @BeforeEach
    void setup() {
        RedSocial.usuarios = new HashMap<>();

        Perfil a = new Perfil(1, "A", 20, "Femenino");
        Perfil b = new Perfil(2, "B", 21, "Masculino");
        Perfil c = new Perfil(3, "C", 22, "Femenino");
        Perfil d = new Perfil(4, "D", 23, "Masculino");

        RedSocial.usuarios.put(1, a);
        RedSocial.usuarios.put(2, b);
        RedSocial.usuarios.put(3, c);
        RedSocial.usuarios.put(4, d);

        // A amigos con B (peso 5)
        a.agregarAmigo(2, 5);
        b.agregarAmigo(1, 5);
        // B amigos con C (peso 4) y D (peso 2)
        b.agregarAmigo(3, 4);
        c.agregarAmigo(2, 4);
        b.agregarAmigo(4, 2);
        d.agregarAmigo(2, 2);
    }

    @Test
    void sugerirAmigosSinFiltrosOrdenadosPorPrioridad() {
        MotorSugerencias ms = new MotorSugerencias();
        List<Perfil> sug = ms.sugerirAmigos(1);
        // Amigos de amigos de A: C (via B peso 5->4 counts as 5), D (via B peso 5->2 counts as 5)
        assertEquals(2, sug.size());
        // Both have same priority (5). Order between equals not guaranteed, but both present
        assertTrue(sug.stream().anyMatch(p -> p.getId() == 3));
        assertTrue(sug.stream().anyMatch(p -> p.getId() == 4));
    }

    @Test
    void sugerirAmigosFiltrandoGenero() {
        MotorSugerencias ms = new MotorSugerencias();
        List<Perfil> sug = ms.sugerirAmigos(1, "Femenino");
        assertEquals(1, sug.size());
        assertEquals(3, sug.get(0).getId());
    }

    @Test
    void sugerirAmigosFiltrandoEdad() {
        MotorSugerencias ms = new MotorSugerencias();
        List<Perfil> sug = ms.sugerirAmigos(1, 23, 30);
        assertEquals(1, sug.size());
        assertEquals(4, sug.get(0).getId());
    }

    @Test
    void invalidInputsReturnEmpty() {
        MotorSugerencias ms = new MotorSugerencias();
        assertTrue(ms.sugerirAmigos(-1).isEmpty());
        assertTrue(ms.sugerirAmigos(1, "").isEmpty());
        assertTrue(ms.sugerirAmigos(1, 5, 3).isEmpty());
        assertTrue(ms.sugerirAmigos(1, null, 5, 3).isEmpty());
    }
}
