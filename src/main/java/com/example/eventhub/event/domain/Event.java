package com.example.eventhub.event.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.hibernate.type.YesNoConverter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/*
 * @EntityListeners(AuditingEntityListener.class) :
 * @CreatedDate , @LastModifiedDate 를 쓰면 등록일시와 수정일시를 자동 관리할 수 있다.
 * auditing이 동작하려면 설정 클래스가 하나 필요함 (jpaAuditingConfig.java)
 *
 * softdelete :
 * hibernate는 엔티티 소프트 삭제를 공식 지원합니다.
 * strategy = ACTIVE 는 db컬럼의 true를 "활성" , false를 "삭제됨" 으로 해석된다.
 * YesNoConverter 를 쓰면 db에는 y/n으로 저장됨
 * */

@Entity
@Table(
        name ="events",
        indexes = {
                @Index(name = "idx_events_status", columnList = "status"),
                @Index(name = "idx_events_start_at", columnList = "start_at")
        }
)
@Getter
@NoArgsConstructor(access =  AccessLevel.PROTECTED) //jpa 규칙 맞추기
@EntityListeners(AuditingEntityListener.class)
@SoftDelete(strategy = SoftDeleteType.ACTIVE, converter = YesNoConverter.class)
@DynamicUpdate //변경된 컬럼만 업데이트됨
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(name ="start_at",nullable=false)
    private LocalDateTime startAt;

    @Column(name = "end_at",nullable=false)
    private LocalDateTime endAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private EventStatus status;

    @CreatedDate
    @Column(name = "created_at",nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at",nullable = false)
    private LocalDateTime updatedAt;

    /*
    * id 값을 제외한 생성자를 만들고 싶기 때문에
    * AllArgsConstructor 대신 직접 생성자 타이핑
    * */

    /*
    * Builder : 객체를 만들 때 생성자를 직접 호출하지 않고 객체를 더 안전하고 읽기 쉽게 생성하는 방법
    * 장점
    * -파라미터 순서 문제 해결
    * -필요한 값만 넣을 수 있음
    * -객체 생성 코드 가독성 증가
    * ex) Event.builder()
    *           .title("study")
    *           .status(EventStatus.DRAFT)
    *           .build();
    * */
    @Builder
    public Event(
            String title,
            String description,
            String location,
            LocalDateTime startAt,
            LocalDateTime endAt,
            EventStatus status
    ){
        validateContent(title, description, location, startAt, endAt);
        validateStatus(status);

        this.title = title;
        this.description = description;
        this.location = location;
        this.startAt = startAt;
        this.endAt = endAt;
        this.status = status;
    }

    public static Event create(
            String title,
            String description,
            String location,
            LocalDateTime startAt,
            LocalDateTime endAt
    ){
        return Event.builder()
                .title(title)
                .description(description)
                .location(location)
                .startAt(startAt)
                .endAt(endAt)
                .status(EventStatus.DRAFT)
                .build();
    }
    /*
    draft(공개 전) --> published(공개) -> canceled(취소)
    생성 = 초안 상태 이므로 draft로 해놓ㅊ
    * */

    /*
    * update 메서드를 쓰는 이유
    * 수정 로직을 한 고셍 모음
    * 검증 로직 추가 가능
    * 유지보수ㄴ쉬움
    * */
    public void update(
            String title,
            String description,
            String location,
            LocalDateTime startAt,
            LocalDateTime endAt
    ){
        validateContent(title,description,location,startAt,endAt);
        this.title = title;
        this.description = description;
        this.location = location;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public void publish(){
        this.status = EventStatus.PUBLISHED;
    }

    public void cancel(){
        this.status = EventStatus.CANCELED;
    }

    //검증로직 :도메인 규칙 보호
    private void validateContent(
            String title,
            String description,
            String location,
            LocalDateTime startAt,
            LocalDateTime endAt
    ){
        //isBlank : 문자열이 비어있거나 공백만 있는지
        if(title == null || title.isBlank()){
            throw new IllegalArgumentException("제목은 필수입니다.");
        }

        if(description == null || description.isBlank()){
            throw new IllegalArgumentException("설명은 필수입니다.");
        }

        if(location == null || location.isBlank()){
            throw new IllegalArgumentException("장소는 필수입니다.");
        }

        if(startAt == null || endAt == null){
            throw new IllegalArgumentException("시작/종료 일시는 필수입니다.");
        }

        if(!endAt.isAfter(startAt)){
            throw new IllegalArgumentException("종료 일시는 시작 일시보다 늦어야 합니다.");
        }

    }

    //상태값 검증 메서드
    private void validateStatus(EventStatus status){
        if(status == null){
            throw new IllegalArgumentException("상태값은 필수입니다.");
        }
    }

    //부분 수정 patch 메서드
    public void patch(
            String title,
            String description,
            String location,
            LocalDateTime startAt,
            LocalDateTime endAt
    ){
        String newTitle = title != null ? title : this.title;
        String newDescription = description != null ? description : this.description;
        String newLocation = location != null ? location : this.location;
        LocalDateTime newStartAt = startAt != null ? startAt : this.startAt;
        LocalDateTime newEndAt = endAt != null ?  endAt : this.endAt;

        validateContent(newTitle, newDescription, newLocation, newStartAt, newEndAt);

        this.title = newTitle;
        this.description = newDescription;
        this.location = newLocation;
        this.startAt = newStartAt;
        this.endAt = newEndAt;

    }

}
