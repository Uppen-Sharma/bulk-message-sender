package com.bulkmessage.model;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class TableSelection {
    @NotBlank(message = "Table name is required")
    private String tableName;

    @NotEmpty(message = "At least one field must be selected")
    private List<String> selectedFields;

    private List<String> joinConditions;
}
