package com.carapp.car.view.components;

import com.carapp.dto.CarDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.util.List;
import java.util.function.Consumer;

public class CarTableView extends Grid<CarDto> {

    public CarTableView(Consumer<CarDto> onEdit, Consumer<CarDto> onDelete, String currentUsername) {
        setWidthFull();
        setHeightFull();

        addColumn(CarDto::getMake).setHeader("Make").setSortable(true).setResizable(true);
        addColumn(CarDto::getModel).setHeader("Model").setSortable(true).setResizable(true);
        addColumn(CarDto::getYear).setHeader("Year").setSortable(true).setResizable(true);
        addColumn(CarDto::getColor).setHeader("Color").setSortable(true).setResizable(true);
        addColumn(CarDto::getFin).setHeader("FIN").setSortable(true).setResizable(true);
        addColumn(CarDto::getOwnerUsername).setHeader("Owner").setSortable(true).setResizable(true);

        addComponentColumn(carDto -> {
            boolean isOwner = carDto.getOwnerUsername().equals(currentUsername);

            if (isOwner) {
                Button editButton = new Button(new Icon(VaadinIcon.EDIT), e -> onEdit.accept(carDto));
                editButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
                editButton.setTooltipText("Edit");

                Button deleteButton = new Button(new Icon(VaadinIcon.TRASH), e -> onDelete.accept(carDto));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
                deleteButton.setTooltipText("Delete");

                HorizontalLayout actions = new HorizontalLayout(editButton, deleteButton);
                actions.setSpacing(false);
                return actions;
            } else {
                return new HorizontalLayout(); // Empty layout for non-owners
            }
        }).setHeader("Actions").setWidth("120px").setFlexGrow(0);

        getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");
    }

    public void setCarData(List<CarDto> cars) {
        setItems(cars);
    }
}