package com.carapp.auth.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "login", autoLayout = false)
@PageTitle("Login")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login;

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Welcome Back");
        title.getStyle().set("text-align", "center");

        login = new LoginForm();
        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);

        Button registerButton = new Button("Don't have an account? Create one", click ->
                UI.getCurrent().navigate("register")
        );
        registerButton.setWidthFull();
        registerButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        VerticalLayout formContainer = new VerticalLayout(
                title,
                login,
                registerButton
        );
        formContainer.setPadding(false);
        formContainer.setSpacing(false);
        formContainer.setAlignItems(Alignment.CENTER);

        add(formContainer);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            login.setError(true);
        }
    }
}