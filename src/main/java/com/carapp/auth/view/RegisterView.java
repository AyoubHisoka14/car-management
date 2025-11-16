package com.carapp.auth.view;

import com.carapp.auth.service.AuthService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "register", autoLayout = false)
@PageTitle("Register")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    public RegisterView(AuthService userService) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Create Account");
        title.getStyle().set("text-align", "center");

        TextField username = new TextField("Username");
        username.setWidthFull();

        PasswordField password = new PasswordField("Password");
        password.setWidthFull();

        PasswordField confirmPassword = new PasswordField("Confirm Password");
        confirmPassword.setWidthFull();

        Span error = new Span();
        error.getStyle().set("color", "red");
        error.setWidthFull();

        Button registerBtn = new Button("Register", e -> {
            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                error.setText("All fields are required.");
                return;
            }

            if (!password.getValue().equals(confirmPassword.getValue())) {
                error.setText("Passwords do not match.");
                return;
            }

            try {
                userService.register(username.getValue(), password.getValue());
                Notification.show("User registered successfully!");
                getUI().ifPresent(ui -> ui.navigate("login"));
            } catch (Exception ex) {
                error.setText(ex.getMessage());
            }
        });
        registerBtn.setWidthFull();
        registerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button backToLogin = new Button("Already have an account? Login", click ->
                UI.getCurrent().navigate("login")
        );
        backToLogin.setWidthFull();
        backToLogin.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        VerticalLayout formContainer = new VerticalLayout(
                title,
                username,
                password,
                confirmPassword,
                error,
                registerBtn,
                backToLogin
        );
        formContainer.setWidth("350px");
        formContainer.setPadding(true);
        formContainer.setSpacing(true);

        add(formContainer);
    }
}

