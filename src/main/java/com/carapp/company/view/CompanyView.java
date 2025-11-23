package com.carapp.company.view;

import com.carapp.auth.model.User;
import com.carapp.auth.service.UserService;
import com.carapp.car.service.CarService;
import com.carapp.car.view.components.AddButton;
import com.carapp.car.view.components.CarCard;
import com.carapp.car.view.components.FilterSidebar;
import com.carapp.company.service.CompanyService;
import com.carapp.company.view.components.CompanyCard;
import com.carapp.company.view.components.CompanyFormDialog;
import com.carapp.dto.CarDto;
import com.carapp.dto.CompanyDto;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Route("companies")
@PageTitle("Company Management")
@PermitAll
public class CompanyView extends HorizontalLayout {

    private final CompanyService companyService;
    private final CarService carService;
    private final UserService userService;
    private final AuthenticationContext authContext;

    private final VerticalLayout contentContainer;
    private final H2 companyNameLabel;
    private final H2 companyCarsLabel;
    private final Button prevButton;
    private final Button nextButton;
    private final Div companyContainer;
    private final FlexLayout carsContainer;

    private User currentUser;
    private List<CompanyDto> allCompanies;
    private List<CarDto> allUserCars;
    private int currentCompanyIndex = 0;
    private String currentSearchTerm = "";

    public CompanyView(CompanyService companyService, CarService carService,
                       UserService userService, AuthenticationContext authContext) {
        this.companyService = companyService;
        this.carService = carService;
        this.userService = userService;
        this.authContext = authContext;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        loadCurrentUser();
        loadAllData();

        FilterSidebar sidebar = new FilterSidebar(false, this::onFilterChange);

        contentContainer = new VerticalLayout();
        contentContainer.setSizeFull();
        contentContainer.setPadding(true);
        contentContainer.setSpacing(true);

        HorizontalLayout topButtons = createTopButtons();

        prevButton = new Button(new Icon(VaadinIcon.ARROW_LEFT));
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        prevButton.addClickListener(e -> navigateToPreviousCompany());
        prevButton.getStyle().set("cursor", "pointer");

        companyNameLabel = new H2();
        companyNameLabel.getStyle()
                .set("margin", "0")
                .set("text-align", "center");

        nextButton = new Button(new Icon(VaadinIcon.ARROW_RIGHT));
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addClickListener(e -> navigateToNextCompany());
        nextButton.getStyle().set("cursor", "pointer");

        HorizontalLayout navigationLayout = new HorizontalLayout(prevButton, companyNameLabel, nextButton);
        navigationLayout.setWidthFull();
        navigationLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        navigationLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        navigationLayout.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("border-bottom", "1px solid var(--lumo-contrast-10pct)");

        companyContainer = new Div();
        companyContainer.setWidthFull();
        companyContainer.getStyle()
                .set("display", "flex")
                .set("justify-content", "center")
                .set("padding", "var(--lumo-space-m)");

        companyCarsLabel = new H2("Company Cars");
        companyCarsLabel.getStyle()
                .set("margin", "var(--lumo-space-m) 0 var(--lumo-space-s) var(--lumo-space-m)");


        carsContainer = new FlexLayout();
        carsContainer.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        carsContainer.getStyle()
                .set("gap", "var(--lumo-space-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("align-content", "flex-start");
        carsContainer.setWidthFull();

        VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.setSizeFull();
        mainLayout.setPadding(false);
        mainLayout.setSpacing(false);
        mainLayout.getStyle()
                .set("overflow-y", "auto")
                .set("overflow-x", "hidden");

        mainLayout.add(companyContainer, companyCarsLabel, carsContainer);

        contentContainer.add(topButtons, navigationLayout, mainLayout);

        add(sidebar, contentContainer);
        expand(contentContainer);

        updateView();
    }

    private HorizontalLayout createTopButtons() {
        HorizontalLayout buttonBar = new HorizontalLayout();
        buttonBar.setWidthFull();
        buttonBar.setPadding(false);
        buttonBar.setSpacing(true);
        buttonBar.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("background-color", "var(--lumo-base-color)");

        AddButton addCarButton = new AddButton("Add New Company", this::openAddCompanyDialog);

        Button carViewButton = new Button("Cars View", new Icon(VaadinIcon.BUILDING), e ->
                UI.getCurrent().navigate("")
        );
        carViewButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        carViewButton.getStyle()
                .set("cursor", "pointer")
                .set("text-align", "center")
                .set("font-size", "var(--lumo-font-size-l)")
                .set("transition", "all 0.3s ease");
        carViewButton.setWidth("300px");
        carViewButton.setHeightFull();

        carViewButton.getElement().addEventListener("mouseenter", e -> {
            carViewButton.getStyle()
                    .set("transform", "translateY(-2px)")
                    .set("box-shadow", "0 4px 8px rgba(0,0,0,0.2)");
        });

        carViewButton.getElement().addEventListener("mouseleave", e -> {
            carViewButton.getStyle()
                    .set("transform", "translateY(0)")
                    .set("box-shadow", "none");
        });

        buttonBar.add(addCarButton, carViewButton);
        buttonBar.setAlignItems(FlexComponent.Alignment.CENTER);
        buttonBar.setJustifyContentMode(JustifyContentMode.CENTER);

        return buttonBar;
    }

    private void loadCurrentUser() {
        authContext.getAuthenticatedUser(UserDetails.class)
                .ifPresent(userDetails ->
                        currentUser = userService.getCurrentUser(userDetails)
                );
    }

    private void loadAllData() {
        if (currentUser != null) {
            allCompanies = companyService.getCompaniesByOwner(currentUser);
            allUserCars = carService.getCarsByOwnerId(currentUser.getId());
        }
    }

    private void onFilterChange(FilterSidebar.FilterChange filterChange) {
        this.currentSearchTerm = filterChange.getSearchTerm();
        updateCurrentCompanyCars();
    }

    private void updateView() {
        if (allCompanies.isEmpty()) {
            showNoCompaniesMessage();
        } else {
            if (currentCompanyIndex >= allCompanies.size()) {
                currentCompanyIndex = 0;
            }
            updateNavigationButtons();
            updateCurrentCompany();
            updateCurrentCompanyCars();
        }
    }

    private void showNoCompaniesMessage() {
        companyNameLabel.setText("");
        prevButton.setVisible(false);
        nextButton.setVisible(false);
        companyCarsLabel.setVisible(false);
        companyContainer.removeAll();
        carsContainer.removeAll();

        Div message = new Div();
        message.getStyle()
                .set("width", "100%")
                .set("text-align", "center")
                .set("padding", "var(--lumo-space-xl)")
                .set("color", "var(--lumo-secondary-text-color)");

        Icon icon = new Icon(VaadinIcon.BUILDING);
        icon.setSize("48px");
        icon.getStyle().set("color", "var(--lumo-contrast-30pct)");

        Span text = new Span("No companies found");
        text.getStyle()
                .set("display", "block")
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin-top", "var(--lumo-space-m)");

        VerticalLayout content = new VerticalLayout(icon, text);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        message.add(content);

        companyContainer.add(message);
    }

    private void updateNavigationButtons() {
        CompanyDto currentCompany = allCompanies.get(currentCompanyIndex);
        companyNameLabel.setText(currentCompany.getName());

        prevButton.setEnabled(currentCompanyIndex > 0);
        nextButton.setEnabled(currentCompanyIndex < allCompanies.size() - 1);
    }

    private void updateCurrentCompany() {
        companyContainer.removeAll();

        if (allCompanies.isEmpty()) {
            return;
        }

        CompanyDto currentCompany = allCompanies.get(currentCompanyIndex);

        CompanyCard companyCard = new CompanyCard(
                currentCompany,
                () -> openEditCompanyDialog(currentCompany),
                () -> confirmDeleteCompany(currentCompany)
        );

        companyContainer.add(companyCard);
    }

    private void updateCurrentCompanyCars() {
        carsContainer.removeAll();

        if (allCompanies.isEmpty()) {
            return;
        }

        CompanyDto currentCompany = allCompanies.get(currentCompanyIndex);

        List<CarDto> companyCars = currentCompany.getCars();
        if (companyCars == null || companyCars.isEmpty()) {
            companyCarsLabel.setVisible(false);

            Icon icon = new Icon(VaadinIcon.CAR);
            icon.setSize("48px");
            icon.getStyle().set("color", "var(--lumo-contrast-30pct)");

            Span noCars = new Span("No cars in this company");
            noCars.getStyle()
                    .set("color", "var(--lumo-secondary-text-color)")
                    .set("width", "100%")
                    .set("text-align", "center")
                    .set("padding", "var(--lumo-space-l)");

            VerticalLayout message = new VerticalLayout(icon, noCars);
            message.setAlignItems(FlexComponent.Alignment.CENTER);

            carsContainer.add(message);
            return;
        }
        companyCarsLabel.setVisible(true);

        List<CarDto> filteredCars = filterCars(companyCars, currentSearchTerm);

        if (filteredCars.isEmpty()) {
            Span noResults = new Span("No cars match your search");
            noResults.getStyle()
                    .set("color", "var(--lumo-secondary-text-color)")
                    .set("width", "100%")
                    .set("text-align", "center")
                    .set("padding", "var(--lumo-space-l)");
            carsContainer.add(noResults);
        } else {
            filteredCars.forEach(carDto -> {
                CarCard carCard = new CarCard(carDto, false, true,
                        null,
                        () -> confirmRemoveDialog(carDto, () -> removeCarFromCompany(currentCompany, carDto))
                );
                carsContainer.add(carCard);
            });
        }
    }

    private List<CarDto> filterCars(List<CarDto> cars, String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            return cars;
        }

        String term = searchTerm.toLowerCase();
        return cars.stream()
                .filter(car ->
                        car.getMake().toLowerCase().contains(term) ||
                                car.getModel().toLowerCase().contains(term) ||
                                car.getFin().toLowerCase().contains(term)
                )
                .collect(Collectors.toList());
    }

    private void navigateToPreviousCompany() {
        if (currentCompanyIndex > 0) {
            currentCompanyIndex--;
            updateView();
        }
    }

    private void navigateToNextCompany() {
        if (currentCompanyIndex < allCompanies.size() - 1) {
            currentCompanyIndex++;
            updateView();
        }
    }

    private void openAddCompanyDialog() {
        CompanyDto newCompanyDto = new CompanyDto();
        newCompanyDto.setCars(new ArrayList<>());

        CompanyFormDialog dialog = new CompanyFormDialog(newCompanyDto, false, allUserCars, companyDto -> {
            String error = companyService.getValidationError(companyDto);
            if (error != null) {
                showErrorNotification(error);
                return false;
            }
            companyService.saveCompany(companyDto, currentUser);
            loadAllData();
            currentCompanyIndex = allCompanies.size() - 1;
            updateView();
            showSuccessNotification("Company added successfully!");
            return true;
        });

        dialog.open();
    }

    private void openEditCompanyDialog(CompanyDto companyDto) {
        CompanyDto editDto = new CompanyDto(
                companyDto.getId(),
                companyDto.getName(),
                companyDto.getOwnerUsername(),
                new ArrayList<>(companyDto.getCars())
        );

        CompanyFormDialog dialog = new CompanyFormDialog(editDto, true, allUserCars, updatedDto -> {
            String error = companyService.getValidationError(updatedDto);
            if (error != null) {
                showErrorNotification(error);
                return false;
            }
            companyService.updateCompany(updatedDto);
            loadAllData();
            updateView();
            showSuccessNotification("Company updated successfully!");
            return true;
        });

        dialog.open();
    }

    private void confirmDeleteCompany(CompanyDto companyDto) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        confirmDialog.setWidth("400px");

        Icon warningIcon = new Icon(VaadinIcon.WARNING);
        warningIcon.setSize("48px");
        warningIcon.getStyle().set("color", "var(--lumo-error-color)");

        Span message = new Span("Are you sure you want to delete this company?");
        message.getStyle().set("font-size", "1.1em");

        Span companyInfo = new Span(companyDto.getName());
        companyInfo.getStyle()
                .set("font-weight", "bold")
                .set("display", "block")
                .set("margin-top", "var(--lumo-space-s)");

        VerticalLayout content = new VerticalLayout(warningIcon, message, companyInfo);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setPadding(true);

        Button confirmButton = new Button("Delete", new Icon(VaadinIcon.TRASH), e -> {
            companyService.deleteCompanyById(companyDto.getId());
            loadAllData();

            if (currentCompanyIndex >= allCompanies.size() && currentCompanyIndex > 0) {
                currentCompanyIndex--;
            }

            updateView();
            confirmDialog.close();
            showSuccessNotification("Company deleted successfully!");
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());

        HorizontalLayout buttons = new HorizontalLayout(confirmButton, cancelButton);
        buttons.setPadding(true);
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        VerticalLayout dialogLayout = new VerticalLayout(content, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);

        confirmDialog.add(dialogLayout);
        confirmDialog.open();
    }

    private void confirmRemoveDialog(CarDto carDto, Runnable onRemove) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Removal");
        confirmDialog.setWidth("400px");

        Icon warningIcon = new Icon(VaadinIcon.WARNING);
        warningIcon.setSize("48px");
        warningIcon.getStyle().set("color", "var(--lumo-error-color)");

        Span message = new Span("Are you sure you want to remove this card from company?");
        message.getStyle().set("font-size", "var(--lumo-font-size-m)");

        Span carInfo = new Span(carDto.getMake() + " " + carDto.getModel() + " " + carDto.getFin());
        carInfo.getStyle()
                .set("font-weight", "bold")
                .set("display", "block")
                .set("margin-top", "var(--lumo-space-s)");

        VerticalLayout content = new VerticalLayout(warningIcon, message, carInfo);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setPadding(true);

        Button confirmButton = new Button("Remove", new Icon(VaadinIcon.TRASH), e -> {
            onRemove.run();
            confirmDialog.close();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirmButton.getStyle().set("cursor", "pointer");

        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        cancelButton.getStyle().set("cursor", "pointer");

        HorizontalLayout buttons = new HorizontalLayout(confirmButton, cancelButton);
        buttons.setPadding(true);
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        VerticalLayout dialogLayout = new VerticalLayout(content, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);

        confirmDialog.add(dialogLayout);
        confirmDialog.open();
    }

    private void removeCarFromCompany(CompanyDto companyDto, CarDto carDto) {
        companyService.removeCarFromCompany(companyDto.getId(), carDto.getId());
        loadAllData();
        updateView();
        showSuccessNotification("Car removed from company!");
    }

    private void showSuccessNotification(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showErrorNotification(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_CENTER);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}