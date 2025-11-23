package com.carapp.car.view.components;

import com.carapp.company.model.Company;
import com.carapp.dto.CarDto;
import com.carapp.dto.CompanyDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.stream.Collectors;

public class CarCard extends Div {

    private final CarDto carDto;

    public CarCard(CarDto carDto, boolean isOwner, boolean isCompanyCard, Runnable onEdit, Runnable onDelete) {
        this.carDto = carDto;

        getStyle()
                .set("border", "1px solid var(--lumo-contrast-30pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "0")
                .set("background-color", "var(--lumo-base-color)")
                .set("transition", "all 0.3s ease")
                .set("flex", "1 1")
                .set("min-width", "400px")
                .set("max-width", "calc(33% - var(--lumo-space-m))")
                .set("display", "flex")
                .set("flex-direction", "column");

        getElement().addEventListener("mouseenter", e -> {
            getStyle()
                    .set("transform", "translateY(-2px)")
                    .set("box-shadow", "0 4px 10px rgba(0,0,0,0.2)");
        });
        getElement().addEventListener("mouseleave", e -> {
            getStyle()
                    .set("transform", "translateY(0)")
                    .set("box-shadow", "none");
        });

        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setWidthFull();
        mainLayout.setPadding(false);
        mainLayout.setSpacing(false);
        mainLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        mainLayout.getStyle().set("flex", "1");

        Div logoSection = createLogoSection();
        logoSection.setWidth("40%");

        VerticalLayout infoSection = createInfoSection(isCompanyCard);
        mainLayout.add(logoSection, infoSection);

        if (isOwner) {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle()
                    .set("padding", "var(--lumo-space-s)")
                    .set("gap", "var(--lumo-space-s)");
            actions.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

            Button editButton = new Button("Edit", new Icon(VaadinIcon.EDIT), e -> onEdit.run());
            editButton.getStyle()
                    .set("background-color", "var(--lumo-primary-color-10pct)")
                    .set("cursor", "pointer")
                    .set("width", "40%");


            Button deleteButton = new Button("Delete", new Icon(VaadinIcon.TRASH), e -> onDelete.run());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
            deleteButton.getStyle()
                    .set("background-color", "var(--lumo-error-color-10pct)")
                    .set("cursor", "pointer")
                    .set("width", "40%");

            actions.add(editButton, deleteButton);
            add(mainLayout, actions);
        } else if (isCompanyCard) {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle()
                    .set("padding", "var(--lumo-space-s)")
                    .set("gap", "var(--lumo-space-s)");
            actions.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

            Button deleteButton = new Button("Remove from Company", new Icon(VaadinIcon.TRASH), e -> onDelete.run());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
            deleteButton.getStyle()
                    .set("background-color", "var(--lumo-error-color-10pct)")
                    .set("cursor", "pointer")
                    .set("width", "60%");

            actions.add(deleteButton);
            add(mainLayout, actions);
        } else {
            add(mainLayout);
        }
    }

    private Div createLogoSection() {
        Div logoContainer = new Div();
        logoContainer.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("min-width", "150px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("border-radius", "var(--lumo-border-radius-l) 0 0 var(--lumo-border-radius-l)");

        Icon carIcon = new Icon(VaadinIcon.CAR);
        carIcon.setSize("80px");
        carIcon.getStyle()
                .set("color", "white");

        VerticalLayout content = new VerticalLayout(carIcon);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        content.setPadding(true);
        content.setSpacing(false);

        logoContainer.add(content);
        return logoContainer;
    }

    private VerticalLayout createInfoSection(boolean isCompanyCard) {
        VerticalLayout info = new VerticalLayout();
        info.setPadding(true);
        info.setSpacing(true);

        Span title = new Span(carDto.getMake() + " " + carDto.getModel());
        title.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("font-weight", "bold")
                .set("color", "var(--lumo-header-text-color)");

        Div detailsGrid = new Div();
        detailsGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "1fr 1fr")
                .set("gap", "var(--lumo-space-s) var(--lumo-space-xl)");

        detailsGrid.add(
                createDetailItem(VaadinIcon.BARCODE, "FIN", carDto.getFin()),
                createDetailItem(VaadinIcon.USER, "Owner", carDto.getOwnerUsername()),
                createDetailItem(VaadinIcon.PAINTBRUSH, "Color", carDto.getColor())
        );
        if (!isCompanyCard) {
            detailsGrid.add(
                createDetailItem(VaadinIcon.BUILDING, "Company",
                        carDto.getCompanies().isEmpty() ? "No Companies" :
                                carDto.getCompanies().stream().map(CompanyDto::getName).collect(Collectors.joining(", "))
                )
            );
        }
        if (carDto.getPrice() > 0) {
            detailsGrid.add(createDetailItem(VaadinIcon.DOLLAR, "Price", String.valueOf((int) carDto.getPrice())));
        }
        if (carDto.getMileage() > 0) {
            detailsGrid.add(createDetailItem(VaadinIcon.DOLLAR, "Mileage", carDto.getMileage() + " km"));
        }

        info.add(title, detailsGrid);
        return info;
    }

    private Div createDetailItem(VaadinIcon iconType, String label, String value) {
        Div item = new Div();
        item.getStyle()
                .set("display", "flex")
                .set("gap", "var(--lumo-space-xs)")
                .set("padding", "var(--lumo-space-xs) 0")
                .set("align-items", "center");

        Icon icon = new Icon(iconType);
        icon.setSize("16px");
        icon.getStyle().set("color", "var(--lumo-secondary-text-color)")
                .set("flex-shrink", "0");

        Div textWrapper = new Div();
        textWrapper.getStyle()
                .set("white-space", "normal")
                .set("overflow-wrap", "break-word")
                .set("flex", "1");

        Span text = new Span(value);
        text.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-body-text-color)");

        textWrapper.add(text);

        item.add(icon, textWrapper);
        return item;
    }

}