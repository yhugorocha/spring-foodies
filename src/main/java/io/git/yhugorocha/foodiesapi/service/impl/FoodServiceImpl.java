package io.git.yhugorocha.foodiesapi.service.impl;

import io.git.yhugorocha.foodiesapi.dto.FoodRequest;
import io.git.yhugorocha.foodiesapi.dto.FoodResponse;
import io.git.yhugorocha.foodiesapi.entity.FoodEntity;
import io.git.yhugorocha.foodiesapi.repository.FoodRepository;
import io.git.yhugorocha.foodiesapi.service.FoodService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class FoodServiceImpl implements FoodService {

    private FoodRepository foodRepository;
    private S3Client s3Client;
    @Value("${aws.bucketName}")
    private String bucketName;

    public FoodServiceImpl(FoodRepository foodRepository, S3Client s3Client) {
        this.foodRepository = foodRepository;
        this.s3Client = s3Client;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if(file == null || file.isEmpty()){
            log.error("No file provided for upload");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No file provided for upload");
        }

        log.info("Uploading file: {}", file.getOriginalFilename());
        var filenameExtension = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        var key = UUID.randomUUID().toString()+"."+filenameExtension;

        try{
            var putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType())
                    .build();

            var response = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

            if(response.sdkHttpResponse().isSuccessful()){
                log.info("File uploaded successfully with key: {}", key);
                return "https://"+bucketName+".s3.amazonaws.com/"+key;
            }else {
                log.error("Failed to upload file: {}", response.sdkHttpResponse().statusText().orElse("Unknown error"));
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading the file");
            }
        } catch (IOException e) {
            log.error("Error uploading file: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading the file");
        }
    }

    @Override
    public boolean deleteFile(String fileName) {
        var deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.deleteObject(deleteObjectRequest);
        return true;
    }

    @Transactional
    @Override
    public FoodResponse addFood(FoodRequest foodRequest, MultipartFile file) {
        var foodEntity = this.convertToEntity(foodRequest, this.uploadFile(file));
        foodRepository.save(foodEntity);
        log.info("Food item saved successfully with Name: {}", foodEntity.getName());
        return this.convertToResponse(foodEntity);
    }

    @Override
    public List<FoodResponse> readFoods() {
        var foodEntities = foodRepository.findAll();

        return foodEntities.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public FoodResponse readFoodById(String id) {
        var foodEntity = foodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Food item not found with id: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Food item not found");
                });
        return this.convertToResponse(foodEntity);
    }

    @Transactional
    @Override
    public void deleteFoodById(String id) {
        var foodEntity = foodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Food item not found with id: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Food item not found");
                });

        var imageUrl = foodEntity.getImageUrl();
        var fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);

        if(this.deleteFile(fileName)){
            foodRepository.delete(foodEntity);
            log.info("Food item deleted successfully with id: {}", id);
        }
    }

    private FoodEntity convertToEntity(FoodRequest foodRequest, String imageUrl) {
        return FoodEntity.builder()
                .name(foodRequest.getName())
                .description(foodRequest.getDescription())
                .price(foodRequest.getPrice())
                .category(foodRequest.getCategory())
                .imageUrl(imageUrl)
                .build();
    }

    private FoodResponse convertToResponse(FoodEntity foodEntity) {
        return FoodResponse.builder()
                .id(foodEntity.getId())
                .name(foodEntity.getName())
                .description(foodEntity.getDescription())
                .price(foodEntity.getPrice())
                .category(foodEntity.getCategory())
                .imageUrl(foodEntity.getImageUrl())
                .build();
    }
}
