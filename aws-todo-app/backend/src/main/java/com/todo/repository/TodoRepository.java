package com.todo.repository;

import com.todo.model.Todo;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class TodoRepository {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public TodoRepository() {
        this.dynamoDb = DynamoDbClient.create();
        this.tableName = System.getenv("DYNAMODB_TABLE");
    }

    public List<Todo> findAll() {
        ScanResponse response = dynamoDb.scan(ScanRequest.builder()
                .tableName(tableName)
                .build());

        return response.items().stream()
                .map(this::fromItem)
                .collect(Collectors.toList());
    }

    public Optional<Todo> findById(String id) {
        GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());

        if (!response.hasItem()) return Optional.empty();
        return Optional.of(fromItem(response.item()));
    }

    public Todo save(Todo todo) {
        Map<String, AttributeValue> item = toItem(todo);
        dynamoDb.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build());
        return todo;
    }

    public Optional<Todo> update(String id, String title, Boolean completed) {
        return findById(id).map(todo -> {
            if (title != null) todo.setTitle(title);
            if (completed != null) todo.setCompleted(completed);
            todo.setUpdatedAt(Instant.now().toString());
            return save(todo);
        });
    }

    public boolean delete(String id) {
        if (findById(id).isEmpty()) return false;
        dynamoDb.deleteItem(DeleteItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());
        return true;
    }

    private Map<String, AttributeValue> toItem(Todo todo) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("id", AttributeValue.fromS(todo.getId()));
        item.put("title", AttributeValue.fromS(todo.getTitle()));
        item.put("completed", AttributeValue.fromBool(todo.isCompleted()));
        item.put("createdAt", AttributeValue.fromS(todo.getCreatedAt()));
        item.put("updatedAt", AttributeValue.fromS(todo.getUpdatedAt()));
        return item;
    }

    private Todo fromItem(Map<String, AttributeValue> item) {
        Todo todo = new Todo();
        todo.setId(item.get("id").s());
        todo.setTitle(item.get("title").s());
        todo.setCompleted(item.get("completed").bool());
        todo.setCreatedAt(item.get("createdAt").s());
        todo.setUpdatedAt(item.get("updatedAt").s());
        return todo;
    }
}
