package com.myroutine.notification.dto;
import java.time.Instant;
import com.myroutine.notification.entity.AppNotification;
public record NotificationResponse(Long id,String type,String title,String message,Instant createdAt,Instant readAt,String sourceType,Long sourceId){
 public static NotificationResponse from(AppNotification n){return new NotificationResponse(n.getId(),n.getType(),n.getTitle(),n.getMessage(),n.getCreatedAt(),n.getReadAt(),n.getSourceType(),n.getSourceId());}
}
