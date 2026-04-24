package com.utilsdev.project.ui.service;

import com.utilsdev.project.ui.model.FieldDefinition;
import com.utilsdev.project.ui.model.GeneratedFile;
import com.utilsdev.project.ui.model.WindowDefinition;

import java.util.ArrayList;
import java.util.List;

public class WindowCodeGeneratorService {

    public List<GeneratedFile> generate(WindowDefinition definition) {
        List<GeneratedFile> files = new ArrayList<>();

        if (definition.isGenerateEntity()) {
            files.add(new GeneratedFile(
                    definition.getClassName() + ".java",
                    generateEntity(definition)
            ));
        }

        if (definition.isGenerateDataProvider()) {
            files.add(new GeneratedFile(
                    definition.getClassName() + "DataProvider.java",
                    generateDataProvider(definition)
            ));
        }

        if (definition.isGenerateFrameProvider()) {
            files.add(new GeneratedFile(
                    definition.getClassName() + "FrameProvider.java",
                    generateFrameProvider(definition)
            ));
        }

        if (definition.isGenerateQueryView()) {
            files.add(new GeneratedFile(
                    definition.getClassName() + "QueryView.java",
                    generateQueryView(definition)
            ));
        }

        if (definition.isGenerateCreateForm()) {
            files.add(new GeneratedFile(
                    "Create" + definition.getClassName() + ".java",
                    generateCreateForm(definition)
            ));
        }

        if (definition.isGeneratePagination()) {
            files.add(new GeneratedFile(
                    "Pagination" + definition.getClassName() + ".java",
                    generatePagination(definition)
            ));
        }

        return files;
    }

    private String generateEntity(WindowDefinition d) {
        StringBuilder sb = new StringBuilder();

        sb.append("package ").append(d.getPackageName()).append(";\n\n");

        if(d.isExtendsGenericObject()){
            sb.append("import com.tudelu.proyect.util.GenericObject;\n");
        }

        sb.append("import lombok.AllArgsConstructor;\n");
        sb.append("import lombok.Builder;\n");
        sb.append("import lombok.Data;\n");

        if(d.isExtendsGenericObject()){
            sb.append("import lombok.EqualsAndHashCode;\n");
        }
        sb.append("import lombok.NoArgsConstructor;\n\n");

        sb.append("@Data\n");
        if (d.isExtendsGenericObject()) {
            sb.append("@EqualsAndHashCode(callSuper = true)\n");
        }
        sb.append("@AllArgsConstructor\n");
        sb.append("@NoArgsConstructor\n");
        sb.append("@Builder\n");

        sb.append("public class ").append(d.getClassName());
        if (d.isExtendsGenericObject()) {
            sb.append(" extends GenericObject");
        }
        sb.append(" {\n\n");

        if (!d.isExtendsGenericObject()) {
            sb.append("    private Long id;\n\n");
        }

        if (d.isIncludeBranchOffice()) {
            sb.append("    private String branch_office;\n\n");
        }

        for (FieldDefinition field : d.getFields()) {
            String fieldName = field.getName();

            if (fieldName == null || fieldName.isBlank()) {
                continue;
            }

            if (d.isExtendsGenericObject() && "name".equalsIgnoreCase(fieldName)) {
                continue;
            }

            if (d.isExtendsGenericObject() && d.isIncludeDescription() && "description".equalsIgnoreCase(fieldName)) {
                continue;
            }

            if (!d.isExtendsGenericObject() && "id".equalsIgnoreCase(fieldName)) {
                continue;
            }

            sb.append("    private ")
                    .append(field.getType())
                    .append(" ")
                    .append(fieldName)
                    .append(";\n");
        }

        if (d.isExtendsGenericObject()) {
            sb.append("\n");
            sb.append("    @Override\n");
            sb.append("    public String toString(){\n");
            sb.append("        return getName();\n");
            sb.append("    }\n");
        }

        sb.append("}\n");

        return sb.toString();
    }

    private String generateDataProvider(WindowDefinition d) {
        String className = d.getClassName();

        return """
                package %s;

                import com.tudelu.proyect.abstracts.AbstractDataProvider;
                import com.tudelu.proyect.custom.fiel.FooterField;
                import com.tudelu.proyect.models.request.login.GenericRequests;
                import com.tudelu.proyect.models.response.GenericResponse;
                import com.tudelu.proyect.util.SessionManager;
                import com.tudelu.proyect.util.Urls;

                import java.util.List;

                public class %sDataProvider extends AbstractDataProvider<%s> {

                    public GenericResponse save(%s item) {
                        return GenericRequests.getInstance(true, true, item.toJSON(), Urls.%s).save();
                    }

                    public List<%s> createList(FooterField footerField, int page, String like) {
                        String branch = SessionManager.getInstance().getBranchOffice();
                        DATABASE = GenericRequests.getInstance(true, false, Urls.%s).as(page + "/" + branch + "/" + like, Pagination%s.class);
                        footerField.setDate(page, DATABASE.getCount(), DATABASE.getTotalPage());
                        return DATABASE.getGeneric();
                    }

                }
                """.formatted(
                d.getPackageName(),
                className,
                className,
                className,
                d.getSaveUrlConstant(),
                className,
                d.getListUrlConstant(),
                className
        );
    }

    private String generateFrameProvider(WindowDefinition d) {
        String className = d.getClassName();

        return """
                package %s;

                import com.tudelu.proyect.abstracts.AbstractFrameProvider;
                import com.tudelu.proyect.custom.fiel.FooterField;
                import com.tudelu.proyect.models.request.login.GenericRequests;
                import com.tudelu.proyect.util.SessionManager;
                import com.tudelu.proyect.util.Urls;

                import java.util.List;

                public class %sFrameProvider extends AbstractFrameProvider<%s> {

                    public List<%s> createList(FooterField footerField, int page, String like) {
                        String branch = SessionManager.getInstance().getBranchOffice();
                        DATABASE = GenericRequests.getInstance(true, false, Urls.%s + "/" + page + "/" + branch + "/" + like).as(Pagination%s.class);
                        footerField.setDate(page, DATABASE.getCount(), DATABASE.getTotalPage());
                        return DATABASE.getGeneric();
                    }

                }
                """.formatted(
                d.getPackageName(),
                className,
                className,
                className,
                d.getListUrlConstant(),
                className
        );
    }

    private String generateQueryView(WindowDefinition d) {
        String className = d.getClassName();
        String routeUpper = d.getRouteName().toUpperCase();

        StringBuilder gridColumns = new StringBuilder();
        gridColumns.append("        crud.addColumn(").append(className).append("::getName).setHeader(\"Nombre\");\n");
        gridColumns.append("        crud.addColumn(").append(className).append("::getDate).setHeader(\"Fecha\");\n");
        gridColumns.append("        crud.addColumn(").append(className).append("::getChangeEnable).setHeader(\"Estado\");\n");

        return """
                package %s;

                import com.tudelu.proyect.abstracts.PageQueryView;
                import com.tudelu.proyect.models.AllRoutes;
                import com.tudelu.proyect.ui.MainLayout;
                import com.tudelu.proyect.util.I18n;
                import com.vaadin.flow.component.notification.Notification;
                import com.vaadin.flow.router.PageTitle;
                import com.vaadin.flow.router.Route;

                @Route(value = AllRoutes.%s, layout = MainLayout.class)
                @PageTitle(AllRoutes.%s)
                public class %sQueryView extends PageQueryView<%s> {

                    @Override
                    protected void builder() {
                        dataProvider = new %sDataProvider();

                        btnNew.addClickListener(e -> {
                            Create%s create = new Create%s();
                            create.create(new %s(), (%sDataProvider) dataProvider, crud, footerField);
                            create.open();
                            create.view(null);
                        });

                        btnEdit.addClickListener(e -> {
                            if (object == null) {
                                Notification.show("No seleccionado");
                            } else {
                                Create%s create = new Create%s();
                                create.create((%s) object, (%sDataProvider) dataProvider, crud, footerField);
                                create.open();
                                create.view(true);
                            }
                        });

                        btnView.addClickListener(e -> {
                            if (object == null) {
                                Notification.show("No seleccionado");
                            } else {
                                Create%s create = new Create%s();
                                create.create((%s) object, (%sDataProvider) dataProvider, crud, footerField);
                                create.open();
                                create.view(false);
                            }
                        });

                        paginate();
                %s
                    }

                    @Override
                    public String toString() {
                        return I18n.getText("windows.%s");
                    }
                }
                """.formatted(
                d.getPackageName(),
                routeUpper,
                routeUpper,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                className,
                gridColumns,
                d.getRouteName()
        );
    }

    private String generateCreateForm(WindowDefinition d) {
        String className = d.getClassName();

        StringBuilder fieldDeclarations = new StringBuilder();
        StringBuilder fieldInit = new StringBuilder();
        StringBuilder binderLines = new StringBuilder();
        StringBuilder readonlyLines = new StringBuilder();

        for (FieldDefinition field : d.getFields()) {
            String javaName = field.getName();

            if (javaName == null || javaName.isBlank()) {
                continue;
            }

            if (!d.isExtendsGenericObject() && "id".equalsIgnoreCase(javaName)) {
                continue;
            }

            String label = field.getLabel() == null || field.getLabel().isBlank() ? javaName : field.getLabel();
            String componentType = resolveComponentType(field);

            fieldDeclarations.append("    private ").append(componentType).append(" ").append(javaName).append(";\n");

            fieldInit.append("        ").append(javaName).append(" = new ").append(componentType)
                    .append("(I18n.getText(\"").append(label).append("\"));\n");

            if (field.isRequired() && "TextField".equals(componentType)) {
                fieldInit.append("        ").append(javaName).append(".setRequired(true);\n");
                fieldInit.append("        ").append(javaName).append(".setRequiredIndicatorVisible(true);\n");
            }

            if (field.isRequired()) {
                binderLines.append("        binder.forField(").append(javaName)
                        .append(").asRequired(setDataRequired(").append(javaName).append(".getLabel()))")
                        .append(".bind(").append(className).append("::get").append(capitalize(javaName))
                        .append(", ").append(className).append("::set").append(capitalize(javaName)).append(");\n");
            } else {
                binderLines.append("        binder.bind(").append(javaName)
                        .append(", ").append(className).append("::get").append(capitalize(javaName))
                        .append(", ").append(className).append("::set").append(capitalize(javaName)).append(");\n");
            }

            readonlyLines.append("            ").append(javaName).append(".setReadOnly(edit);\n");
        }

        String branchOfficeLine = d.isIncludeBranchOffice()
                ? "        item.setBranch_office(SessionManager.getInstance().getBranchOffice());\n"
                : "";

        String genericObjectDefaults = d.isExtendsGenericObject()
                ? """
                      item.setDate(LocalDate.now().toString());
                      item.setEnabled(1);
              """
                : "";

        String importsTabs = d.isUseTabs()
                ? """
                import com.vaadin.flow.component.Component;
                import com.vaadin.flow.component.html.Div;
                import com.vaadin.flow.component.tabs.Tab;
                import com.vaadin.flow.component.tabs.Tabs;

                import java.util.HashMap;
                import java.util.LinkedHashSet;
                import java.util.Map;
                import java.util.Set;
                """
                : "";

        String layoutContent = d.isUseTabs()
                ? generateTabsLayoutContent(d)
                : generateSimpleLayoutContent(d);

        return """
            package %s;

            import com.tudelu.proyect.abstracts.AbstractForm;
            import com.tudelu.proyect.custom.fiel.FooterField;
            import com.tudelu.proyect.util.I18n;
            import com.tudelu.proyect.util.SessionManager;
            import com.vaadin.flow.component.formlayout.FormLayout;
            import com.vaadin.flow.component.grid.Grid;
            import com.vaadin.flow.component.notification.Notification;
            import com.vaadin.flow.component.orderedlayout.VerticalLayout;
            import com.vaadin.flow.component.textfield.TextArea;
            import com.vaadin.flow.component.textfield.TextField;
            import com.vaadin.flow.data.binder.Binder;
            %s
            import java.time.LocalDate;

            public class Create%s extends AbstractForm {

            %s
                private final FormLayout formLayout = new FormLayout();
                private final Binder<%s> binder = new Binder<>(%s.class);

                public void create(%s item, %sDataProvider provider, Grid<%s> grid, FooterField field) {
                    binder.setBean(item);
                    id.setVisible(false);

            %s
                    formLayout.setHeight("100%%");

            %s
                    form(formLayout);

                    binder.bind(id, %s::getId, %s::setId);
            %s
            %s
                    btnSave.addClickListener(buttonClickEvent -> {
                        if (binder.writeBeanIfValid(item)) {
                            if (provider.save(binder.getBean()).getResponse().equals("OK")) {
                                if(grid != null){
                                    grid.setItems(provider.createList(field, 1, ""));
                                }
                                close();
                            } else {
                                Notification.show(I18n.getText("windows.checkFields"));
                            }
                        }
                    });
                }

                public void view(Boolean edit) {
                    if (edit != null) {
                        edit = !edit;
            %s
                        btnSave.setVisible(!edit);
                    }
                    setLabel(edit);
                }
            }
            """.formatted(
                d.getPackageName(),
                importsTabs,
                className,
                fieldDeclarations,
                className,
                className,
                className,
                className,
                className,
                fieldInit,
                layoutContent,
                className,
                className,
                binderLines,
                branchOfficeLine,
                genericObjectDefaults,
                readonlyLines
        );
    }

    private String generateSimpleLayoutContent(WindowDefinition d) {
        StringBuilder layoutAdd = new StringBuilder();

        layoutAdd.append("         VerticalLayout mainPage = new VerticalLayout();\n");

        for(FieldDefinition field : d.getFields()){
            String javaName = field.getName();

            if (javaName == null || javaName.isBlank()){
                continue;
            }

            if(!d.isExtendsGenericObject() && "id".equalsIgnoreCase(javaName)){
                continue;
            }

            layoutAdd.append("           mainPage.add(horizontalLayout(").append(javaName).append("));\n");
        }
        layoutAdd.append("         formLayout.add(mainPage);\n");

        return layoutAdd.toString();
    }

    private String generateTabsLayoutContent(WindowDefinition d) {
        StringBuilder layoutAdd = new StringBuilder();

        List<String> tabNames = d.getTabs().stream()
                .map(tab -> tab.getName())
                .filter(name -> name != null && !name.isBlank())
                .toList();

        if(tabNames.isEmpty()){
            return generateSimpleLayoutContent(d);
        }

        for(int i = 0;  i < tabNames.size(); i++ ){
            String tabVar = "tab" + (i + 1);
            layoutAdd.append("         Tab ")
                    .append(tabVar).append(" = new Tab(\"")
                    .append(escapeJava(tabNames.get(i))).append("\");\n");
        }

        layoutAdd.append("             Tabs tabs = new Tabs(");
        for(int i = 0; i < tabNames.size(); i++ ){
            if(i > 0){
                layoutAdd.append(", ");
            }
            layoutAdd.append("tab").append(i + 1);
        }
        layoutAdd.append(");\n\n");

        for (int i = 0; i < tabNames.size(); i++) {
            String pageVar = pageVarName(tabNames.get(i));
            layoutAdd.append("       VerticalLayout ").append(pageVar).append(" = new VerticalLayout();\n");
            if(i > 0){
                layoutAdd.append("        ").append(pageVar).append(".setVisible(false);\n");
            }
        }

        layoutAdd.append("\n");

        for(String tabName : tabNames){
            String pageVar = pageVarName(tabName);

            for (FieldDefinition field : d.getFields()){
                String javaName = field.getName();

                if(javaName == null || javaName.isBlank()){
                    continue;
                }

                if(!d.isExtendsGenericObject() && "id".equalsIgnoreCase(javaName)){
                    continue;
                }

                String fieldTab = field.getTabName();
                if (tabName.equals(fieldTab)) {
                    layoutAdd.append("        ").append(pageVar)
                            .append(".add(horizontalLayout(").append(javaName).append("));\n");
                }
            }
        }

        layoutAdd.append("\n");
        layoutAdd.append("        Map<Tab, Component> tabsToPages = new HashMap<>();\n");

        for (int i = 0; i < tabNames.size(); i++) {
            layoutAdd.append("        tabsToPages.put(tab").append(i + 1).append(", ")
                    .append(pageVarName(tabNames.get(i))).append(");\n");
        }

        layoutAdd.append("\n");
        layoutAdd.append("        Set<Component> pagesShown = new LinkedHashSet<>();\n");
        layoutAdd.append("        pagesShown.add(").append(pageVarName(tabNames.get(0))).append(");\n\n");

        layoutAdd.append("""
            \t\t        tabs.addSelectedChangeListener(event -> {
            \t\t            pagesShown.forEach(page -> page.setVisible(false));
            \t\t            pagesShown.clear();
            \t\t            Component selectedPage = tabsToPages.get(tabs.getSelectedTab());
            \t\t            selectedPage.setVisible(true);
            \t\t            pagesShown.add(selectedPage);
            \t\t        });
            """.replace("\t", ""));

        layoutAdd.append("\n");


        layoutAdd.append("        Div pages = new Div(");
        for(int i = 0; i < tabNames.size(); i++ ){
            if(i > 0){
                layoutAdd.append(", ");
            }
        }
        layoutAdd.append(");\n");

        layoutAdd.append("        VerticalLayout container = new VerticalLayout();\n");
        layoutAdd.append("        container.setHeightFull();\n");
        layoutAdd.append("        container.add(tabs, pages);\n");
        layoutAdd.append("        formLayout.add(container);\n");

        return layoutAdd.toString();
    }

    private String pageVarName(String tabName){
        String sanitized = tabName == null ? "tabPage" : tabName.replaceAll("[^a-zA-Z0-9]", "");
        if(sanitized.isBlank()){
            sanitized = "tabPage";
        }
        return Character.toLowerCase(sanitized.charAt(0)) + sanitized.substring(1) + "Page";
    }

    private String escapeJava(String text){
        return text == null ? "" : text.replace("\\", "\\\"");
    }
    private String generatePagination(WindowDefinition d) {
        String className = d.getClassName();

        return """
                package %s;


                import com.tudelu.proyect.abstracts.AbstractPaginate;

                import java.util.List;

                public class Pagination%s extends AbstractPaginate<%s> {

                    private List<%s> generic;

                    public List<%s> getGeneric() {
                        return generic;
                    }

                    public void setGeneric(List<%s> generic) {
                        this.generic = generic;
                    }

                }
                """.formatted(
                d.getPackageName(),
                className,
                className,
                className,
                className,
                className
        );
    }

    private String resolveComponentType(FieldDefinition field) {
        if (field.getComponentType() != null && !field.getComponentType().isBlank()) {
            return field.getComponentType();
        }

        return switch (field.getType()) {
            case "String" -> "TextField";
            case "Integer", "Long", "Double" -> "TextField";
            default -> "TextField";
        };
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }
}
