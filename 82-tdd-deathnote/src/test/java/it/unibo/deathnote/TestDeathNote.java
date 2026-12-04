package it.unibo.deathnote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static it.unibo.deathnote.api.DeathNoteImpl.RULES_NUMBER;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.deathnote.api.DeathNoteImpl;

class TestDeathNote {

    private DeathNoteImpl notebook;

    @FunctionalInterface 
    interface ExceptionThrowerInterface{
        void run();
    }

    static void assertThrows(final ExceptionThrowerInterface exceptionThrower) {
        try {
            exceptionThrower.run();
            fail("Exception was expected, but not thrown");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
            assertFalse(e.getMessage().isBlank());
        }
    }

    @BeforeEach
    void init(){
        notebook = new DeathNoteImpl();
    }

    /**
     * tests that Rule number 0 and negative rules do not exist in the DeathNote rules.
     */
    @Test
    void testOne() {
        notebook = new DeathNoteImpl();
        for (final int index: List.of(-1, 0, RULES_NUMBER + 1)) {
            assertThrows(() -> notebook.getRule(index));
        }

    }

}