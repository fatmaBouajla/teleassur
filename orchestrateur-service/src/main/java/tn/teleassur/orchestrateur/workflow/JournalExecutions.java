package tn.teleassur.orchestrateur.workflow;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

// Journal en memoire des executions, la plus recente en tete
@Component
public class JournalExecutions {

    private final Deque<Execution> executions = new ConcurrentLinkedDeque<>();

    public void ajouter(Execution execution) {
        executions.addFirst(execution);
    }

    public List<Execution> lister() {
        return new ArrayList<>(executions);
    }
}
