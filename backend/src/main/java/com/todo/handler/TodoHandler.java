package com.todo.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;
import com.todo.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TodoHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger logger = LoggerFactory.getLogger(TodoHandler.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final TodoRepository repository = new TodoRepository();

    private static final Map<String, String> CORS_HEADERS = Map.of(
            "Access-Control-Allow-Origin", "*",
            "Access-Control-Allow-Headers", "Content-Type,X-Amz-Date,Authorization,X-Api-Key",
            "Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS",
            "Content-Type", "application/json"
    );

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        logger.info("Received {} {}", event.getHttpMethod(), event.getPath());

        try {
            String method = event.getHttpMethod();
            String path = event.getPath();
            Map<String, String> pathParams = event.getPathParameters();

            // Handle CORS preflight
            if ("OPTIONS".equals(method)) {
                return response(200, "");
            }

            // Route: GET /todos
            if ("GET".equals(method) && path.equals("/todos")) {
                List<Todo> todos = repository.findAll();
                return response(200, mapper.writeValueAsString(todos));
            }

            // Route: GET /todos/{id}
            if ("GET".equals(method) && pathParams != null && pathParams.containsKey("id")) {
                String id = pathParams.get("id");
                Optional<Todo> todo = repository.findById(id);
                if (todo.isEmpty()) return response(404, "{\"error\":\"Todo not found\"}");
                return response(200, mapper.writeValueAsString(todo.get()));
            }

            // Route: POST /todos
            if ("POST".equals(method) && path.equals("/todos")) {
                JsonNode body = mapper.readTree(event.getBody());
                String title = body.get("title").asText();
                Todo todo = repository.save(new Todo(title));
                return response(201, mapper.writeValueAsString(todo));
            }

            // Route: PUT /todos/{id}
            if ("PUT".equals(method) && pathParams != null && pathParams.containsKey("id")) {
                String id = pathParams.get("id");
                JsonNode body = mapper.readTree(event.getBody());
                String title = body.has("title") ? body.get("title").asText() : null;
                Boolean completed = body.has("completed") ? body.get("completed").asBoolean() : null;
                Optional<Todo> updated = repository.update(id, title, completed);
                if (updated.isEmpty()) return response(404, "{\"error\":\"Todo not found\"}");
                return response(200, mapper.writeValueAsString(updated.get()));
            }

            // Route: DELETE /todos/{id}
            if ("DELETE".equals(method) && pathParams != null && pathParams.containsKey("id")) {
                String id = pathParams.get("id");
                boolean deleted = repository.delete(id);
                if (!deleted) return response(404, "{\"error\":\"Todo not found\"}");
                return response(204, "");
            }

            return response(404, "{\"error\":\"Route not found\"}");

        } catch (Exception e) {
            logger.error("Unhandled error", e);
            return response(500, "{\"error\":\"Internal server error\"}");
        }
    }

    private APIGatewayProxyResponseEvent response(int statusCode, String body) {
        return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withHeaders(CORS_HEADERS)
                .withBody(body);
    }
}
