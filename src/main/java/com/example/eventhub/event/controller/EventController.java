package com.example.eventhub.event.controller;

import com.example.eventhub.event.domain.Event;
import com.example.eventhub.event.dto.*;
import com.example.eventhub.event.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    /*
    * 이벤트 생성      | post | events
    * 이벤트 목록 조회  | get  | events
    * 이벤트 단건 조회  | get  | /events/{id}
    * 이벤트 수정      | put  | /events/{id}
    * 이벤트 게시      | post | /events/{id}/publish
    * 이벤트 취소      | post | /events/{id}/cancel
    * */

    //이벤트 생성
    @PostMapping
    public EventResponse create(@RequestBody CreateEventRequest request){
        return eventService.create(request);
    }

    /*
    get 요청은 body를 사용하지 않는다.
    get은 데이터 조회용
    post 일 경우 json(body)를 받아서 사용
    */

    //이벤트 목록 조회
    @GetMapping
    public Page<EventSummaryResponse> getAll(Pageable pageable){
        return eventService.getAll(pageable);
    }

    //이벤트 단건 조회
    @GetMapping("/{id}")
    public EventResponse get(Long eventId){
        return eventService.get(eventId);
    }

    /*
    * pathVariable : url에 들어있는 변수 값을 controller 파라미터로 받는 것
    *
    * put : 멱등
    * put /events/1
    * put /events/1
    * put /events/1
    * => 항상 같은 상태
    *
    * post : 멱등 아님
    * post /events
    * post /events
    * post /events
    * : id=1, id=2, id=3 계속 생성
 ㅜㅂ  *
    * */

    //이벤트 수정
    @PutMapping("/{id}")
    public EventResponse update(
            @PathVariable Long eventId,
            @RequestBody UpdateEventRequest request){
        return eventService.update(eventId, request);
    }

    //이벤트 게시
    @PostMapping("/{id}/publish")
    public EventResponse publish(@PathVariable Long id){
        return eventService.publish(id);
    }

    //이벤트 취소
    @PostMapping("/{id}/cancel")
    public EventResponse cancel(@PathVariable Long id){
        return eventService.cancel(id);
    }

    /*
    * 부분 수정
    * 이미 상태는 도메인 행위로 분리되어 있기 때문에 사용비추
    * publish()
    * cancel()
    * */
    @PatchMapping("/{id}")
    public EventResponse patch(
            @PathVariable Long id,
            @RequestBody PatchEventRequest request
    ){
      return eventService.patch(id, request);
    }

}
