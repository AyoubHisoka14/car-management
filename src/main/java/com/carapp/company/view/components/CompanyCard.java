package com.carapp.company.view.components;

import com.carapp.dto.CompanyDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class CompanyCard extends Div {

    public CompanyCard(CompanyDto companyDto, Runnable onEdit, Runnable onDelete) {
        addClassName("company-card");
        getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "0")
                .set("background-color", "var(--lumo-base-color)")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
                .set("flex", "1 1")
                .set("max-width", "600px")
                .set("height", "250px");

        Div logoSection = createLogoSection();
        logoSection.setWidth("40%");

        H3 companyName = new H3(companyDto.getName());
        companyName.getStyle().set("margin", "0");

        int carCount = companyDto.getCars() != null ? companyDto.getCars().size() : 0;
        Span carCountSpan = new Span(carCount + " car(s)");
        carCountSpan.getStyle()
                .set("color", "var(--lumo-secondary-text-color)")
                .set("font-size", "var(--lumo-font-size-s)");

        VerticalLayout infoLayout = new VerticalLayout(companyName, carCountSpan);
        infoLayout.setPadding(false);
        infoLayout.setSpacing(false);
        infoLayout.setHeightFull();
        infoLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Button editButton = new Button("Edit / Add Cars", new Icon(VaadinIcon.EDIT), e -> onEdit.run());
        editButton.getStyle()
                .set("background-color", "var(--lumo-primary-color-10pct)")
                .set("cursor", "pointer");
        editButton.setWidth("40%");

        Button deleteButton = new Button("Delete", new Icon(VaadinIcon.TRASH), e -> onDelete.run());
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteButton.getStyle()
                .set("background-color", "var(--lumo-error-color-10pct)")
                .set("cursor", "pointer");
        deleteButton.setWidth("40%");

        HorizontalLayout buttonsLayout = new HorizontalLayout(editButton, deleteButton);
        buttonsLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        buttonsLayout.setWidthFull();
        buttonsLayout.setSpacing(true);
        buttonsLayout.setPadding(true);

        HorizontalLayout mainLayout = new HorizontalLayout(logoSection, infoLayout);
        mainLayout.setWidthFull();
        mainLayout.expand(infoLayout);
        mainLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        mainLayout.getStyle().set("flex", "1");

        VerticalLayout contentLayout = new VerticalLayout(mainLayout, buttonsLayout);
        contentLayout.setPadding(false);
        contentLayout.setSpacing(false);
        contentLayout.setHeightFull();
        contentLayout.expand(mainLayout);

        add(contentLayout);
    }

    private Div createLogoSection() {
        Div logoContainer = new Div();
        logoContainer.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("min-width", "150px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("border-radius", "var(--lumo-border-radius-l) 0 0 var(--lumo-border-radius-l)")
                .set("height", "100%");

        Icon carIcon = new Icon(VaadinIcon.BUILDING);
        carIcon.setSize("90px");
        carIcon.getStyle()
                .set("color", "white");

        VerticalLayout content = new VerticalLayout(carIcon);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        content.setPadding(true);
        content.setSpacing(false);
        content.setHeightFull();

        logoContainer.add(content);
        return logoContainer;
    }
}