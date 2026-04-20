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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Window Creator")
public class WindowCreatorView extends VerticalLayout {
    private final ComboBox<GeneratorType> type = new ComboBox<>();

    private final VerticalLayout formSection = new VerticalLayout();
    private final VerticalLayout fieldSection = new VerticalLayout();
    private final VerticalLayout resultLayout = new VerticalLayout();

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

    private final WindowCodeGeneratorService generatorService = new WindowCodeGeneratorService();

    public WindowCreatorView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        configureRoot();
        configureForm();
        configureFieldGrid();
        configureFieldEditor();
        configureSelector();

        add(
                buildHeader(),
                formSection,
                fieldSection,
                resultLayout
        );

        if (fields.isEmpty()) {
            addField();
        }

    }

    private void configureRoot() {
        setDefaultHorizontalComponentAlignment(Alignment.START);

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
    }

    private VerticalLayout buildHeader() {
//        H2 title = new H2("Crear ventana o componente");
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

            if(value == null || value.isBlank()){
                return;
            }

            String formatted = capitalizeFirst(value);

            if(!formatted.equals(value)){
                className.setValue(formatted);
            }
        });
    }

    private String capitalizeFirst(String value){
        if(value == null || value.isBlank()){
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

    private void buildFormSection() {
        formSection.removeAll();

        formSection.setWidthFull();
        formSection.setPadding(true);
        formSection.setSpacing(true);

        formSection.getStyle().set("margin-top", "20px");
        formSection.getStyle().set("margin-bottom", "20px");
        formSection.getStyle().set("padding", "16px");
        formSection.getStyle().set("background", "#f8f8f8");
        formSection.getStyle().set("border-radius", "12px");

        H3 subtitle = new H3("Configuración");

        HorizontalLayout row1 = new HorizontalLayout(packageName, className);
        HorizontalLayout row2 = new HorizontalLayout(routeName, saveUrl, listUrl);

        row1.setWidthFull();
        row2.setWidthFull();

        row1.setSpacing(true);
        row2.setSpacing(true);

        row1.getStyle().set("margin-bottom", "10px");
        row2.getStyle().set("margin-bottom", "16px");

        row1.getStyle().set("flex-wrap", "wrap");
        row2.getStyle().set("flex-wrap", "wrap");

        H3 generatedFilesTitle = new H3("Archivos a generar");
        generatedFilesTitle.getStyle().set("font-size", "16px").set("margin", "0");

        HorizontalLayout fileRow1 = new HorizontalLayout(generateEntity, generateDataProvider, generateFrameProvider, generateQueryView, generateCreateForm, generatePagination);

        fileRow1.setSpacing(true);
        row1.setWidthFull();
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
                subtitle,
                row1,
                row2,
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

        fieldTab.setPlaceholder("Selecciona Tab");

        fieldName.setWidth("260px");
        fieldType.setWidth("180px");
        fieldComponent.setWidth("200px");
        fieldLabel.setWidth("260px");

        fieldName.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldType.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldComponent.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldLabel.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldRequired.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldShowInGrid.addValueChangeListener(e -> syncEditorToSelectedField());
        fieldTab.addValueChangeListener(e -> syncEditorToSelectedField());
    }

    private void buildFieldSection() {
        fieldSection.removeAll();

        H3 subtitle = new H3("Campos");

        Button newField = new Button("Nuevo campo", e -> addField());
       Button removeField = new Button("Eliminar campo", e -> removeSelectedField());
        Button generate = new Button("Generar código", e -> generateCode());

        HorizontalLayout editorRow1 = new HorizontalLayout(fieldName, fieldLabel, fieldType, fieldComponent);
        HorizontalLayout editorRow2 = new HorizontalLayout(fieldRequired, fieldShowInGrid);

        HorizontalLayout actions = new HorizontalLayout(newField, removeField, generate);

        editorRow1.setAlignItems(FlexComponent.Alignment.END);
        editorRow2.setAlignItems(FlexComponent.Alignment.CENTER);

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

    }

    private void loadFieldToEditor(FieldDefinition field){
        if(field == null){
            fieldName.clear();
            fieldType.clear();
            fieldComponent.clear();
            fieldLabel.clear();
            fieldRequired.setValue(false);
            fieldShowInGrid.setValue(false);
            fieldTab.setValue(safe(field.getTabName()));
            return;
        }

        fieldName.setValue(safe(field.getName()));
        fieldType.setValue(safe(field.getType()));
        fieldComponent.setValue(safe(field.getComponentType()));
        fieldLabel.setValue(safe(field.getLabel()));
        fieldRequired.setValue(field.isRequired());
        fieldShowInGrid.setValue(field.isShowInGrid());
    }

    private void syncEditorToSelectedField(){
        if(selectedField == null){
            return;
        }

        selectedField.setName(fieldName.getValue() == null ? "" : fieldName.getValue().trim());
        selectedField.setType(fieldType.getValue() == null ? "String" : fieldType.getValue().trim());
        selectedField.setComponentType(fieldComponent.getValue() == null ? "TextField" : fieldComponent.getValue());
        selectedField.setLabel(fieldLabel.getValue() == null ? "" : fieldLabel.getValue().trim());
        selectedField.setRequired(fieldRequired.getValue());
        selectedField.setShowInGrid(fieldShowInGrid.getValue());
        selectedField.setTabName(fieldTab.getValue());
        fieldGrid.getDataProvider().refreshAll();
    }

    private void addField() {
        FieldDefinition field = FieldDefinition.builder()
                .name("")
                .type("String")
                .componentType("TextField")
                .label("")
                .required(false)
                .showInGrid(false)
                .build();

        fields.add(field);
        fieldGrid.setItems(fields);
        fieldGrid.getDataProvider().refreshAll();

        selectedField = field;
        fieldGrid.asSingleSelect().setValue(field);
        loadFieldToEditor(field);
        fieldName.focus();
    }

    private void saveSelectedField() {
        if (selectedField == null) {
            Notification.show("Selecciona o crea un campo");
            return;
        }

        if (fieldName.getValue().isBlank()) {
            Notification.show("El campo debe tener nombre");
            return;
        }

        syncEditorToSelectedField();
    }

    private void removeSelectedField() {
        if (selectedField == null) {
            Notification.show("Selecciona un campo");
            return;
        }

        fields.remove(selectedField);
        selectedField = null;
        fieldGrid.setItems(fields);
        fieldGrid.getDataProvider().refreshAll();

        fieldName.clear();
        fieldType.clear();
        fieldComponent.clear();
        fieldLabel.clear();
        fieldRequired.setValue(false);
        fieldShowInGrid.setValue(false);
        fieldTab.clear();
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
                .set("border", "1px solid #dcdcdc")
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

    private void configureTabEditor(){
        tabName.setPlaceholder("Nombre del tab");
        tabGrid.addColumn(TabDefinition::getName).setHeader("Tab");
        tabGrid.setWidthFull();
        tabGrid.setHeight("180px");
    }

    private void addTab(){
        if(tabName.getValue() == null || tabName.getValue().isBlank()){
            Notification.show("El tab debe tener nombre");
            return;
        }

        tabs.add(TabDefinition.builder()
                        .name(tabName.getValue().trim())
                        .build());

        tabGrid.setItems(tabs);
        tabGrid.getDataProvider().refreshAll();
        refreshFieldTabItems();
        tabName.clear();
    }

    private void refreshFieldTabItems(){
        fieldTab.setItems(
                tabs.stream()
                        .map(TabDefinition::getName)
                        .toList()
        );
    }


//    final
}