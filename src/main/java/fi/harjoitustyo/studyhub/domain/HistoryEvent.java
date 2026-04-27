package fi.harjoitustyo.studyhub.domain;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Entity
public class HistoryEvent extends AuditableEntity {
    @NotBlank
    private String entityName;

    @NotNull
    private Long entityId;

    @NotBlank
    private String action;

    @NotBlank
    private String summary;

    @NotNull
    private Instant happenedAt = Instant.now();

    public HistoryEvent() {
    }

    public HistoryEvent(String entityName, Long entityId, String action, String summary) {
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.summary = summary;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Instant getHappenedAt() {
        return happenedAt;
    }

    public void setHappenedAt(Instant happenedAt) {
        this.happenedAt = happenedAt;
    }
}
