package ru.nelology.diplom.cloud_filestorage.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RenameRequest {
    @NotEmpty
    private String name;
}
