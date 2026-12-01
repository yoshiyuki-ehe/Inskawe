package com.kelompok7.inskawe.models;

import lombok.Data;

@Data 
public class TagStatistic {
    private Long id;
    private String nameTag;
    private Long totalUsed;
    private Long totalLikes;
}
