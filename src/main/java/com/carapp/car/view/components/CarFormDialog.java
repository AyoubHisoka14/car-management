package com.carapp.car.view.components;

import com.carapp.auth.model.User;
import com.carapp.company.model.Company;
import com.carapp.company.service.CompanyService;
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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CarFormDialog extends Dialog {

    private final CompanyService companyService;
    private final CarDto carDto;
    private final User currentUser;

    public CarFormDialog(CompanyService companyService, CarDto carDto, User currentUser, boolean isEditMode, Function<CarDto, Boolean> onSave) {
        this.companyService = companyService;
        this.carDto = carDto;
        this.currentUser = currentUser;

        setHeaderTitle(isEditMode ? "Edit Car" : "Add New Car");
        setWidth("500px");

        FormLayout formLayout = createCarForm(isEditMode);

        Button saveButton = new Button("Save", new Icon(VaadinIcon.CHECK), e -> {
            boolean success = onSave.apply(carDto);
            if (success) {
                close();
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancel", e -> close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        buttons.setPadding(true);
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout dialogLayout = new VerticalLayout(formLayout, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);

        add(dialogLayout);
    }

    private FormLayout createCarForm(boolean isEditMode) {
        FormLayout formLayout = new FormLayout();
        formLayout.getStyle().set("padding", "var(--lumo-space-m)");

        TextField finField = new TextField("FIN");
        finField.setValue(carDto.getFin() != null ? carDto.getFin() : "");
        finField.addValueChangeListener(e -> carDto.setFin(e.getValue()));
        finField.setRequired(true);

        TextField makeField = new TextField("Make");
        makeField.setValue(carDto.getMake() != null ? carDto.getMake() : "");
        makeField.addValueChangeListener(e -> carDto.setMake(e.getValue()));
        makeField.setRequired(true);

        TextField modelField = new TextField("Model");
        modelField.setValue(carDto.getModel() != null ? carDto.getModel() : "");
        modelField.addValueChangeListener(e -> carDto.setModel(e.getValue()));
        modelField.setRequired(true);

        IntegerField yearField = new IntegerField("Year");
        yearField.setValue(carDto.getYear());
        yearField.addValueChangeListener(e -> carDto.setYear(e.getValue() != null ? e.getValue() : 0));
        yearField.setMin(1900);
        yearField.setMax(2025);

        TextField colorField = new TextField("Color");
        colorField.setValue(carDto.getColor() != null ? carDto.getColor() : "");
        colorField.addValueChangeListener(e -> carDto.setColor(e.getValue()));
        colorField.setRequired(true);

        NumberField priceField = new NumberField("Price ($)");
        priceField.setValue(carDto.getPrice());
        priceField.addValueChangeListener(e -> carDto.setPrice(e.getValue() != null ? e.getValue() : 0.0));
        priceField.setMin(1);

        IntegerField mileageField = new IntegerField("Mileage (km)");
        mileageField.setValue(carDto.getMileage());
        mileageField.addValueChangeListener(e -> carDto.setMileage(e.getValue() != null ? e.getValue() : 0));
        mileageField.setMin(1);


        MultiSelectComboBox<CompanyDto> companyDropdown = new MultiSelectComboBox<>("Company");

        List<CompanyDto> allCompanies = companyService.getCompaniesByOwner(currentUser);

        if (allCompanies.isEmpty()) {
            companyDropdown.setPlaceholder("No companies available");
            companyDropdown.setEnabled(false);
        } else {
            companyDropdown.setPlaceholder("Select companies");
            companyDropdown.setItems(allCompanies);
            companyDropdown.setItemLabelGenerator(CompanyDto::getName);
            companyDropdown.addValueChangeListener(e -> carDto.setCompanies(companyDropdown.getValue().stream().toList()));
            if (isEditMode) {
                Set<CompanyDto> selectedCompanies = allCompanies.stream()
                        .filter(company -> carDto.getCompanies().contains(company))
                        .collect(Collectors.toSet());
                companyDropdown.setValue(selectedCompanies);
            }
            companyDropdown.setEnabled(true);
        }

        formLayout.add(finField, makeField, modelField, colorField, priceField, mileageField, companyDropdown);

        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("400px", 2)
        );
        formLayout.setColspan(companyDropdown, 2);

        return formLayout;
    }
}