package edu.mamontova.lab5.service;

import edu.mamontova.lab5.model.Item;
import edu.mamontova.lab5.model.dto.response.ApiResponse;
import edu.mamontova.lab5.model.dto.response.BaseMetaData;
import edu.mamontova.lab5.model.dto.response.PaginationMetaData;
import edu.mamontova.lab5.repository.ItemRepository;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    @PostConstruct
    public void init() {
        itemRepository.deleteAll();
        itemRepository.saveAll(List.of(
                new Item("Молоко", "MLK-001", 2, 42.50),
                new Item("Хліб", "BRD-002", 1, 24.00),
                new Item("Цукор", "SGR-003", 1, 35.00),
                new Item("Чіпси", "CHP-004", 3, 55.00),
                new Item("Coca-Cola", "CCL-005", 2, 48.00),
                new Item("Хот-дог", "HTD-006", 1, 65.00),
                new Item("Кава", "COF-007", 1, 180.00),
                new Item("Шоколад", "CHC-008", 2, 60.00)
        ));
    }

    public ApiResponse<BaseMetaData, Item> getItemById(String id) {
        Optional<Item> itemOpt = itemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            BaseMetaData meta = BaseMetaData.builder()
                    .code(404)
                    .success(false)
                    .errorMessage("Item with id '" + id + "' not found")
                    .build();
            return new ApiResponse<>(meta);
        }

        BaseMetaData meta = BaseMetaData.builder()
                .code(200)
                .success(true)
                .errorMessage(null)
                .build();
        return new ApiResponse<>(meta, itemOpt.get());
    }

    public ApiResponse<PaginationMetaData, Item> getAllItemsPage(Integer page, Integer size) {
        if (page == null || page < 0 || size == null || size <= 0) {
            PaginationMetaData errorMeta = PaginationMetaData.builder()
                    .code(400)
                    .success(false)
                    .errorMessage("Bad Request: 'page' must be >= 0 and 'size' must be > 0")
                    .page(page != null ? page : 0)
                    .size(size != null ? size : 0)
                    .build();
            return new ApiResponse<>(errorMeta);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<Item> itemsPage = itemRepository.findAll(pageable);

        if (itemsPage.getTotalElements() == 0) {
            PaginationMetaData emptyMeta = PaginationMetaData.builder()
                    .code(204)
                    .success(true)
                    .errorMessage("No content: items list is empty")
                    .page(page)
                    .size(size)
                    .totalElements(0)
                    .totalPages(0)
                    .first(true)
                    .last(true)
                    .build();
            return new ApiResponse<>(emptyMeta);
        }

        if (page >= itemsPage.getTotalPages()) {
            PaginationMetaData outOfBoundsMeta = PaginationMetaData.builder()
                    .code(404)
                    .success(false)
                    .errorMessage("Page " + page + " not found. Total pages available: " + itemsPage.getTotalPages())
                    .page(page)
                    .size(size)
                    .totalElements(itemsPage.getTotalElements())
                    .totalPages(itemsPage.getTotalPages())
                    .first(false)
                    .last(true)
                    .build();
            return new ApiResponse<>(outOfBoundsMeta);
        }

        PaginationMetaData meta = PaginationMetaData.builder()
                .code(200)
                .success(true)
                .errorMessage(null)
                .page(itemsPage.getNumber())
                .size(itemsPage.getNumberOfElements())
                .totalElements(itemsPage.getTotalElements())
                .totalPages(itemsPage.getTotalPages())
                .first(itemsPage.isFirst())
                .last(itemsPage.isLast())
                .build();

        return new ApiResponse<>(meta, itemsPage.getContent());
    }

    public ApiResponse<BaseMetaData, Item> createItem(Item item) {
        if (item == null || item.getName() == null || item.getName().isBlank()
                || item.getCode() == null || item.getCode().isBlank()
                || item.getQuantity() == null || item.getQuantity() < 0
                || item.getPrice() == null || item.getPrice() < 0) {
            BaseMetaData errorMeta = BaseMetaData.builder()
                    .code(400)
                    .success(false)
                    .errorMessage("Bad Request: name, code, valid quantity (>=0) and price (>=0) are required")
                    .build();
            return new ApiResponse<>(errorMeta);
        }

        item.setId(null);
        item.setCreatedAt(LocalDateTime.now());
        Item saved = itemRepository.save(item);

        BaseMetaData meta = BaseMetaData.builder()
                .code(201)
                .success(true)
                .errorMessage(null)
                .build();
        return new ApiResponse<>(meta, saved);
    }

    public ApiResponse<BaseMetaData, Item> updateItem(Item item) {
        if (item == null || item.getId() == null || item.getId().isBlank()) {
            BaseMetaData errorMeta = BaseMetaData.builder()
                    .code(400)
                    .success(false)
                    .errorMessage("Bad Request: item ID is required for update")
                    .build();
            return new ApiResponse<>(errorMeta);
        }

        Optional<Item> existingOpt = itemRepository.findById(item.getId());
        if (existingOpt.isEmpty()) {
            BaseMetaData notFoundMeta = BaseMetaData.builder()
                    .code(404)
                    .success(false)
                    .errorMessage("Cannot update: item with id '" + item.getId() + "' not found")
                    .build();
            return new ApiResponse<>(notFoundMeta);
        }

        if (item.getName() == null || item.getName().isBlank()
                || item.getCode() == null || item.getCode().isBlank()) {
            BaseMetaData badDataMeta = BaseMetaData.builder()
                    .code(400)
                    .success(false)
                    .errorMessage("Bad Request: name and code cannot be empty")
                    .build();
            return new ApiResponse<>(badDataMeta);
        }

        Item existing = existingOpt.get();
        existing.setName(item.getName());
        existing.setCode(item.getCode());
        existing.setQuantity(item.getQuantity() != null ? item.getQuantity() : existing.getQuantity());
        existing.setPrice(item.getPrice() != null ? item.getPrice() : existing.getPrice());
        existing.setUpdatedAt(LocalDateTime.now());

        Item updated = itemRepository.save(existing);

        BaseMetaData meta = BaseMetaData.builder()
                .code(200)
                .success(true)
                .errorMessage(null)
                .build();
        return new ApiResponse<>(meta, updated);
    }

    public ApiResponse<BaseMetaData, Item> deleteItemById(String id) {
        Optional<Item> existingOpt = itemRepository.findById(id);
        if (existingOpt.isEmpty()) {
            BaseMetaData notFoundMeta = BaseMetaData.builder()
                    .code(404)
                    .success(false)
                    .errorMessage("Cannot delete: item with id '" + id + "' not found")
                    .build();
            return new ApiResponse<>(notFoundMeta);
        }

        itemRepository.deleteById(id);

        BaseMetaData meta = BaseMetaData.builder()
                .code(204)
                .success(true)
                .errorMessage(null)
                .build();
        return new ApiResponse<>(meta);
    }
}