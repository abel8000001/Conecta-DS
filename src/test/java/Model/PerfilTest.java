package Model;

import Service.WeightedQuickUnionUF;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class PerfilTest {

    @BeforeEach
    void resetUsers() {
        RedSocial.usuarios = new HashMap<>();
    }

    @Test
    void constructorSetsDefaultsAndValidation() {
        Perfil p1 = new Perfil(-5, null, -1, null);
        assertEquals(-1, p1.getId());
        assertEquals("Desconocido", p1.getNombre());
        assertEquals(0, p1.getEdad());
        assertEquals("No especificado", p1.getGenero());
        assertNotNull(p1.getAmigos());
    }

    @Test
    void settersValidateValues() {
        Perfil p = new Perfil(1, "Ana", 22, "F");
        p.setNombre("Ana López");
        assertEquals("Ana López", p.getNombre());

        p.setEdad(30);
        assertEquals(30, p.getEdad());

        p.setGenero("Femenino");
        assertEquals("Femenino", p.getGenero());

        // invalid values should not override with bad state
        p.setId(-10);
        assertEquals(1, p.getId());
    }

    @Test
    void agregarYObtenerCalidadAmistad() {
        Perfil a = new Perfil(1, "A", 20, "X");
        a.agregarAmigo(2, 4);
        assertEquals(4, a.obtenerCalidadAmistad(2));
        assertEquals(0, a.obtenerCalidadAmistad(999));
    }

    @Test
    void construirArbolConAmigosConectaNodos() {
        Perfil a = new Perfil(1, "A", 20, "X");
        a.getAmigos().put(2, 3);
        a.getAmigos().put(3, 5);

        a.construirArbol(10);

        try {
            var field = Perfil.class.getDeclaredField("arbol");
            field.setAccessible(true);
            WeightedQuickUnionUF uf = (WeightedQuickUnionUF) field.get(a);
            assertEquals(uf.find(1), uf.find(2));
            assertEquals(uf.find(1), uf.find(3));
        } catch (ReflectiveOperationException e) {
            fail(e);
        }
    }

    @Test
    void equalsAndHashCodeById() {
        Perfil p1 = new Perfil(7, "A", 20, "X");
        Perfil p2 = new Perfil(7, "B", 25, "Y");
        Perfil p3 = new Perfil(8, "C", 22, "Z");
        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}
