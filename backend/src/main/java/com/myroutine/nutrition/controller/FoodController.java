package com.myroutine.nutrition.controller;
import org.springframework.web.bind.annotation.*;
import com.myroutine.nutrition.dto.FoodSearchResponse;
import com.myroutine.nutrition.service.FoodProviderService;
import com.myroutine.nutrition.service.NutritionService;
import com.myroutine.nutrition.dto.UserFoodRequest;
import com.myroutine.nutrition.dto.UserFoodResponse;
import com.myroutine.common.security.CurrentUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.validation.Valid;
@RestController @RequestMapping("/api/v1/foods")
public class FoodController {
 private final FoodProviderService foods;
 private final NutritionService nutrition;private final CurrentUserService current;
 public FoodController(FoodProviderService foods,NutritionService nutrition,CurrentUserService current){this.foods=foods;this.nutrition=nutrition;this.current=current;}
 @GetMapping("/search") public FoodSearchResponse search(@RequestParam String q,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){String query=q.trim();if(query.length()<2||query.length()>100)throw new IllegalArgumentException("q must be 2 to 100 characters");if(page<0||size<1||size>100)throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");return foods.search(query,page,size);}
 @GetMapping("/barcode/{barcode}") public FoodSearchResponse.Food barcode(@PathVariable String barcode){return foods.barcode(barcode);}
 @GetMapping("/{providerFoodId}") public FoodSearchResponse.Food detail(@PathVariable String providerFoodId){return foods.detail(providerFoodId);}
 @PostMapping("/manual") public ResponseEntity<UserFoodResponse> create(@Valid @RequestBody UserFoodRequest request,@AuthenticationPrincipal UserDetails p){return ResponseEntity.status(201).body(nutrition.createUserFood(current.require(p),request));}
 @GetMapping("/manual") public java.util.List<UserFoodResponse> manualFoods(@AuthenticationPrincipal UserDetails p){return nutrition.listUserFoods(current.require(p).getId());}
 @PutMapping("/manual/{id}") public UserFoodResponse update(@PathVariable Long id,@Valid @RequestBody UserFoodRequest request,@AuthenticationPrincipal UserDetails p){return nutrition.updateUserFood(current.require(p).getId(),id,request);}
 @DeleteMapping("/manual/{id}") public ResponseEntity<Void> delete(@PathVariable Long id,@AuthenticationPrincipal UserDetails p){nutrition.deleteUserFood(current.require(p).getId(),id);return ResponseEntity.noContent().build();}
 @GetMapping("/recent") public java.util.List<FoodSearchResponse.Food> recent(@RequestParam(defaultValue="20") int limit,@AuthenticationPrincipal UserDetails p){return nutrition.recentFoods(current.require(p).getId(),limit);}
}
