package com.utilsdev.project.ui.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FieldDefinition {
    private String name;
    private String type;
    private String componentType;
    private String label;
    private boolean required;
    private boolean showInGrid;
    private String tabName;
}
