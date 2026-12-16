package com.myroutine.nutrition.service;

import java.math.BigDecimal;
import java.net.URI;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.fasterxml.jackson.databind.JsonNode;
import com.myroutine.nutrition.dto.FoodSearchResponse;
import com.myroutine.nutrition.dto.FoodSearchResponse.*;

@Service
public class FoodProviderService {
 private final RestClient client; private final String fdcKey;
 public FoodProviderService(@Value("${nutrition.fdc.api-key:}") String fdcKey){this.client=RestClient.builder().build();this.fdcKey=fdcKey;}
 public FoodSearchResponse search(String q,int page,int size){if(fdcKey.isBlank())throw new ProviderUnavailableException();try{
   JsonNode root=client.get().uri("https://api.nal.usda.gov/fdc/v1/foods/search?query={q}&pageNumber={page}&pageSize={size}&api_key={key}",q,page+1,size,fdcKey).retrieve().onStatus(HttpStatusCode::isError,(req,res)->{throw new ProviderUnavailableException();}).body(JsonNode.class);
   List<Food> foods=new ArrayList<>();for(JsonNode n:root.path("foods"))foods.add(usda(n));long total=root.path("totalHits").asLong(foods.size());return new FoodSearchResponse(foods,page,size,total,(int)Math.ceil((double)total/size));
  }catch(ProviderUnavailableException e){throw e;}catch(RestClientException e){throw new ProviderUnavailableException();}}
 public Food detail(String id){if(id.startsWith("off-"))return barcode(id.substring(4));if(fdcKey.isBlank())throw new ProviderUnavailableException();try{JsonNode n=client.get().uri("https://api.nal.usda.gov/fdc/v1/food/{id}?api_key={key}",id,fdcKey).retrieve().body(JsonNode.class);return usda(n);}catch(RestClientException e){throw new ProviderUnavailableException();}}
 public Food barcode(String code){if(!code.matches("\\d{8,14}"))throw new IllegalArgumentException("Barcode must contain 8 to 14 digits");try{
   JsonNode root=client.get().uri(URI.create("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=code,product_name,brands,serving_size,nutriments")).header("User-Agent","MyRoutine/1.0 (nutrition tracking app)").retrieve().body(JsonNode.class);
   if(root==null||root.path("status").asInt()!=1)throw new com.myroutine.common.exception.ResourceNotFoundException("Food not found");JsonNode p=root.path("product"),n=p.path("nutriments");String name=p.path("product_name").asText("Food product");return new Food("off-"+code,"OPEN_FOOD_FACTS",name,empty(p.path("brands").asText(null)),code,List.of(new Serving("100g","100 g",bd(100),"g",bd(100))),new Nutrients("100g",num(n,"energy-kcal_100g"),num(n,"proteins_100g"),num(n,"carbohydrates_100g"),num(n,"fat_100g"),num(n,"fiber_100g")));
  }catch(com.myroutine.common.exception.ResourceNotFoundException|IllegalArgumentException e){throw e;}catch(RestClientException e){throw new ProviderUnavailableException();}}
 private Food usda(JsonNode n){String id=n.path("fdcId").asText();return new Food("fdc-"+id,"USDA",n.path("description").asText("Food"),empty(n.path("brandOwner").asText(null)),null,List.of(new Serving("100g","100 g",bd(100),"g",bd(100))),new Nutrients("100g",nutrient(n,1008),nutrient(n,1003),nutrient(n,1005),nutrient(n,1004),nutrient(n,1079)));}
 private BigDecimal nutrient(JsonNode food,int id){for(JsonNode n:food.path("foodNutrients")){int nid=n.path("nutrientId").asInt(n.path("nutrient").path("id").asInt(-1));if(nid==id){JsonNode val=n.has("value")?n.get("value"):n.get("amount");if(val!=null&&val.isNumber())return val.decimalValue();}}return BigDecimal.ZERO;}
 private BigDecimal num(JsonNode n,String key){JsonNode v=n.get(key);return v!=null&&v.isNumber()?v.decimalValue():BigDecimal.ZERO;}
 private BigDecimal bd(int v){return BigDecimal.valueOf(v);} private String empty(String v){return v==null||v.isBlank()?null:v;}
 public static class ProviderUnavailableException extends RuntimeException{public ProviderUnavailableException(){super("Food provider unavailable. Manual logging remains available.");}}
}
