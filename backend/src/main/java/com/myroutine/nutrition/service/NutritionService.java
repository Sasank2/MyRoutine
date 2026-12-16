package com.myroutine.nutrition.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.nutrition.dto.FoodEntryRequest;
import com.myroutine.nutrition.dto.NutritionDayResponse;
import com.myroutine.nutrition.entity.FoodEntry;
import com.myroutine.nutrition.repository.FoodEntryRepository;
import com.myroutine.nutrition.repository.UserFoodRepository;
import com.myroutine.nutrition.repository.FoodFavoriteRepository;
import com.myroutine.nutrition.dto.*;
import com.myroutine.nutrition.entity.FoodFavorite;
import com.myroutine.nutrition.entity.UserFood;
import com.myroutine.nutrition.enums.MealType;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

@Service
@Transactional
public class NutritionService {
    private final FoodEntryRepository entryRepository;
    private final FitnessProfileRepository profileRepository;
    private final UserFoodRepository userFoods;
    private final FoodFavoriteRepository favorites;

    @Autowired public NutritionService(FoodEntryRepository entryRepository, FitnessProfileRepository profileRepository,UserFoodRepository userFoods,FoodFavoriteRepository favorites) {
        this.entryRepository = entryRepository;
        this.profileRepository = profileRepository;
        this.userFoods=userFoods;this.favorites=favorites;
    }
    public NutritionService(FoodEntryRepository entryRepository,FitnessProfileRepository profileRepository){this(entryRepository,profileRepository,null,null);}

    public FoodEntry create(User user, FoodEntryRequest request) {
        FoodEntry entry = new FoodEntry(user);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    public FoodEntry update(Long userId, Long id, FoodEntryRequest request) {
        FoodEntry entry = findOwned(userId, id);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public NutritionDayResponse day(Long userId, LocalDate date) {
        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        ZoneId zone = profile == null ? ZoneId.of("UTC") : ZoneId.of(profile.getTimeZone());
        var start = date.atStartOfDay(zone).toInstant();
        var end = date.plusDays(1).atStartOfDay(zone).toInstant();
        List<FoodEntry> entries = entryRepository
                .findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(userId, start, end);
        BigDecimal calories = sum(entries, FoodEntry::getCalories);
        BigDecimal protein = sum(entries, FoodEntry::getProteinGrams);
        BigDecimal carbs = sum(entries, FoodEntry::getCarbohydratesGrams);
        BigDecimal fat = sum(entries, FoodEntry::getFatGrams);
        BigDecimal fiber = sum(entries, FoodEntry::getFiberGrams);
        Integer calorieTarget = profile == null ? null : profile.getDailyCalorieTarget();
        BigDecimal proteinTarget = profile == null ? null : profile.getDailyProteinTargetGrams();
        return new NutritionDayResponse(date, entries.stream().map(com.myroutine.nutrition.dto.FoodEntryResponse::from).toList(),
                calories, calorieTarget == null ? null : BigDecimal.valueOf(calorieTarget).subtract(calories),
                protein, proteinTarget == null ? null : proteinTarget.subtract(protein), carbs, fat, fiber);
    }

    public void delete(Long userId, Long id) { entryRepository.delete(findOwned(userId, id)); }

    public CopyFoodDayResponse copyDay(Long userId,CopyFoodDayRequest request){if(request.sourceDate().equals(request.targetDate()))throw new IllegalArgumentException("Source and target dates must differ");FitnessProfile profile=profileRepository.findByUserId(userId).orElse(null);ZoneId zone=profile==null?ZoneId.of("UTC"):ZoneId.of(profile.getTimeZone());List<FoodEntry> source=entriesForDay(userId,request.sourceDate(),zone).stream().filter(e->request.mealTypes()==null||request.mealTypes().isEmpty()||request.mealTypes().contains(e.getMealType())).toList();if(source.isEmpty())return new CopyFoodDayResponse(List.of(),day(userId,request.targetDate()));List<FoodEntry> target=entriesForDay(userId,request.targetDate(),zone);List<FoodEntry> created=new java.util.ArrayList<>();for(FoodEntry original:source){var local=original.getConsumedAt().atZone(zone);var targetInstant=request.targetDate().atTime(local.toLocalTime()).atZone(zone).toInstant();boolean exists=target.stream().anyMatch(e->sameCopy(e,original,targetInstant));if(exists)continue;FoodEntry copy=new FoodEntry(original.getUser());copy.setFoodName(original.getFoodName());copy.setQuantity(original.getQuantity());copy.setQuantityUnit(original.getQuantityUnit());copy.setCalories(original.getCalories());copy.setProteinGrams(original.getProteinGrams());copy.setCarbohydratesGrams(original.getCarbohydratesGrams());copy.setFatGrams(original.getFatGrams());copy.setFiberGrams(original.getFiberGrams());copy.setProviderFoodId(original.getProviderFoodId());copy.setFoodSource(original.getFoodSource());copy.setMealType(original.getMealType());copy.setConsumedAt(targetInstant);created.add(entryRepository.save(copy));}if(created.isEmpty())throw new com.myroutine.common.exception.ConflictException("These meals have already been copied to the target date");return new CopyFoodDayResponse(created.stream().map(FoodEntryResponse::from).toList(),day(userId,request.targetDate()));}
    private boolean sameCopy(FoodEntry a,FoodEntry b,java.time.Instant at){return a.getConsumedAt().equals(at)&&a.getMealType()==b.getMealType()&&a.getFoodName().equals(b.getFoodName())&&a.getCalories().compareTo(b.getCalories())==0;}
    private List<FoodEntry> entriesForDay(long id,LocalDate date,ZoneId zone){return entryRepository.findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(id,date.atStartOfDay(zone).toInstant(),date.plusDays(1).atStartOfDay(zone).toInstant());}
    public List<UserFoodResponse> listUserFoods(long uid){return userFoods.findByUserIdOrderByNameAsc(uid).stream().map(UserFoodResponse::from).toList();}
    public UserFoodResponse createUserFood(com.myroutine.user.entity.User user,UserFoodRequest r){UserFood f=new UserFood(user);applyFood(f,r);return UserFoodResponse.from(userFoods.save(f));}
    public UserFoodResponse updateUserFood(long uid,long id,UserFoodRequest r){UserFood f=userFoods.findByIdAndUserId(id,uid).orElseThrow(()->new ResourceNotFoundException("Food not found"));applyFood(f,r);f.touch();return UserFoodResponse.from(f);}
    public void deleteUserFood(long uid,long id){userFoods.delete(userFoods.findByIdAndUserId(id,uid).orElseThrow(()->new ResourceNotFoundException("Food not found")));}
    private void applyFood(UserFood f,UserFoodRequest r){f.setName(r.name().trim());f.setBrand(r.brand());f.setServingLabel(r.servingLabel().trim());f.setServingGrams(r.servingGrams());f.setCalories(r.calories());f.setProteinGrams(r.proteinGrams());f.setCarbohydratesGrams(r.carbohydratesGrams());f.setFatGrams(r.fatGrams());f.setFiberGrams(r.fiberGrams());}
    public List<FoodFavoriteResponse> listFavorites(long uid){return favorites.findByUserIdOrderByCreatedAtDesc(uid).stream().map(FoodFavoriteResponse::from).toList();}
    public FoodFavoriteResponse favorite(com.myroutine.user.entity.User user,String providerId,FoodFavoriteRequest r){var f=favorites.findByUserIdAndProviderFoodId(user.getId(),providerId).orElseGet(()->favorites.save(new FoodFavorite(user,providerId,r.foodName().trim(),r.source())));return FoodFavoriteResponse.from(f);}
    public void unfavorite(long uid,String providerId){favorites.findByUserIdAndProviderFoodId(uid,providerId).ifPresent(favorites::delete);}
    @Transactional(readOnly=true) public List<FoodSearchResponse.Food> recentFoods(long uid,int limit){if(limit<1||limit>100)throw new IllegalArgumentException("limit must be between 1 and 100");java.util.LinkedHashMap<String,FoodSearchResponse.Food> unique=new java.util.LinkedHashMap<>();for(FoodEntry e:entryRepository.findTop100ByUserIdOrderByConsumedAtDesc(uid)){String id=e.getProviderFoodId()==null?"manual-"+e.getFoodName().toLowerCase():e.getProviderFoodId();unique.putIfAbsent(id,new FoodSearchResponse.Food(id,e.getFoodSource()==null?"MANUAL":e.getFoodSource(),e.getFoodName(),null,null,List.of(),new FoodSearchResponse.Nutrients("",e.getCalories(),e.getProteinGrams(),e.getCarbohydratesGrams(),e.getFatGrams(),e.getFiberGrams())));if(unique.size()>=limit)break;}return List.copyOf(unique.values());}

    private FoodEntry findOwned(Long userId, Long id) {
        return entryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Food entry not found"));
    }

    private void apply(FoodEntry e, FoodEntryRequest r) {
        e.setFoodName(r.foodName().trim());
        e.setQuantity(r.quantity());
        e.setQuantityUnit(r.quantityUnit().trim());
        e.setCalories(r.calories());
        e.setProteinGrams(r.proteinGrams());
        e.setCarbohydratesGrams(r.carbohydratesGrams());
        e.setFatGrams(r.fatGrams());
        e.setFiberGrams(r.fiberGrams());
        e.setProviderFoodId(r.providerFoodId());
        e.setFoodSource(r.foodSource() == null ? "MANUAL" : r.foodSource());
        e.setMealType(r.mealType());
        e.setConsumedAt(r.consumedAt().toInstant());
    }

    private BigDecimal sum(List<FoodEntry> entries,
            java.util.function.Function<FoodEntry, BigDecimal> value) {
        return entries.stream().map(value).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
