package com.carapp.car.view;


import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("car")
@PermitAll
@PageTitle("Car View")
public class CarListView extends Main {
}
