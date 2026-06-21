package com.kisssheep.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.dto.CommentDto;
import com.kisssheep.backend.common.entity.Comment;

/**
 * 评论业务接口
 */
public interface CommentService {

    /**
     * 按文章 slug 分页查询评论，最新在前
     */
    IPage<Comment> listByPostSlug(Page<Comment> page, String postSlug);

    /**
     * 提交评论：校验验证码 → XSS 过滤 → 入库
     * @param postSlug 所属文章标识
     * @param dto      前端提交的数据
     * @param ip       评论者 IP（取自 request.getRemoteAddr()）
     * @return 保存后的评论对象
     */
    Comment add(String postSlug, CommentDto dto, String ip);

    /**
     * 点赞评论（IP 维度去重，同一 IP 24h 内只算一次）
     * @param commentId 评论 ID
     * @param ip        点赞者 IP
     */
    void like(Long commentId, String ip);
}
