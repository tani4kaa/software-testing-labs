package edu.mamontova.lab5.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ApiResponse<M extends BaseMetaData, D> {
    private M meta;
    private List<D> data;

    public ApiResponse(M meta, D singleItem) {
        this.meta = meta;
        this.data = singleItem != null
                ? new ArrayList<>(Collections.singletonList(singleItem))
                : new ArrayList<>();
    }

    public ApiResponse(M meta) {
        this.meta = meta;
        this.data = new ArrayList<>();
    }
}