package com.example.eventhub.event.service;

import com.example.eventhub.event.domain.Event;
import com.example.eventhub.event.domain.EventStatus;
import com.example.eventhub.event.dto.*;
import com.example.eventhub.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
서비스의 역할
- controller에서 요청을 받음
- 비즈니스 로직 처리
- repository 호출
- dto <-> entity 연결

* @Transactional(readOnly=true) :
* 읽기 전용 모드
*
* 1. Hibernate의 성능 최적화
* JPA의 구현체인 하이버네이트는 데이터를 조회하면 그 상태를 기억해두는 '스냅샷'을 찍음.
* 나중에 데이터가 변경되었는지 비교(dirty checking)하기 위해서.
* - 일반 모드 : 데이터가 변경될 수 있으니 스냅샷을 찍고 관리함 -> 메모리 사용
* - readonly = true : 데이터를 안 바꿀게 라고 약속했으므로 스냅샷을 아예 찍지 않음.
* 결과적으로 메모리 사용량이 줄어들고 변경 감지 과정이 생략되어 성능이 빨라짐.
*
* 2. db수준의 최적화
* -서비스 규모가 커서 db를 쓰기용(master)과 읽기용(slave)으로 분리했을 때,
* Readonly=true가 설정된 요청은 자동으로 읽기 전용 db로 연결되도록 설정할 수 있음
*
* 3. 코드의 의도 명확화(가독성)
* 데이터를 조회만 하고 절대 수정하지 않는다 라는 표시

 create / update / publish / cancel 처럼 데이터를 바꾸는 메서드는
 메서드 위에 다시 @Transactional을 붙여서 쓰기 가능하게 해야함!
* */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    /*@RequiredArgsConstrucor이 final 필드의 생성자를 자동으로 만들어줌.
    * 이걸 안쓴다면
    * public EventService(EventRepository eventRepository){
    *   this.eventRepository = eventRepository;
    * }
    * 이렇게 써야함.
    * */
    private final EventRepository eventRepository;

    /*
    * @Transactional
    * 전부 성공하거나, 아니면 아예 없었던 일로 하거나 를 보장해 줌 (원자성 : Atomicity)
    * */

    /*새 이벤트를 호출하는 메서드*/
    @Transactional
    public EventResponse create(CreateEventRequest request){
        request.validateTime();

        Event event = Event.create(
                request.title(),
                request.description(),
                request.location(),
                request.startAt(),
                request.endAt()
        );

        Event savedEvent = eventRepository.save(event);
        return EventResponse.from(savedEvent);
    }

    /*이벤트 내용을 전체 수정*/
    @Transactional
    public EventResponse update(Long eventId, UpdateEventRequest request){
        request.validateTime();

        //삭제 되지 않은 이벤트만 조회하도록 메서드 사용
        Event event = getActiveEvent(eventId);

        event.update(
                request.title(),
                request.description(),
                request.location(),
                request.startAt(),
                request.endAt()
        );

        return EventResponse.from(event);
    }

    //이벤트 단건 조회
    public EventResponse get(Long eventId){
        Event event = getActiveEvent(eventId);
        return EventResponse.from(event);
    }

    //이벤트 목록 조회
    public Page<EventSummaryResponse> getAll(Pageable pageable){
        /*
        * Pageable pageable : 스프링에서 페이지네이션 정보를 받는 객체
        * 쿼리 파라미터로 받을 수 있음 : ?page=0&size=10&sort=startAt,desc
        * */
        return eventRepository.findByDeletedFalse(pageable)
                .map(EventSummaryResponse::from);
    }

    //상태별 이벤트 목록 조회
    public Page<EventSummaryResponse> getByStatus(EventStatus status, Pageable pageable){
        return eventRepository.findByStatusAndDeletedFalse(status, pageable)
                .map(EventSummaryResponse::from);
    }

    //이벤트를 게시 상태로 변경
    @Transactional
    public EventResponse publish(Long eventId){
        Event event = getActiveEvent(eventId);
        event.publish();
        return EventResponse.from(event);
    }

    //이벤트를 취소 상태로 변경
    @Transactional
    public EventResponse cancel(Long eventId){
        Event event = getActiveEvent(eventId);
        event.cancel();
        return EventResponse.from(event);
    }

    //이벤트 먼저 조회
    public Event getActiveEvent(Long eventId){
        return eventRepository.findByIdAndDeletedFalse(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));
    }

    //부분 수정
    @Transactional
    public EventResponse patch(Long eventId, PatchEventRequest request){
        if(request.hasNoChanges()){
            throw new IllegalArgumentException("수정할 값이 없습니다.");
        }

        request.validateTime();

        Event event = getActiveEvent(eventId);

        event.patch(
                request.title(),
                request.description(),
                request.location(),
                request.startAt(),
                request.endAt()
        );

        return EventResponse.from(event);
    }


}
