package com.carapp.car.view.components;


import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class AddButton extends Div {

    public AddButton(String title, Runnable onClick) {
        getStyle()
                .set("border", "2px dashed var(--lumo-contrast-30pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background-color", "var(--lumo-contrast-5pct)")
                .set("cursor", "pointer")
                .set("transition", "all 0.3s ease")
                .set("width", "300px")
                .set("padding", "var(--lumo-space-m)");

        // Hover effects
        getElement().addEventListener("mouseenter", e -> {
            getStyle()
                    .set("border-color", "var(--lumo-primary-color)")
                    .set("background-color", "var(--lumo-primary-color-10pct)")
                    .set("transform", "translateY(-2px)")
                    .set("box-shadow", "0 4px 8px rgba(0,0,0,0.2)");
        });

        getElement().addEventListener("mouseleave", e -> {
            getStyle()
                    .set("border-color", "var(--lumo-contrast-30pct)")
                    .set("background-color", "var(--lumo-contrast-5pct)")
                    .set("transform", "translateY(0)")
                    .set("box-shadow", "none");
        });

        getElement().addEventListener("click", e -> onClick.run());

        Icon carIcon = new Icon(VaadinIcon.PLUS_CIRCLE);
        carIcon.setSize("32px");
        carIcon.getStyle().set("color", "var(--lumo-primary-color)");

        Span text = new Span(title);
        text.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("font-weight", "600")
                .set("color", "var(--lumo-primary-text-color)");

        HorizontalLayout content = new HorizontalLayout(carIcon, text);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        content.setSpacing(true);
        content.setWidthFull();

        add(content);
    }
}