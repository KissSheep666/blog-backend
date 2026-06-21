package com.kisssheep.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kisssheep.backend.common.entity.Comment;

/**
 * Comment 数据访问层，继承 MyBatis-Plus BaseMapper 后自动拥有 CRUD / 分页能力
 */
public interface CommentMapper extends BaseMapper<Comment> {
}
