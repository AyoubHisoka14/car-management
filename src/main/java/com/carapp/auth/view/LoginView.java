package com.carapp.auth.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.userdetails.UserDetails;

@Route(value = "login", autoLayout = false)
@PageTitle("Login")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login;
    private final AuthenticationContext authContext;

    public LoginView(AuthenticationContext authContext) {
        this.authContext = authContext;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Car Management");
        title.getStyle().set("margin", "0");

        Icon carIcon = new Icon(VaadinIcon.CAR);
        carIcon.getStyle()
                .set("color", "var(--lumo-primary-color)")
                .set("font-size", "30px");

        HorizontalLayout titleLayout = new HorizontalLayout(carIcon, title);
        titleLayout.setAlignItems(FlexComponent.Alignment.CENTER);

        login = new LoginForm();
        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);

        Button registerButton = new Button("Don't have an account? Create one", click ->
                UI.getCurrent().navigate("register")
        );
        registerButton.getStyle()
                .set("background-color", "var(--lumo-primary-color-10pct)") // 10% Opacity
                .set("cursor", "pointer");

        VerticalLayout formContainer = new VerticalLayout(
                titleLayout,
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
        if (authContext.getAuthenticatedUser(UserDetails.class).isPresent()) {
            event.forwardTo("");
        }

        if (event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            login.setError(true);
        }
    }
}