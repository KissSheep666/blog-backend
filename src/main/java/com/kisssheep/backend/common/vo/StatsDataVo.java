package com.kisssheep.backend.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatsDataVo {
    //文章总数
    private int postCount;
    //总字数
    private long totalWords;
    //总浏览量
    private long totalViews;
    //标签数量
    private int tagCount;
}
