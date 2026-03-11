package com.example.eventhub.event.dto;

import com.example.eventhub.event.domain.Event;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/*
 dto : api 요청과 응답에 사용하는 객체 (api와 내부 도메인-entity 사이에서 데이터를 전달하는 객체)
 client -> controller -> request dto -> service -> entity -> repository -> db
 db -> entity -> service -> response dto -> controller -> client
 - entity 보호
 - api 구조 분리
 - validation 처리
 - api 응답 커스터마이징

* record : java 16부터 정식 도입된 데이터 전용 객체
getter, constructor, equals, hashcode, toString 을 자동 생성해주는 불변 객체
필드는 자동으로 private final 이 된다. 변경 불가
dto는 데이터 전달 목적이라서 변경할 필요가 없다.

장점
1. 코드량 감소
2. 불변 객체
3. 버그 감소
4. dto에 적합
* */
public record CreateEventRequest(

        @NotBlank(message = "title은 필수입니다.")
        @Size(max=100, message = "title은 100자를 초과할 수 없습니다.")
        String title,

        @Size(max=1000, message= "description은 1000자를 초과할 수 없습니다.")
        String description,

        @Size(max=255,message="location은 255자를 초과할 수 없습니다.")
        String location,

        @FutureOrPresent(message="startAt은 현재 이전이여야 합니다.")
        LocalDateTime startAt,

        @Future(message="endAt은 미래여야 합니다.")
        LocalDateTime endAt
) {
    //시간검증
    public void validateTime(){
        if(startAt != null && endAt != null && startAt.isAfter(endAt)){
            throw new IllegalArgumentException("startAt은 endAt보다 이전이여야 합니다.");
        }
    }

    //dto -> entity변환
    public Event toEntity(){
        return Event.create(
                title,
                description,
                location,
                startAt,
                endAt
        );
    }
}
