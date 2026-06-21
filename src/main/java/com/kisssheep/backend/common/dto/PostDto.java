package com.kisssheep.backend.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostDto {
    //前端传递来的数据
    private String title;
    private String slug;
    private String content;
    private String[] tags;
}
