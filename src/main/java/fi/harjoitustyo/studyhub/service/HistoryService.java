package fi.harjoitustyo.studyhub.service;

import fi.harjoitustyo.studyhub.domain.AuditableEntity;
import fi.harjoitustyo.studyhub.domain.HistoryEvent;
import fi.harjoitustyo.studyhub.repository.HistoryEventRepository;
import org.springframework.stereotype.Service;

@Service
public class HistoryService {
    private final HistoryEventRepository historyEvents;

    public HistoryService(HistoryEventRepository historyEvents) {
        this.historyEvents = historyEvents;
    }

    public void created(AuditableEntity entity, String summary) {
        record(entity, "CREATED", summary);
    }

    public void updated(AuditableEntity entity, String summary) {
        record(entity, "UPDATED", summary);
    }

    public void deleted(AuditableEntity entity, String summary) {
        record(entity, "DELETED", summary);
    }

    private void record(AuditableEntity entity, String action, String summary) {
        Long id = entity.getId() == null ? 0L : entity.getId();
        historyEvents.save(new HistoryEvent(entity.getClass().getSimpleName(), id, action, summary));
    }
}
