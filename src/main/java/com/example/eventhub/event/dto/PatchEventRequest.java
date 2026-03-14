package com.example.eventhub.event.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PatchEventRequest(

        @Size(max=100, message = "제목은 100자를 초과할 수 없습니다.")
        String title,

        @Size(max = 1000, message = "설명은 1000자를 초과할 수 없습니다.")
        String description,

        @Size(max = 255, message = "장소는 255자를 초과할 수 없습니다.")
        String location,

        LocalDateTime startAt,

        LocalDateTime endAt

) {

    public void validateTime(){
        if(startAt != null && endAt != null && !endAt.isAfter(startAt)){
            throw new IllegalArgumentException("종료 일시는 시작 일시보다 늦어야 합니다.");
        }
    }

    public boolean hasNoChanges(){
        return title == null
                && description == null
                && location == null
                && startAt == null
                && endAt == null;
    }
}
