import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void hasMainMethodWithProperSignature() throws Exception {
        Class<?> clazz = Class.forName("Main");
        Method m = clazz.getDeclaredMethod("main", String[].class);
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()));
        assertEquals(void.class, m.getReturnType());
    }
}
