package com.myroutine.user.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.core.userdetails.UserDetails;import org.springframework.web.bind.annotation.*;import com.myroutine.common.security.CurrentUserService;import com.myroutine.user.dto.*;import com.myroutine.user.service.OnboardingService;import jakarta.validation.Valid;import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping("/api/v1/onboarding") @SecurityRequirement(name="basicAuth") public class OnboardingController{
 private final OnboardingService service;private final CurrentUserService current;public OnboardingController(OnboardingService s,CurrentUserService c){service=s;current=c;}
 @GetMapping public OnboardingResponse get(@AuthenticationPrincipal UserDetails p){return service.get(current.require(p).getId());}
 @PutMapping public OnboardingResponse complete(@Valid @RequestBody OnboardingRequest r,@AuthenticationPrincipal UserDetails p){return service.complete(current.require(p),r);}
}
