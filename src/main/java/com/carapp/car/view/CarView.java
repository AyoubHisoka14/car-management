package com.carapp.car.view;

import com.carapp.auth.model.User;
import com.carapp.auth.service.UserService;
import com.carapp.car.service.CarService;
import com.carapp.car.view.components.*;
import com.carapp.dto.CarDto;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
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

import java.util.List;
import java.util.stream.Collectors;

@Route(value = "")
@PageTitle("Car Management")
@PermitAll
public class CarView extends HorizontalLayout {

    private final CarService carService;
    private final UserService userService;
    private final AuthenticationContext authContext;

    private final FlexLayout carCardsContainer;
    private User currentUser;

    private List<CarDto> allCars;
    private String currentSearchTerm = "";
    private boolean showOnlyOwn = false;

    public CarView(CarService carService, UserService userService, AuthenticationContext authContext) {
        this.carService = carService;
        this.userService = userService;
        this.authContext = authContext;

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        loadCurrentUser();
        loadAllCars();

        FilterSidebar sidebar = new FilterSidebar(this::onFilterChange);

        // Main content area
        carCardsContainer = new FlexLayout();
        carCardsContainer.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        carCardsContainer.getStyle()
                .set("gap", "var(--lumo-space-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("overflow-y", "auto")
                .set("align-content", "flex-start");
        carCardsContainer.setWidthFull();

        VerticalLayout mainContent = new VerticalLayout();
        mainContent.setSizeFull();
        mainContent.setPadding(true);
        mainContent.setSpacing(false);

        AddCarButton addCarButton = new AddCarButton(this::openAddCarDialog);
        Div addCarButtonContainer = new Div(addCarButton);
        addCarButtonContainer.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("background-color", "var(--lumo-base-color)")
                .set("display", "flex")
                .set("justify-content", "center");
        addCarButtonContainer.setWidthFull();

        mainContent.add(addCarButton, carCardsContainer);
        mainContent.expand(carCardsContainer);

        add(sidebar, mainContent);
        expand(mainContent);

        updateCarList();
    }

    private void loadCurrentUser() {
        authContext.getAuthenticatedUser(UserDetails.class)
                .ifPresent(userDetails ->
                        currentUser = userService.getCurrentUser(userDetails)
                );
    }

    private void loadAllCars() {
        allCars = carService.getAllCars();
    }

    private void onFilterChange(FilterSidebar.FilterChange filterChange) {
        this.currentSearchTerm = filterChange.getSearchTerm();
        this.showOnlyOwn = filterChange.isShowOnlyOwn();

        updateCarList();
    }

    private void updateCarList() {
        carCardsContainer.removeAll();

        List<CarDto> filteredCars = filterCars(allCars, currentSearchTerm, showOnlyOwn);

        if (filteredCars.isEmpty()) {
            carCardsContainer.add(createNoResultsMessage());
        } else {
            filteredCars.forEach(carDto -> {
                boolean isOwner = carService.isOwner(carDto, currentUser);
                CarCard carCard = new CarCard(carDto, isOwner,
                        () -> openEditCarDialog(carDto),
                        () -> confirmDeleteCar(carDto)
                );
                carCardsContainer.add(carCard);
            });
        }
    }

    private List<CarDto> filterCars(List<CarDto> cars, String searchTerm, boolean onlyOwn) {
        List<CarDto> filtered = cars;

        if (onlyOwn && currentUser != null) {
            filtered = filtered.stream()
                    .filter(car -> car.getOwnerUsername().equals(currentUser.getUsername()))
                    .collect(Collectors.toList());
        }

        if (searchTerm != null && !searchTerm.isBlank()) {
            String term = searchTerm.toLowerCase();
            filtered = filtered.stream()
                    .filter(car ->
                            car.getMake().toLowerCase().contains(term) ||
                                    car.getModel().toLowerCase().contains(term) ||
                                    car.getFin().toLowerCase().contains(term)
                    )
                    .collect(Collectors.toList());
        }

        return filtered;
    }

    private Div createNoResultsMessage() {
        Div message = new Div();
        message.getStyle()
                .set("width", "100%")
                .set("text-align", "center")
                .set("padding", "var(--lumo-space-xl)")
                .set("color", "var(--lumo-secondary-text-color)");

        Icon icon = new Icon(VaadinIcon.INFO_CIRCLE);
        icon.setSize("48px");
        icon.getStyle().set("color", "var(--lumo-contrast-30pct)");

        Span text = new Span("No cars found");
        text.getStyle()
                .set("display", "block")
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin-top", "var(--lumo-space-m)");

        VerticalLayout content = new VerticalLayout(icon, text);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        message.add(content);

        return message;
    }

    private void openAddCarDialog() {
        CarDto newCarDto = new CarDto();

        CarFormDialog dialog = new CarFormDialog(newCarDto, false, carDto -> {
            String error = carService.getValidationError(carDto);
            if (error != null) {
                showErrorNotification(error);
                return;
            }
            carService.saveCar(carDto, currentUser);
            loadAllCars();
            updateCarList();
            showSuccessNotification("Car added successfully!");
        });

        dialog.open();
    }

    private void openEditCarDialog(CarDto carDto) {
        CarDto editDto = new CarDto(
                carDto.getId(),
                carDto.getFin(),
                carDto.getOwnerUsername(),
                carDto.getMake(),
                carDto.getModel(),
                carDto.getYear(),
                carDto.getColor(),
                carDto.getPrice(),
                carDto.getMileage(),
                null
        );

        CarFormDialog dialog = new CarFormDialog(editDto, true, updatedDto -> {
            String error = carService.getValidationError(updatedDto);
            if (error != null) {
                showErrorNotification(error);
                return;
            }
            carService.updateCar(updatedDto);
            loadAllCars();
            updateCarList();
            showSuccessNotification("Car updated successfully!");
        });

        dialog.open();
    }

    private void confirmDeleteCar(CarDto carDto) {
        DeleteConfirmDialog dialog = new DeleteConfirmDialog(carDto, () -> {
            carService.deleteCarById(carDto.getId());
            loadAllCars();
            updateCarList();
            showSuccessNotification("Car deleted successfully!");
        });

        dialog.open();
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