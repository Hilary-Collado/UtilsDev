package com.utilsdev.project.ui.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WindowDefinition {
    private GeneratorType generatorType;
    private String packageName;
    private String className;
    private String routeName;
    private String saveUrlConstant;
    private String listUrlConstant;
    private boolean generateEntity;
    private boolean generateDataProvider;
    private boolean generateFrameProvider;
    private boolean generateQueryView;
    private boolean generateCreateForm;
    private boolean generatePagination;
    private boolean includeBranchOffice;
    private boolean includeDescription;
    private boolean extendsGenericObject;
    private boolean useTabs;

    @Builder.Default
    private List<FieldDefinition> fields = new ArrayList<>();
    @Builder.Default
    private List<TabDefinition> tabs = new ArrayList<>();
}