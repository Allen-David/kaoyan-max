package com.situ.kaoyanmax.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class SchoolVO {

    private Long id;
    private String name;
    private String logo;
    private String province;
    private String city;
    private Integer level;
    private String type;
    private String intro;
    /** 专业数量 */
    private Integer majorCount;
    /** 专业列表（详情接口返回） */
    private List<MajorVO> majors;

    @Data
    public static class MajorVO {
        private Long id;
        private String name;
        private String code;
        private String direction;
    }
}
