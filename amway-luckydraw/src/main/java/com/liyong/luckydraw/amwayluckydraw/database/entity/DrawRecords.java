package com.liyong.luckydraw.amwayluckydraw.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 抽獎紀錄 entity，含 idempotency key 與 draw_index 唯一約束。
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 08:13
 **/
@Entity
@Table(name = "draw_records")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DrawRecords {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "prize_id")
    private Long prizeId;

    @Column(name = "draw_index")
    private Long drawIndex;

    @Column(name = "result_type")
    private String resultType;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
