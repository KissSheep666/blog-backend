package com.kisssheep.backend.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
//要形成映射关系 要和表名保持一致
@TableName("comments")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Comment implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String postSlug;  // 对应 post_slug 字段
    private String nickname;  // 对应 nickname 字段
    private String email;     // 对应 email 字段
    private String content;   // 对应 content 字段

    private Integer likes;    // 对应 likes 字段
    private String ip;        // 对应 ip 字段 (VARCHAR 45)

    private LocalDateTime createdAt;
}
