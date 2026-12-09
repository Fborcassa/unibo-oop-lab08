package it.unibo.deathnote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static it.unibo.deathnote.api.DeathNoteImpl.RULES_NUMBER;
import static it.unibo.deathnote.api.DeathNote.RULES;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.deathnote.TestDeathNote.ExceptionThrowerInterface;
import it.unibo.deathnote.api.DeathNote;
import it.unibo.deathnote.api.DeathNoteImpl;

class TestDeathNote {

    private DeathNoteImpl notebook;

    @FunctionalInterface 
    interface ExceptionThrowerInterface{
        void run();
    }
    
    /* allows to check if thrown exception is an illegalState. needs to be used along with a condition */
    @FunctionalInterface
    private interface IllegalStateThrower extends ExceptionThrowerInterface { }

    @FunctionalInterface
    private interface IllegalArgumentThrower extends ExceptionThrowerInterface { }

    @FunctionalInterface
    private interface NullPointerThrower extends ExceptionThrowerInterface { }

    static void assertThrows(final ExceptionThrowerInterface exceptionThrower) {
        try {
            exceptionThrower.run();
            fail("Exception was expected, but not thrown");
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException e) { /* using | so that both arguments get evaluated */
            assertTrue(exceptionThrower instanceof IllegalArgumentThrower && e instanceof IllegalArgumentException
                || e instanceof IllegalStateException && exceptionThrower instanceof IllegalStateThrower
                || e instanceof NullPointerException && exceptionThrower instanceof NullPointerThrower
            );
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
        for (final int index: List.of(-1, 0, RULES_NUMBER + 1)) {
            /* we explicitly pass the IllegalArgumentThrower interface because we expect the error
            to be of type IllegalArgument, so we need to check that the error is an instance both of this interface (the error we expect)
            AND the actual error type we're expecting */
            assertThrows((IllegalArgumentThrower) () -> notebook.getRule(index));
        }

    }

    /** No rule is empty or null in the DeathNote rules. */
    @Test
    void testNoNullRules() {
        for(int index = 0; index < RULES.size(); index++){
            assertNotNull(RULES.get(index));
            assertFalse(RULES.get(index).isBlank());
        }
    }
    
    /**The human whose name is written in the DeathNote will eventually die. */
    @Test
    void testWriteHuman() {
        final String name = "L Lawliet";
        final String anothername = "Misa Misa";
        final String emptyname = "";
        assertFalse(notebook.isNameWritten(name));
        notebook.writeName(name);

        assertTrue(notebook.isNameWritten(name));
        notebook.writeName(emptyname);
        assertFalse(notebook.isNameWritten(emptyname));
        assertFalse(notebook.isNameWritten(anothername));
    }

    /**If the cause of death is written within the next 40 milliseconds of writing the person's name, it will happen.
    If the cause of death is not specified, the person will simply die of a heart attack. */
    @Test
    void testActualDeath() {
        assertThrows((NullPointerThrower) () -> notebook.writeDeathCause("struck by lightning"));
    }
}