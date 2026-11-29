package edu.mamontova.lab5.controller;

import edu.mamontova.lab5.model.Item;
import edu.mamontova.lab5.model.dto.response.ApiResponse;
import edu.mamontova.lab5.model.dto.response.BaseMetaData;
import edu.mamontova.lab5.model.dto.response.PaginationMetaData;
import edu.mamontova.lab5.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/items")
@Tag(name = "Items API", description = "CRUD operations wrapped in standardized ApiResponse")
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID", description = "Returns single item wrapped in ApiResponse list or 404 metadata")
    public ResponseEntity<ApiResponse<BaseMetaData, Item>> getItemById(@PathVariable String id) {
        ApiResponse<BaseMetaData, Item> response = itemService.getItemById(id);
        return ResponseEntity.status(response.getMeta().getCode()).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all items with pagination", description = "Returns paginated items wrapped in ApiResponse with PaginationMetaData")
    public ResponseEntity<ApiResponse<PaginationMetaData, Item>> getAllItems(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(name = "page", defaultValue = "0", required = false) Integer page,
            @Parameter(description = "Number of items per page")
            @RequestParam(name = "size", defaultValue = "5", required = false) Integer size
    ) {
        ApiResponse<PaginationMetaData, Item> response = itemService.getAllItemsPage(page, size);
        return ResponseEntity.status(response.getMeta().getCode()).body(response);
    }

    @PostMapping
    @Operation(summary = "Create a new item", description = "Validates and creates item, returning 201 Created in ApiResponse")
    public ResponseEntity<ApiResponse<BaseMetaData, Item>> createItem(@RequestBody Item item) {
        ApiResponse<BaseMetaData, Item> response = itemService.createItem(item);
        return ResponseEntity.status(response.getMeta().getCode()).body(response);
    }

    @PutMapping
    @Operation(summary = "Update an existing item", description = "Updates item by ID, returning 200 OK or 404/400 in ApiResponse")
    public ResponseEntity<ApiResponse<BaseMetaData, Item>> updateItem(@RequestBody Item item) {
        ApiResponse<BaseMetaData, Item> response = itemService.updateItem(item);
        return ResponseEntity.status(response.getMeta().getCode()).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item by ID", description = "Deletes item and returns ApiResponse with 204 or 404 metadata")
    public ResponseEntity<ApiResponse<BaseMetaData, Item>> deleteItem(@PathVariable String id) {
        ApiResponse<BaseMetaData, Item> response = itemService.deleteItemById(id);
        HttpStatus httpStatus = response.getMeta().getCode() == 204
                ? HttpStatus.OK
                : HttpStatus.valueOf(response.getMeta().getCode());
        return ResponseEntity.status(httpStatus).body(response);
    }
}