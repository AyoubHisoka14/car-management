package com.carapp.base.ui;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@PermitAll
@Layout
public class MainLayout extends AppLayout {

    private final AuthenticationContext authContext;

    public MainLayout(AuthenticationContext authContext) {
        this.authContext = authContext;
        createHeader();
    }

    private void createHeader() {
        Icon carIcon = new Icon(VaadinIcon.CAR);
        carIcon.setSize("32px");
        carIcon.getStyle().set("color", "var(--lumo-primary-color)");

        H2 title = new H2("Car Management");

        HorizontalLayout titleLayout = new HorizontalLayout(carIcon, title);
        titleLayout.setAlignItems(FlexComponent.Alignment.CENTER);

        String username = authContext.getAuthenticatedUser(UserDetails.class)
                .map(UserDetails::getUsername)
                .orElse("User");

        MenuBar menuBar = new MenuBar();
        menuBar.getStyle()
                .set("background", "transparent")
                .set("border", "none")
                .set("box-shadow", "none");
        menuBar.setOpenOnHover(false);

        menuBar.addThemeVariants(MenuBarVariant.LUMO_TERTIARY);

        Avatar avatar = new Avatar(username);
        avatar.getStyle().set("cursor", "pointer");

        MenuItem profileMenu = menuBar.addItem(avatar);
        SubMenu subMenu = profileMenu.getSubMenu();

        MenuItem logoutItem = subMenu.addItem("Log out");
        logoutItem.addClickListener(e -> createLogoutDialog().open());

        HorizontalLayout header = new HorizontalLayout(titleLayout, menuBar);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setWidthFull();
        header.getStyle()
                .set("padding-top", "0")
                .set("padding-left", "var(--lumo-space-m)")
                .set("padding-right", "var(--lumo-space-s)");

        addToNavbar(header);
    }

    private Dialog createLogoutDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Confirm Logout");
        dialog.setWidth("400px");

        Icon warningIcon = new Icon(VaadinIcon.SIGN_OUT);
        warningIcon.setSize("48px");
        warningIcon.getStyle()
                .set("color", "var(--lumo-primary-color)");

        Span message = new Span("Are you sure you want to log out?");
        message.getStyle().set("font-size", "var(--lumo-font-size-l)");

        Button confirmButton = new Button("Log out", new Icon(VaadinIcon.SIGN_OUT), e -> {
            dialog.close();
            authContext.logout();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirmButton.getStyle().set("cursor", "pointer");

        Button cancelButton = new Button("Cancel", e -> dialog.close());
        cancelButton.getStyle().set("cursor", "pointer");

        HorizontalLayout buttons = new HorizontalLayout(confirmButton, cancelButton);

        VerticalLayout dialogLayout = new VerticalLayout(warningIcon, message, buttons);
        dialogLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);

        dialog.add(dialogLayout);
        return dialog;
    }

}
