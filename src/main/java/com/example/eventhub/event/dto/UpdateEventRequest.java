package com.example.eventhub.event.dto;

import com.example.eventhub.event.domain.Event;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateEventRequest(

        @NotBlank(message = "제목은 필수입니다.")
        @Size(max=100, message="제목은 100자를 초과할 수 없습니다.")
        String title,

        @NotBlank(message = "설명은 필수입니다.")
        @Size(max=1000, message="설명은 1000자를 초과할 수 없습니다.")
        String description,

        @NotBlank(message="장소는 필수입니다.")
        @Size(max=255, message="장소는 255자를 초과할 수 없습니다.")
        String location,

        @NotNull(message="시작 일시는 필수입니다.")
        LocalDateTime startAt,

        @NotNull(message="종료 일시는 필수입니다.")
        LocalDateTime endAt
) {
        //시간 검증
        public void validateTime() {
                if(startAt != null && endAt != null && startAt.isAfter(endAt)){
                        throw new IllegalArgumentException("종료 일시는 시작 일시보다 늦어야 합니다.");
                }
        }

}
