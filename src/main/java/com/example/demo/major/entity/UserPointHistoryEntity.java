package com.example.demo.major.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_point_history")
public class UserPointHistoryEntity extends BaseEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private Long createdAt;
}
