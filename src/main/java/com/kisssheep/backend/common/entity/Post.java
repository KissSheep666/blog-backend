package com.kisssheep.backend.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@TableName("posts")//指定映射的实体类
@Data
public class Post implements Serializable {
    //完成主键的映射 并且设置自增
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String title;
    private String content;
    private String summary;

    @JsonIgnore
    private String tags;

    private Integer wordCount;
    private Long viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @JsonProperty("tags")
    public List<String> getTagList() {
        if (tags == null || tags.isBlank()) return List.of();
        return Arrays.asList(tags.split(","));
    }
}
