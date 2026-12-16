package com.myroutine.notification.entity;

import java.time.Instant;
import com.myroutine.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(name = "app_notifications")
public class AppNotification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(nullable = false, length = 32) private String type;
    @Column(nullable = false, length = 160) private String title;
    @Column(length = 1000) private String message;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    private Instant readAt;
    private String sourceType;
    private Long sourceId;
    @Column(nullable = false, unique = true, length = 180) private String dedupeKey;
    protected AppNotification() {}
    public AppNotification(User user, String type, String title, String message, String sourceType, Long sourceId, String dedupeKey) {
        this.user=user; this.type=type; this.title=title; this.message=message; this.sourceType=sourceType; this.sourceId=sourceId; this.dedupeKey=dedupeKey;
    }
    public Long getId(){return id;} public User getUser(){return user;} public String getType(){return type;} public String getTitle(){return title;}
    public String getMessage(){return message;} public Instant getCreatedAt(){return createdAt;} public Instant getReadAt(){return readAt;}
    public String getSourceType(){return sourceType;} public Long getSourceId(){return sourceId;} public void markRead(){if(readAt==null)readAt=Instant.now();}
}
