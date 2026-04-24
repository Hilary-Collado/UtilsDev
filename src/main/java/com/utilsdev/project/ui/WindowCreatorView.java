package com.utilsdev.project.ui;

import com.utilsdev.project.ui.model.*;
import com.utilsdev.project.ui.service.WindowCodeGeneratorService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.utilsdev.project.ui.model.TabDefinition;

import java.util.ArrayList;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Window Creator")
public class WindowCreatorView extends VerticalLayout {
    private final ComboBox<GeneratorType> type = new ComboBox<>();

    private final VerticalLayout formSection = new VerticalLayout();
    private final VerticalLayout fieldSection = new VerticalLayout();
    private final VerticalLayout resultLayout = new VerticalLayout();
    private final VerticalLayout windowSection = new VerticalLayout();

    private final TextField packageName = new TextField("Package");
    private final TextField className = new TextField("Nombre de la clase");
    private final TextField routeName = new TextField("Route");
    private final TextField saveUrl = new TextField("Constante URL Save");
    private final TextField listUrl = new TextField("Constante URL List");

    private final Checkbox generateEntity = new Checkbox("Entity", true);
    private final Checkbox generateDataProvider = new Checkbox("DataProvider", true);
    private final Checkbox generateFrameProvider = new Checkbox("FrameProvider", true);
    private final Checkbox generateQueryView = new Checkbox("QueryView", true);
    private final Checkbox generateCreateForm = new Checkbox("CreateForm", true);
    private final Checkbox generatePagination = new Checkbox("Pagination", true);
    private final Checkbox includeBranchOffice = new Checkbox("branch_office", true);
    private final Checkbox extendsGenericObject = new Checkbox("Hereda de GenericObject?", true);
    private final Checkbox useTabs = new Checkbox("Quieres usar tabs?", false);

    private final VerticalLayout tabsSection = new VerticalLayout();
    private Grid<TabDefinition> tabGrid = new Grid<>(TabDefinition.class, false);
    private final List<TabDefinition> tabs = new ArrayList<>();

    private final TextField tabName = new TextField();
    private final ComboBox<String> fieldTab = new ComboBox<>();

    private final Grid<FieldDefinition> fieldGrid = new Grid<>(FieldDefinition.class, false);
    private final List<FieldDefinition> fields = new ArrayList<>();

    private final TextField fieldName = new TextField();
    private final ComboBox<String> fieldType = new ComboBox<>();
    private final ComboBox<String> fieldComponent = new ComboBox<>();
    private final TextField fieldLabel = new TextField();
    private final Checkbox fieldRequired = new Checkbox("Required");
    private final Checkbox fieldShowInGrid = new Checkbox("Mostrar en grid");

    private FieldDefinition selectedField;
    private TabDefinition selectedTabDefinition;
    private boolean editingExistingField = false;
    private boolean loadingFieldEditor = false;

    private final WindowCodeGeneratorService generatorService = new WindowCodeGeneratorService();

    public WindowCreatorView() {
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        configureRoot();
        configureForm();
        configureFieldGrid();
        configureFieldEditor();
        configureTabsSection();
        configureSelector();

        windowSection.add(
                buildHeader(),
                formSection,
                tabsSection
        );

        add(
                windowSection,
                fieldSection,
                resultLayout
        );
        addField();
    }

    private void configureRoot() {
        setDefaultHorizontalComponentAlignment(Alignment.START);

        getStyle()
                .set("padding", "0")
                .set("margin", "0");

        formSection.setVisible(true);
        fieldSection.setVisible(true);

        formSection.setSpacing(true);
        formSection.setPadding(false);
        formSection.setWidth("100%");

        fieldSection.setSpacing(true);
        fieldSection.setPadding(false);
        fieldSection.setWidth("100%");

        resultLayout.setSpacing(true);
        resultLayout.setPadding(false);
        resultLayout.setWidth("100%");

        windowSection.setWidthFull();
        windowSection.setSpacing(true);
        windowSection.setPadding(false);

        windowSection.getStyle()
                .set("box-sizing", "border-box")
                .set("padding", "16px")
                .set("background", "#EFF8FF")
//                .set("background", "#ffffff")
//                .set("border", "1px solid #dcdcdc")
                .set("border", "1px solid black")
                .set("border-radius", "12px")
                .set("margin-bottom", "32px");
    }

    private VerticalLayout buildHeader() {
        H2 title = new H2("Crear ventana");
        VerticalLayout layout = new VerticalLayout(title);
        layout.setPadding(false);
        layout.setSpacing(false);
        return layout;
    }

    private VerticalLayout buildTypeSelector() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidth("320px");

        type.setWidthFull();

        layout.add(type);
        return layout;
    }

    private void configureSelector() {
        type.setItems(GeneratorType.WINDOW);
        type.setValue(GeneratorType.WINDOW);
        type.setReadOnly(true);

        loadDefaults(GeneratorType.WINDOW);
        buildFormSection();
        buildFieldSection();
    }

    private void configureForm() {
        packageName.setPlaceholder("Ej: com.utilsdev.project.ui.category");
        packageName.setHelperText("Paquete donde se generarán las clases");

        className.setPlaceholder("Ej: Category, Product, Customer");
        className.setHelperText("Nombre base de la ventana");

        routeName.setPlaceholder("Ej: CATEGORY");
        routeName.setHelperText("Constante usada en AllRoutes (NO es URL)");

        saveUrl.setPlaceholder("Ej: SAVE_CATEGORY");
        saveUrl.setHelperText("Constante usada en Urls para guardar");

        listUrl.setPlaceholder("Ej: CATEGORIES");
        listUrl.setHelperText("Constante usada en Urls para listar");

        packageName.setWidth("320px");
        className.setWidth("320px");
        routeName.setWidth("320px");
        saveUrl.setWidth("320px");
        listUrl.setWidth("320px");


        className.addValueChangeListener(e -> {
            String value = e.getValue();

            if (value == null || value.isBlank()) {
                return;
            }

            String formatted = capitalizeFirst(value);

            if (!formatted.equals(value)) {
                className.setValue(formatted);
            }
        });
    }

    private String capitalizeFirst(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }

    private void loadDefaults(GeneratorType generatorType) {
        if (generatorType == GeneratorType.WINDOW) {
            packageName.setValue("com.utilsdev.project.ui.generated");
            className.setValue("");
            routeName.setValue("");
            saveUrl.setValue("");
            listUrl.setValue("");
        } else {
            packageName.setValue("com.utilsdev.project.ui.component");
            className.setValue("");
            routeName.clear();
            saveUrl.clear();
            listUrl.clear();
        }
    }

    //    CONFIGURACION
    private void buildFormSection() {
        formSection.removeAll();

        formSection.setWidthFull();
        formSection.setPadding(false);
        formSection.setSpacing(true);

//        PARTE DE Configuración
        formSection.getStyle()
                .set("margin-top", "20px")
                .set("box-sizing", "border-box")
                .set("padding", "20px")
//                .set("background", "white")
                .set("border-radius", "20px");

        H3 subtitle = new H3("Configuración");

        HorizontalLayout row1 = new HorizontalLayout(packageName, className);
        HorizontalLayout row2 = new HorizontalLayout(routeName, saveUrl, listUrl);
        row1.setWidthFull();
        row2.setWidthFull();
        row1.setSpacing(true);
        row2.setSpacing(true);
        row1.getStyle().set("margin-bottom", "10px").set("flex-wrap", "wrap");
        row2.getStyle().set("margin-bottom", "16px").set("flex-wrap", "wrap");

        VerticalLayout configSection = new VerticalLayout(subtitle, row1, row2);
        configSection.setPadding(false);
        configSection.setSpacing(true);
        configSection.getStyle()
                .set("margin-top", "8px")
                .set("padding", "12px")
                .set("background", "#ffffff")
                .set("border-radius", "10px");


        H3 generatedFilesTitle = new H3("Archivos a generar");
        generatedFilesTitle.getStyle().set("font-size", "16px").set("margin", "0");

        HorizontalLayout fileRow1 = new HorizontalLayout(generateEntity, generateDataProvider, generateFrameProvider, generateQueryView, generateCreateForm, generatePagination);

        fileRow1.setSpacing(true);
        fileRow1.setWidthFull();
        fileRow1.getStyle().set("flex-wrap", "wrap");

        VerticalLayout generatedFilesSection = new VerticalLayout(generatedFilesTitle, fileRow1);
        generatedFilesSection.setPadding(false);
        generatedFilesSection.setSpacing(true);
        generatedFilesSection.getStyle()
                .set("margin-top", "8px")
                .set("padding", "12px")
                .set("background", "#ffffff")
                .set("border-radius", "10px");

        H3 extraOptionsTitle = new H3("Opciones extra");
        extraOptionsTitle.getStyle().set("font-size", "16px").set("margin", "0");

        HorizontalLayout extraRow = new HorizontalLayout(includeBranchOffice);
        HorizontalLayout extraRow2 = new HorizontalLayout(extendsGenericObject);
        HorizontalLayout extraRow3 = new HorizontalLayout(useTabs);
        extraRow.setSpacing(true);
        extraRow2.setSpacing(true);
        extraRow3.setSpacing(true);

        VerticalLayout extraOptionsSection = new VerticalLayout(extraOptionsTitle, extraRow, extraRow2, extraRow3);
        extraOptionsSection.setPadding(false);
        extraOptionsSection.setSpacing(true);
        extraOptionsSection.getStyle()
                .set("padding", "12px")
                .set("background", "#ffffff")
                .set("border-radius", "10px");

        formSection.add(
                configSection,
                generatedFilesSection,
                extraOptionsSection
        );
    }

    private void configureFieldGrid() {
        fieldGrid.addColumn(FieldDefinition::getName).setHeader("Nombre");
        fieldGrid.addColumn(FieldDefinition::getType).setHeader("Tipo");
        fieldGrid.addColumn(FieldDefinition::getComponentType).setHeader("Componente");
        fieldGrid.addColumn(FieldDefinition::getLabel).setHeader("Placeholder");
        fieldGrid.addColumn(FieldDefinition::isRequired).setHeader("Required");
        fieldGrid.addColumn(FieldDefinition::isShowInGrid).setHeader("Grid");
        fieldGrid.addColumn(FieldDefinition::getTabName).setHeader("Tab");
        fieldGrid.setHeight("260px");
        fieldGrid.setWidthFull();

        fieldGrid.asSingleSelect().addValueChangeListener(event -> {
            selectedField = event.getValue();
            editingExistingField = selectedField != null;
            loadFieldToEditor(selectedField);
        });
    }

    private void configureFieldEditor() {
        fieldName.setPlaceholder("Nombre del campo");
        fieldLabel.setPlaceholder("Placeholder del campo");

        fieldType.setPlaceholder("Tipo Java");
        fieldType.setItems("String", "Integer", "Long", "Double", "BigDecimal", "Boolean", "LocalDate");

        fieldComponent.setPlaceholder("Componente Vaadin");
        fieldComponent.setItems("TextField", "TextArea", "IntegerField", "NumberField", "Checkbox", "DatePicker");

        fieldTab.setPlaceholder("Selecciona tab");
        fieldTab.setWidth("220px");
        fieldTab.setVisible(false);
        fieldTab.setItems(new ArrayList<>());
        fieldTab.addValueChangeListener(e -> syncEditorToSelectedField());

        fieldName.setWidth("260px");
        fieldType.setWidth("180px");
        fieldComponent.setWidth("200px");
        fieldLabel.setWidth("260px");

        fieldTab.setVisible(false);

        if (fieldTab != null) {
            fieldTab.setPlaceholder("Selecciona tab");
            fieldTab.setWidth("220px");
            fieldTab.setVisible(false);
            fieldTab.setItems(new ArrayList<>());
        }
    }

    private void buildFieldSection() {
        fieldSection.removeAll();

        fieldSection.setWidthFull();
        fieldSection.setPadding(false);
        fieldSection.setSpacing(true);

        fieldSection.getStyle()
                .set("box-sizing", "border-box")
                .set("margin-top", "0")
                .set("margin-bottom", "24px")
                .set("padding", "16px")
                .set("background", "#f8f8f8")
                .set("border-radius", "12px")
                .set("border", "1px solid red")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.06)");

        H3 subtitle = new H3("Campos");

        Button newField = new Button("Nuevo campo", e -> addField());
        Button saveField = new Button("Guardar campo", e -> saveSelectedField());
        Button removeField = new Button("Eliminar campo", e -> removeSelectedField());
        Button generate = new Button("Generar código", e -> generateCode());

        HorizontalLayout editorRow1 = new HorizontalLayout(fieldName, fieldLabel, fieldType, fieldComponent, fieldTab);
        HorizontalLayout editorRow2 = new HorizontalLayout(fieldRequired, fieldShowInGrid);

        HorizontalLayout actions = new HorizontalLayout(newField, saveField, removeField, generate);

        editorRow1.setAlignItems(FlexComponent.Alignment.END);
        editorRow2.setAlignItems(FlexComponent.Alignment.CENTER);

        fieldGrid.setWidthFull();
        fieldGrid.getStyle().set("max-width", "100%");
        fieldGrid.getStyle().set("box-sizing", "border-box");

        fieldSection.add(subtitle, editorRow1, editorRow2, actions, fieldGrid);

        editorRow1.getStyle().set("flex-wrap", "wrap");
        editorRow2.getStyle().set("flex-wrap", "wrap");
        actions.getStyle().set("flex-wrap", "wrap");

        editorRow1.setWidthFull();
        editorRow2.setWidthFull();
        actions.setWidthFull();

        editorRow1.setSpacing(true);
        editorRow2.setSpacing(true);
        actions.setSpacing(true);

        if (fields.isEmpty()) {
            addField();
        }

    }

    private void loadFieldToEditor(FieldDefinition field) {
        loadingFieldEditor = true;

        try {
            if (field == null) {
                fieldName.clear();
                fieldLabel.clear();

                fieldType.setValue("String");
                fieldComponent.setValue("TextField");

                fieldRequired.setValue(false);
                fieldShowInGrid.setValue(false);

                if (fieldTab != null) {
                    fieldTab.clear();
                }
                return;
            }

            fieldName.setValue(safe(field.getName()));
            fieldLabel.setValue(safe(field.getLabel()));

            fieldType.setValue(field.getType() == null || field.getType().isBlank()
                    ? "String"
                    : field.getType());

            fieldComponent.setValue(field.getComponentType() == null || field.getComponentType().isBlank()
                    ? "TextField"
                    : field.getComponentType());

            fieldRequired.setValue(field.isRequired());
            fieldShowInGrid.setValue(field.isShowInGrid());

            if (fieldTab != null) {
                String tabValue = safe(field.getTabName());
                if (!tabValue.isBlank() && tabs.stream().anyMatch(t -> t.getName().equals(tabValue))) {
                    fieldTab.setValue(tabValue);
                } else {
                    fieldTab.clear();
                }
            }
        } finally {
            loadingFieldEditor = false;
        }
    }

    private void syncEditorToSelectedField() {
        if (loadingFieldEditor) {
            return;
        }

        if (selectedField == null) {
            return;
        }

        selectedField.setName(fieldName.getValue() == null ? "" : fieldName.getValue().trim());
        selectedField.setType(fieldType.getValue() == null ? "String" : fieldType.getValue().trim());
        selectedField.setComponentType(fieldComponent.getValue() == null ? "TextField" : fieldComponent.getValue());
        selectedField.setLabel(fieldLabel.getValue() == null ? "" : fieldLabel.getValue().trim());
        selectedField.setRequired(fieldRequired.getValue());
        selectedField.setShowInGrid(fieldShowInGrid.getValue());
        selectedField.setTabName(fieldTab != null ? fieldTab.getValue() : null);

        fieldGrid.getDataProvider().refreshAll();
    }

    private void addField() {
        selectedField = null;
        editingExistingField = false;

        loadFieldToEditor(null);

        fieldName.clear();
        fieldLabel.clear();

        fieldType.setValue("String");
        fieldComponent.setValue("TextField");
        fieldRequired.setValue(false);
        fieldShowInGrid.setValue(false);

        if (fieldTab != null) {
            fieldTab.clear();
        }

        fieldGrid.asSingleSelect().clear();
        fieldName.focus();
    }

    private void saveSelectedField() {
        if (fieldName.getValue() == null || fieldName.getValue().isBlank()) {
            Notification.show("El campo debe tener nombre");
            return;
        }

        String name = fieldName.getValue().trim();
        String label = fieldLabel.getValue() == null ? "" : fieldLabel.getValue().trim();
        String type = fieldType.getValue() == null ? "String" : fieldType.getValue();
        String component = fieldComponent.getValue() == null ? "TextField" : fieldComponent.getValue();
        boolean required = fieldRequired.getValue();
        boolean showInGrid = fieldShowInGrid.getValue();
        String tabName = fieldTab != null ? fieldTab.getValue() : null;

        if (editingExistingField && selectedField != null) {
            selectedField.setName(name);
            selectedField.setLabel(label);
            selectedField.setType(type);
            selectedField.setComponentType(component);
            selectedField.setRequired(required);
            selectedField.setShowInGrid(showInGrid);
            selectedField.setTabName(tabName);
        } else {
            FieldDefinition newField = FieldDefinition.builder()
                    .name(name)
                    .label(label)
                    .type(type)
                    .componentType(component)
                    .required(required)
                    .showInGrid(showInGrid)
                    .tabName(tabName)
                    .build();

            fields.add(newField);
            selectedField = newField;
            editingExistingField = true;
        }

        fieldGrid.setItems(fields);
        fieldGrid.getDataProvider().refreshAll();
        fieldGrid.asSingleSelect().clear();

        addField();
    }

    private void removeSelectedField() {
        if (selectedField == null) {
            Notification.show("Selecciona un campo");
            return;
        }

        fields.remove(selectedField);
        selectedField = null;
        editingExistingField = false;

        fieldGrid.setItems(fields);
        fieldGrid.getDataProvider().refreshAll();
        fieldGrid.asSingleSelect().clear();

        addField();
    }


    private void generateCode() {
        if (className.getValue().isBlank() || packageName.getValue().isBlank()) {
            Notification.show("Debes completar package y nombre de clase");
            return;
        }

        if (fields.isEmpty()) {
            Notification.show("Debes agregar al menos un campo");
            return;
        }


        WindowDefinition definition = WindowDefinition.builder()
                .generatorType(type.getValue())
                .packageName(packageName.getValue())
                .className(className.getValue())
                .routeName(routeName.getValue())
                .saveUrlConstant(saveUrl.getValue())
                .listUrlConstant(listUrl.getValue())
                .generateEntity(generateEntity.getValue())
                .generateDataProvider(generateDataProvider.getValue())
                .generateFrameProvider(generateFrameProvider.getValue())
                .generateQueryView(generateQueryView.getValue())
                .generateCreateForm(generateCreateForm.getValue())
                .generatePagination(generatePagination.getValue())
                .includeBranchOffice(includeBranchOffice.getValue())
                .extendsGenericObject(extendsGenericObject.getValue())
                .fields(new ArrayList<>(fields))
                .useTabs(useTabs.getValue())
                .tabs(new ArrayList<>(tabs))
                .build();

        List<GeneratedFile> generatedFiles = generatorService.generate(definition);
        showResults(generatedFiles);
    }

    private void showResults(List<GeneratedFile> files) {
        resultLayout.removeAll();

        if (files.isEmpty()) {
            Notification.show("No se generaron archivos");
            return;
        }

        H3 title = new H3("Resultado");

        Tabs tabs = new Tabs();
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setWidthFull();

        List<Tab> tabList = new ArrayList<>();

        for (GeneratedFile file : files) {
            Tab tab = new Tab(file.getFileName());
            tabList.add(tab);
            tabs.add(tab);
        }

        tabs.addSelectedChangeListener(event -> {
            int index = tabList.indexOf(event.getSelectedTab());
            if (index >= 0) {
                renderFile(content, files.get(index));
            }
        });

        renderFile(content, files.get(0));

        resultLayout.add(title, tabs, content);
    }

    private void renderFile(VerticalLayout content, GeneratedFile file) {
        content.removeAll();

        Pre pre = new Pre(file.getContent());
        pre.getStyle()
                .set("white-space", "pre-wrap")
                .set("font-size", "12px")
                .set("padding", "14px")
//                .set("border", "1px solid #dcdcdc")
                .set("border", "1px solid orange")
                .set("border-radius", "10px")
                .set("background", "#f8f8f8");

        Scroller scroller = new Scroller(pre);
        scroller.setWidthFull();
        scroller.setHeight("500px");

        Button copy = new Button("Copiar", e ->
                getUI().ifPresent(ui ->
                        ui.getPage().executeJs("navigator.clipboard.writeText($0)", file.getContent()))
        );

        content.add(copy, scroller);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void configureTabsSection() {
        tabsSection.setVisible(false);
        tabsSection.setWidthFull();
        tabsSection.setPadding(false);
        tabsSection.setSpacing(true);

        tabsSection.getStyle()
                .set("box-sizing", "border-box")
                .set("margin-top", "20px")
                .set("padding", "16px")
                .set("background", "#f8f8f8")
                .set("border-radius", "12px");

        tabName.setPlaceholder("Nombre del tab");
        tabName.setWidth("220px");

        tabGrid.removeAllColumns();
        tabGrid.addColumn(TabDefinition::getName).setHeader("Tab");
        tabGrid.setWidthFull();
        tabGrid.setHeight("180px");

        Button addTab = new Button("Nuevo Tab", e -> addTab());
        Button removeTab = new Button("Eliminar Tab", e -> removeSelectedTab());

        HorizontalLayout actions = new HorizontalLayout(addTab, removeTab);
        actions.setWidthFull();
        actions.getStyle().set("flex-wrap", "wrap");

        tabsSection.add(
                new H3("Tabs"),
                tabName,
                actions,
                tabGrid
        );

        useTabs.addValueChangeListener(event -> {
            boolean visible = event.getValue();
            tabsSection.setVisible(visible);
            fieldTab.setVisible(visible);

            if (!visible) {
                tabs.clear();
                tabGrid.setItems(tabs);
                refreshFieldTabItems();
                clearFieldTabAssignments();
                fieldTab.clear();
            }
        });
    }


    private void configureTabEditor() {
        tabName.setPlaceholder("Nombre del tab");
        tabGrid.addColumn(TabDefinition::getName).setHeader("Tab");
        tabGrid.setWidthFull();
        tabGrid.setHeight("180px");
    }

    private void addTab() {
        if (tabName.getValue() == null || tabName.getValue().isBlank()) {
            Notification.show("El tab debe tener nombre");
            return;
        }

        String name = tabName.getValue().trim();

        boolean exists = tabs.stream().anyMatch(t -> t.getName().equalsIgnoreCase(name));
        if (exists) {
            Notification.show("Ese tab ya existe");
            return;
        }

        tabs.add(TabDefinition.builder()
                .name(name)
                .build());

        tabGrid.setItems(tabs);
        tabGrid.getDataProvider().refreshAll();
        refreshFieldTabItems();
        tabName.clear();
    }

    private void removeSelectedTab() {
        if (selectedTabDefinition == null) {
            Notification.show("Selecciona un tab");
            return;
        }

        String removedTabName = selectedTabDefinition.getName();

        tabs.remove(selectedTabDefinition);
        selectedTabDefinition = null;

        tabGrid.setItems(tabs);
        tabGrid.getDataProvider().refreshAll();

        for (FieldDefinition field : fields) {
            if (removedTabName.equals(field.getTabName())) {
                field.setTabName(null);
            }
        }

        fieldGrid.getDataProvider().refreshAll();
        refreshFieldTabItems();

        if (selectedField != null && removedTabName.equals(fieldTab.getValue())) {
            fieldTab.clear();
        }
    }

    private void refreshFieldTabItems() {
        fieldTab.setItems(
                tabs.stream()
                        .map(TabDefinition::getName)
                        .toList()
        );
    }

    private void clearFieldTabAssignments() {
        for (FieldDefinition field : fields) {
            field.setTabName(null);
        }

        fieldGrid.getDataProvider().refreshAll();
        fieldTab.clear();
    }


//    final
}