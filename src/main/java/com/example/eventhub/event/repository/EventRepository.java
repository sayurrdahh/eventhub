package com.example.eventhub.event.repository;

import com.example.eventhub.event.domain.Event;
import com.example.eventhub.event.domain.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
* spring boot + jpa 에서 db 접근을 담당하는 핵심 계층
* controller -> service -> repository -> database
* db조회/저장
* */
public interface EventRepository extends JpaRepository<Event, Long>  { //<관리할 entity, pk타입

    Page<Event> findByDeletedFalse(Pageable pageable);
    //select * from events where deleted = false
    Page<Event> findByStatusAndDeletedFalse(EventStatus status, Pageable pageable);

    Optional<Event> findByIdAndDeletedFalse(Long id);

    //optional은 값이 있을 수도 있고 없을 수도 있는 상황을 가장 안전하게 표현하는 java객체
    //null 사용 방지
    //값 없으면 기본값 : optional.orElse(defaultValue)
    //값 없으면 예외 : optional.orElseThrow(() -> new RuntimeException("not found"))

    /*
    * pageable : 페이징 처리
    * PageRequest.of(0,10) 0페이지 10개씩 조회
    *
    * Page
    * - content : 실제 데이터
    * - totalPages : 총 페이지
    * - totalElements : 총 데이터
    * - size : 페이지 크기
    * page.getContent()
    *
    * event 엔티티에
    * private boolean deleted = false 가 있음.
    * 삭제하면 실제로 삭제되지 않고 deleted = true 가 됨. (soft delete 방식)
    * 그래서 deleted=false 를 넣는 것
    * */
}
