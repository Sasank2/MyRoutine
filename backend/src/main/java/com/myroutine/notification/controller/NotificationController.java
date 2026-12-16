package com.myroutine.notification.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.myroutine.common.security.CurrentUserService;
import com.myroutine.notification.dto.*;
import com.myroutine.notification.service.NotificationService;
import com.myroutine.notification.service.ReminderEmailService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping("/api/v1") @SecurityRequirement(name="basicAuth")
public class NotificationController {
 private final CurrentUserService current; private final NotificationService service; private final boolean smtp;
 public NotificationController(CurrentUserService c,NotificationService s,ReminderEmailService emailService){current=c;service=s;smtp=emailService.isConfigured();}
 @GetMapping("/notifications") public Page<NotificationResponse> list(@RequestParam(defaultValue="false") boolean unreadOnly,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@AuthenticationPrincipal UserDetails p){return service.list(current.require(p).getId(),unreadOnly,page,size);}
 @GetMapping("/notifications/unread-count") public Count count(@AuthenticationPrincipal UserDetails p){return new Count(service.unreadCount(current.require(p).getId()));}
 @PatchMapping("/notifications/{id}/read") public NotificationResponse read(@PathVariable long id,@AuthenticationPrincipal UserDetails p){return service.markRead(current.require(p).getId(),id);}
 @PostMapping("/notifications/read-all") public ResponseEntity<Void> readAll(@AuthenticationPrincipal UserDetails p){service.readAll(current.require(p).getId());return ResponseEntity.noContent().build();}
 @DeleteMapping("/notifications/{id}") public ResponseEntity<Void> delete(@PathVariable long id,@AuthenticationPrincipal UserDetails p){service.delete(current.require(p).getId(),id);return ResponseEntity.noContent().build();}
 @GetMapping("/notification-preferences") public NotificationPreferencesResponse get(@AuthenticationPrincipal UserDetails p){return service.getPreferences(current.require(p).getId(),smtp);}
 @PutMapping("/notification-preferences") public NotificationPreferencesResponse update(@Valid @RequestBody NotificationPreferencesRequest r,@AuthenticationPrincipal UserDetails p){return service.updatePreferences(current.require(p).getId(),r,smtp);}
 public record Count(long count){}
}
