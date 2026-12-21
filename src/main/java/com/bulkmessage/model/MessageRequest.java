package com.bulkmessage.model;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
public class MessageRequest {
    @NotEmpty(message = "Table selections are required")
    private List<TableSelection> tableSelections;

    @NotBlank(message = "Message template is required")
    @Size(min = 1, max = 1000, message = "Message template must be between 1 and 1000 characters")
    private String messageTemplate;
}
