package com.example.eventhub.event.dto;

import com.example.eventhub.event.domain.Event;
import com.example.eventhub.event.domain.EventStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record EventSummaryResponse(
        Long id,
        String title,
        String location,

        @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime startAt,

        @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime endAt,

        EventStatus status
) {

    public static EventSummaryResponse from(Event event){

        if(event==null){
            return null;
        }

        return new EventSummaryResponse(
                event.getId(),
                event.getTitle(),
                event.getLocation(),
                event.getStartAt(),
                event.getEndAt(),
                event.getStatus()
        );
    }
}
