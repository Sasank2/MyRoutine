package com.myroutine.nutrition.controller;
import java.util.List;import org.springframework.http.ResponseEntity;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.core.userdetails.UserDetails;import org.springframework.web.bind.annotation.*;import com.myroutine.common.security.CurrentUserService;import com.myroutine.nutrition.dto.*;import com.myroutine.nutrition.service.NutritionService;import jakarta.validation.Valid;import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping("/api/v1/food-favorites") @SecurityRequirement(name="basicAuth") public class FoodFavoriteController{
 private final NutritionService service;private final CurrentUserService current;public FoodFavoriteController(NutritionService s,CurrentUserService c){service=s;current=c;}
 @GetMapping public List<FoodFavoriteResponse> list(@AuthenticationPrincipal UserDetails p){return service.listFavorites(current.require(p).getId());}
 @PutMapping("/{providerFoodId}") public FoodFavoriteResponse put(@PathVariable String providerFoodId,@Valid @RequestBody FoodFavoriteRequest r,@AuthenticationPrincipal UserDetails p){return service.favorite(current.require(p),providerFoodId,r);}
 @DeleteMapping("/{providerFoodId}") public ResponseEntity<Void> delete(@PathVariable String providerFoodId,@AuthenticationPrincipal UserDetails p){service.unfavorite(current.require(p).getId(),providerFoodId);return ResponseEntity.noContent().build();}
}
