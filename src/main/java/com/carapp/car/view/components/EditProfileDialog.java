package com.carapp.car.view.components;

import com.carapp.auth.model.User;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.button.Button;

public class EditProfileDialog extends Dialog {


    public EditProfileDialog(User user, Runnable update) {

        setHeaderTitle("Edit Profile");
        setWidth("400px");

        FormLayout formLayout = new FormLayout();
        formLayout.getStyle().set("padding", "var(--lumo-space-m)");

        Icon userIcon = new Icon(VaadinIcon.USER);
        userIcon.setSize("32px");
        userIcon.getStyle().set("color", "var(--lumo-primary-color)");

        TextField usernameField = new TextField("Username");
        usernameField.setValue(user.getUsername() != null ? user.getUsername() : "");
        usernameField.setReadOnly(true);


        PasswordField newPasswordField = new PasswordField("New Password");
        newPasswordField.setPlaceholder("Enter new password");

        PasswordField repeatPasswordField = new PasswordField("Repeat New Password");
        repeatPasswordField.setPlaceholder("Repeat new password");

        Button saveButton = new Button("Save", e -> {
                if (!newPasswordField.getValue().isEmpty() && newPasswordField.getValue().equals(repeatPasswordField.getValue())) {
                    user.setPassword(newPasswordField.getValue());
                    user.setUsername(usernameField.getValue());
                    update.run();
                    close();
                } else {
                    Notification notification = Notification.show("Passwords do not match", 3000, Notification.Position.BOTTOM_CENTER);
                    notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                    notification.open();
                }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancel", e -> close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        formLayout.add(userIcon, usernameField, newPasswordField, repeatPasswordField);
        formLayout.setColspan(userIcon, 2);

        VerticalLayout dialogLayout = new VerticalLayout(formLayout, buttons);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(true);

        add(dialogLayout);


    }

}
