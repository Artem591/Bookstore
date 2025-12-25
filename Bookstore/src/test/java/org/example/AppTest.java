package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @Test
    public void testApp() {
        assertTrue(true, "Пример теста");
    }

    @Test
    public void testAddition() {
        assertEquals(4, 2 + 2, "2 + 2 должно быть 4");
    }
}