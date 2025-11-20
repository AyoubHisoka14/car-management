package com.carapp.car.view.components;

import com.carapp.dto.CarDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class DeleteConfirmDialog extends Dialog {

    public DeleteConfirmDialog(CarDto carDto, Runnable onConfirm) {
        setHeaderTitle("Confirm Delete");
        setWidth("400px");

        Icon warningIcon = new Icon(VaadinIcon.WARNING);
        warningIcon.setSize("48px");
        warningIcon.getStyle().set("color", "var(--lumo-error-color)");

        Span message = new Span("Are you sure you want to delete this car?");
        message.getStyle().set("font-size", "var(--lumo-font-size-m)");

        Span carInfo = new Span(carDto.getYear() + " " + carDto.getMake() + " " + carDto.getModel());
        carInfo.getStyle()
                .set("font-weight", "bold")
                .set("display", "block")
                .set("margin-top", "var(--lumo-space-s)");

        VerticalLayout content = new VerticalLayout(warningIcon, message, carInfo);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setPadding(true);

        Button confirmButton = new Button("Delete", new Icon(VaadinIcon.TRASH), e -> {
            onConfirm.run();
            close();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirmButton.getStyle().set("cursor", "pointer");

        Button cancelButton = new Button("Cancel", e -> close());
        cancelButton.getStyle().set("cursor", "pointer");

        HorizontalLayout buttons = new HorizontalLayout(confirmButton, cancelButton);
        buttons.setPadding(true);
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        VerticalLayout dialogLayout = new VerticalLayout(content, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);

        add(dialogLayout);
    }
}