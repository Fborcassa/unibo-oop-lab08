package it.unibo.deathnote.api;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DeathNoteImpl implements DeathNote {

    public final static int RULES_NUMBER = 13;

    private Map<String, Death> notebook;
    private String lastWrittenName;

    private static final class Death{
        
        private final String DEFAULT_DEATH_CAUSE = "heart attack";
        
        private final String cause;
        private final String details;

        /* codice implementabile con Factory */
        private Death(String cause, String details) {
            this.cause = cause;
            this.details = details;
        }

        private Death() {
            cause = DEFAULT_DEATH_CAUSE;
            details = "";
        }

        private Death writeCause(String cause){
            return new Death(cause, this.details);
            
        }

        private Death writeDetails(String details){
            return new Death(this.cause, details);
        }

        /*nelle soluzioni, l'oggetto viene modificato, restituito e poi sostituito con quello vecchio. 
        Non c'è un modo per implementare un set direttamente? o magari non è conveniente? */
    }

    public DeathNoteImpl(){
        notebook = new HashMap<String, Death>();
    }

    @FunctionalInterface 
    private interface DeathEditor{
        Death call(Death death);
    }

    private Death updateDeath(DeathEditor operation){
        final Death myDeath = notebook.get(lastWrittenName);
        return operation.call(myDeath);
    }

    @Override
    public String getRule(int ruleNumber) throws IllegalArgumentException {
        if (ruleNumber <= 0 || ruleNumber > RULES_NUMBER) {
            throw new IllegalArgumentException("Error: rule number " + ruleNumber + " is nonexistent");
        }
        return DeathNote.RULES.get(ruleNumber + 1); //using a magic number for indexing reasons
    }

    @Override
    public void writeName(String name) {
        Objects.requireNonNull(name);
        if (name.isBlank()) { return; }
        lastWrittenName = name;
        this.notebook.computeIfAbsent(name, k -> new Death());
    }

    @Override
    public boolean writeDeathCause(String cause) {
        try {
            Objects.requireNonNull(lastWrittenName);
        } catch (NullPointerException e) {
            throw new NullPointerException("error, a name must be written before the cause of death");
        }
        notebook.put(lastWrittenName, updateDeath((d) -> d.writeCause(cause)));
        return true;
    }

    @Override
    public boolean writeDetails(String details) {
        Objects.requireNonNull(lastWrittenName);
        //TODO fare check
        notebook.put(lastWrittenName, updateDeath((d) -> d.writeDetails(details)));
        return true;
    }

    @Override
    public String getDeathCause(String name) {
        return notebook.get(name).cause;
    }

    @Override
    public String getDeathDetails(String name) {
        return notebook.get(name).details;
    }

    @Override
    public boolean isNameWritten(String name) {
        return notebook.containsKey(name);
    }
    
}
