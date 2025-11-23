package com.carapp.company.view.components;

import com.carapp.dto.CarDto;
import com.carapp.dto.CompanyDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CompanyFormDialog extends Dialog {

    private final CompanyDto companyDto;
    private final boolean isEditMode;

    public CompanyFormDialog(CompanyDto companyDto, boolean isEditMode, List<CarDto> availableCars, Function<CompanyDto, Boolean> onSave) {
        this.companyDto = companyDto;
        this.isEditMode = isEditMode;

        setHeaderTitle(isEditMode ? "Edit Company" : "Add New Company");
        setWidth("500px");

        FormLayout formLayout = createCompanyForm(availableCars);

        Button saveButton = new Button("Save", new Icon(VaadinIcon.CHECK), e -> {
            boolean success = onSave.apply(companyDto);
            if (success) {
                close();
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancel", e -> close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        buttons.setPadding(true);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout dialogLayout = new VerticalLayout(formLayout, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);

        add(dialogLayout);
    }

    private FormLayout createCompanyForm(List<CarDto> availableCars) {
        FormLayout formLayout = new FormLayout();
        formLayout.getStyle().set("padding", "var(--lumo-space-m)");

        TextField nameField = new TextField("Company Name");
        nameField.setValue(companyDto.getName() != null ? companyDto.getName() : "");
        nameField.addValueChangeListener(e -> companyDto.setName(e.getValue()));
        nameField.setRequired(true);
        nameField.setWidthFull();

        MultiSelectComboBox<CarDto> carsComboBox = new MultiSelectComboBox<>("Cars");

        if (availableCars.isEmpty()) {
            carsComboBox.setPlaceholder("No cars available");
            carsComboBox.setEnabled(false);
        } else {
            carsComboBox.setPlaceholder("Select cars");
            carsComboBox.setItems(availableCars);
            carsComboBox.setItemLabelGenerator(car -> car.getMake() + " " + car.getModel() + " (" + car.getFin() + ")");
            carsComboBox.setWidthFull();

            if (isEditMode) {
                Set<CarDto> selectedCars = availableCars.stream()
                        .filter(car -> companyDto.getCars().contains(car))
                        .collect(Collectors.toSet());
                carsComboBox.setValue(selectedCars);
            }

        }

        carsComboBox.addValueChangeListener(e -> {
            companyDto.setCars(new ArrayList<>(e.getValue()));
        });

        formLayout.add(nameField, carsComboBox);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        return formLayout;
    }
}