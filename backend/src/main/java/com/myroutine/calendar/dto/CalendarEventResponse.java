package com.myroutine.calendar.dto;
import java.time.Instant;
public record CalendarEventResponse(String id,String type,String title,Instant start,Instant end,boolean allDay,String timeZone,Long sourceId,String status){}
