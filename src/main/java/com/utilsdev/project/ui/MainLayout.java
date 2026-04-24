package com.utilsdev.project.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class MainLayout extends AppLayout {

    public MainLayout() {
        H2 title = new H2("UtilsDev");
        HorizontalLayout header = new HorizontalLayout(title);
        header.setWidthFull();
        header.setPadding(false);
        header.getStyle()
                .set("padding", "20px")
                .set("background", "#0A1931");

        addToNavbar(header);
    }
}
