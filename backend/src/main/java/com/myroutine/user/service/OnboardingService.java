package com.myroutine.user.service;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import com.myroutine.user.dto.*;import com.myroutine.user.repository.*;import com.myroutine.user.entity.User;
@Service @Transactional public class OnboardingService{
 private final UserRepository users;private final FitnessProfileRepository profiles;private final FitnessProfileService profileService;
 public OnboardingService(UserRepository u,FitnessProfileRepository p,FitnessProfileService f){users=u;profiles=p;profileService=f;}
 @Transactional(readOnly=true) public OnboardingResponse get(long id){User u=users.findById(id).orElseThrow();var profile=profiles.findByUserId(id).orElse(null);return new OnboardingResponse(u.getOnboardingCompletedAt()!=null,u.getOnboardingCompletedAt(),profile!=null,profile==null?"UTC":profile.getTimeZone());}
 public OnboardingResponse complete(User user,OnboardingRequest r){if(r.firstName()!=null&&!r.firstName().isBlank())user.setFirstName(r.firstName().trim());if(r.lastName()!=null&&!r.lastName().isBlank())user.setLastName(r.lastName().trim());var request=new FitnessProfileRequest(r.dateOfBirth(),r.gender(),r.heightCm(),r.startingWeightKg(),r.targetWeightKg(),r.activityLevel(),r.fitnessGoal(),r.dailyCalorieTarget(),r.dailyProteinTargetGrams(),r.dailyWaterTargetMl(),r.preferredWeightUnit(),r.timeZone());if(profiles.existsByUserId(user.getId()))profileService.update(user.getId(),request);else profileService.create(user.getId(),user,request);user.completeOnboarding();return get(user.getId());}
}
