package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import fi.harjoitustyo.studyhub.domain.HistoryEvent;
import fi.harjoitustyo.studyhub.repository.HistoryEventRepository;
import jakarta.annotation.security.PermitAll;

@Route(value = "history", layout = MainLayout.class)
@PageTitle("History")
@PermitAll
public class HistoryView extends VerticalLayout {
    public HistoryView(HistoryEventRepository historyEvents) {
        setSizeFull();
        Grid<HistoryEvent> grid = new Grid<>(HistoryEvent.class, false);
        grid.addColumn(HistoryEvent::getHappenedAt).setHeader("Time").setAutoWidth(true);
        grid.addColumn(HistoryEvent::getEntityName).setHeader("Entity");
        grid.addColumn(HistoryEvent::getEntityId).setHeader("ID");
        grid.addColumn(HistoryEvent::getAction).setHeader("Action");
        grid.addColumn(HistoryEvent::getSummary).setHeader("Summary").setAutoWidth(true);
        grid.setItems(historyEvents.findTop100ByOrderByHappenedAtDesc());
        grid.setSizeFull();
        add(new H2("Entity history timeline"), grid);
        expand(grid);
    }
}
