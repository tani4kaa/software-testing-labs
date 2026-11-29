package edu.mamontova.lab6.service;

import edu.mamontova.lab6.model.Item;
import edu.mamontova.lab6.repository.ItemRepository;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.javers.spring.annotation.JaversAuditable;
import org.javers.spring.annotation.JaversAuditableDelete;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    @PostConstruct
    public void init() {
        itemRepository.deleteAll();
        create(new Item("name1", "000001", "description1"));
        create(new Item("name2", "000002", "description2"));
        create(new Item("name3", "000003", "description3"));
    }

    public List<Item> getAll() {
        return itemRepository.findAll();
    }

    public Item getById(String id) {
        return itemRepository.findById(id).orElse(null);
    }

    @JaversAuditable
    public Item create(Item item) {
        item.setId(null);
        return itemRepository.save(item);
    }

    @JaversAuditable
    public Item update(Item item) {
        return itemRepository.findById(item.getId())
                .map(existing -> {
                    existing.setName(item.getName());
                    existing.setCode(item.getCode());
                    existing.setDescription(item.getDescription());
                    return itemRepository.save(existing);
                })
                .orElse(null);
    }

    public void deleteById(String id) {
        itemRepository.findById(id).ifPresent(this::delete);
    }

    @JaversAuditableDelete
    public void delete(Item item) {
        itemRepository.delete(item);
    }
}