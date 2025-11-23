package com.carapp.car.view.components;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import lombok.Getter;

import java.util.function.Consumer;

public class FilterSidebar extends VerticalLayout {

    private final TextField searchField;
    private final RadioButtonGroup<String> filterRadio;

    public FilterSidebar(boolean isCarView, Consumer<FilterChange> onFilterChange) {
        setWidth("280px");
        getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("padding", "var(--lumo-space-l)")
                .set("border-right", "1px solid var(--lumo-contrast-10pct)")
                .set("border-top", "1px solid var(--lumo-contrast-10pct)");

        Icon filterIcon = new Icon(VaadinIcon.FILTER);
        filterIcon.getStyle().set("color", "var(--lumo-primary-color)");
        H3 filterTitle = new H3("Filters");

        HorizontalLayout titleLayout = new HorizontalLayout(filterIcon, filterTitle);
        titleLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        titleLayout.setPadding(false);

        searchField = new TextField();
        searchField.setPlaceholder("Search cars...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setWidthFull();
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> notifyFilterChange(onFilterChange));

        filterRadio = new RadioButtonGroup<>();
        filterRadio.setLabel("Show");
        filterRadio.setItems("All Cars", "My Cars");
        filterRadio.setValue("All Cars");
        filterRadio.addValueChangeListener(e -> notifyFilterChange(onFilterChange));

        filterRadio.setVisible(isCarView);
        add(titleLayout, searchField, filterRadio);
        setPadding(false);
        setSpacing(true);
    }

    private void notifyFilterChange(Consumer<FilterChange> listener) {
        FilterChange change = new FilterChange(
                searchField.getValue(),
                "My Cars".equals(filterRadio.getValue()),
                "Company Cars".equals(filterRadio.getValue())
        );
        listener.accept(change);
    }

    public static class FilterChange {
        private final String searchTerm;
        private final boolean showOnlyOwn;

        public FilterChange(String searchTerm, boolean showOnlyOwn, boolean shownOnlyCompanyCars) {
            this.searchTerm = searchTerm;
            this.showOnlyOwn = showOnlyOwn;
        }

        public String getSearchTerm() {
            return searchTerm;
        }

        public boolean isShowOnlyOwn() {
            return showOnlyOwn;
        }
    }
}