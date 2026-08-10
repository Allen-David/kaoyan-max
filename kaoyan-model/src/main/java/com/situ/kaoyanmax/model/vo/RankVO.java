package com.situ.kaoyanmax.model.vo;

import lombok.Data;

@Data
public class RankVO {

    private Long rank;
    private Long userId;
    private String username;
    private String nickname;
    private Integer score;
}
