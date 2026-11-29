package edu.mamontova.lab6.controller;


import edu.mamontova.lab6.model.Item;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.metamodel.object.CdoSnapshot;
import org.javers.repository.jql.QueryBuilder;
import org.javers.shadow.Shadow;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
public class AuditController {

    private final Javers javers;

    public AuditController(Javers javers) {
        this.javers = javers;
    }

    @GetMapping("/items")
    public ResponseEntity<String> getItemsChanges() {
        QueryBuilder jqlQuery = QueryBuilder.byClass(Item.class);
        Changes changes = javers.findChanges(jqlQuery.build());
        return ResponseEntity.ok().body(javers.getJsonConverter().toJson(changes));
    }

    @GetMapping("/shadows")
    public ResponseEntity<String> getItemsShadows() {
        QueryBuilder jqlQuery = QueryBuilder.byClass(Item.class);
        List<Shadow<Item>> shadows = javers.findShadows(jqlQuery.build());
        return ResponseEntity.ok().body(javers.getJsonConverter().toJson(shadows));
    }

    @GetMapping("/shadows/{id}")
    public ResponseEntity<String> getItemShadow(@PathVariable String id) {
        QueryBuilder jqlQuery = QueryBuilder.byInstanceId(id, Item.class)
                .withNewObjectChanges();
        List<Shadow<Item>> shadows = javers.findShadows(jqlQuery.build());
        return ResponseEntity.ok().body(javers.getJsonConverter().toJson(shadows));
    }

    @GetMapping("/changes/{id}")
    public ResponseEntity<String> getItemChanges(@PathVariable String id) {
        QueryBuilder jqlQuery = QueryBuilder.byInstanceId(id, Item.class);
        Changes changes = javers.findChanges(jqlQuery.build());
        return ResponseEntity.ok().body(javers.getJsonConverter().toJson(changes));
    }

    @GetMapping("/snapshots/{id}")
    public ResponseEntity<String> getItemSnapshots(@PathVariable String id) {
        QueryBuilder jqlQuery = QueryBuilder.byInstanceId(id, Item.class);
        List<CdoSnapshot> snapshots = javers.findSnapshots(jqlQuery.build());
        return ResponseEntity.ok().body(javers.getJsonConverter().toJson(snapshots));
    }
}