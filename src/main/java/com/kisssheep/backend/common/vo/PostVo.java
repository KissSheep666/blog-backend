package com.kisssheep.backend.common.vo;

import com.kisssheep.backend.common.entity.Post;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PostVo extends Post {
    private Object prev;
    private Object next;
}
