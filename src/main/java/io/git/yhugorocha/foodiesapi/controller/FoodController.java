package io.git.yhugorocha.foodiesapi.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.git.yhugorocha.foodiesapi.dto.FoodRequest;
import io.git.yhugorocha.foodiesapi.dto.FoodResponse;
import io.git.yhugorocha.foodiesapi.service.FoodService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/foods")
@CrossOrigin("*")
public class FoodController {

    private final FoodService foodService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FoodResponse> addFood(@RequestPart("food") String food,
                                                @RequestPart("file") MultipartFile file) {

        var objectMapper = new ObjectMapper();
        FoodRequest request;
        try{
            request = objectMapper.readValue(food, FoodRequest.class);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid JSON format.");
        }

        return ResponseEntity.ok(foodService.addFood(request, file));
    }

    @GetMapping
    public ResponseEntity<List<FoodResponse>> readFoods() {
        return ResponseEntity.ok(foodService.readFoods());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodResponse> readFoodById(@PathVariable String id) {
        return ResponseEntity.ok(foodService.readFoodById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoodById(@PathVariable String id) {
        foodService.deleteFoodById(id);
        return ResponseEntity.noContent().build();
    }
}
