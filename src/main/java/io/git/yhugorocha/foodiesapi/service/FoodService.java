package io.git.yhugorocha.foodiesapi.service;

import io.git.yhugorocha.foodiesapi.dto.FoodRequest;
import io.git.yhugorocha.foodiesapi.dto.FoodResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FoodService {
    String uploadFile(MultipartFile file);

    boolean deleteFile(String fileUrl);

    FoodResponse addFood(FoodRequest foodRequest, MultipartFile file);

    List<FoodResponse> readFoods();

    FoodResponse readFoodById(String id);

    void deleteFoodById(String id);
}
