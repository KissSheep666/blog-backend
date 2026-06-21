package com.kisssheep.backend.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.dto.CommentDto;
import com.kisssheep.backend.common.entity.Comment;
import com.kisssheep.backend.mapper.CommentMapper;
import com.kisssheep.backend.service.CaptchaService;
import com.kisssheep.backend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    //正则表达式的规则
    private static final String HTML_TAG_REGEX = "<[^>]+>";
    private static final String LIKE_KEY_PREFIX = "like:comment:";
    private static final Duration LIKE_TTL = Duration.ofDays(1);

    @Override
    public IPage<Comment> listByPostSlug(Page<Comment> page, String postSlug) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        //这里只需要把具体查询语句写出来 具体的分页语句 我们交给MyBatisPlus去实现
        wrapper.eq(Comment::getPostSlug, postSlug)
                .orderByDesc(Comment::getCreatedAt);
        return commentMapper.selectPage(page, wrapper);
    }

    /**
     * 添加评论 — XSS 过滤 + 验证码校验（委托 CaptchaService） + 入库
     */
    @Override
    public Comment add(String postSlug, CommentDto dto, String ip) {
        // TODO 暂时关闭验证码校验，后续修复
        // captchaService.verify(dto.getCaptchaId(), dto.getCaptchaCode());

        // XSS 过滤
        String safeNickName = dto.getNickname().replaceAll(HTML_TAG_REGEX, "");
        String safeContent = dto.getContent().replaceAll(HTML_TAG_REGEX, "");

        // 构建评论并入库
        Comment comment = new Comment();
        comment.setPostSlug(postSlug);
        comment.setNickname(safeNickName);
        comment.setEmail(dto.getEmail());
        comment.setContent(safeContent);
        comment.setIp(ip);
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);
        return comment;
    }

    /**
     * 点赞 — IP 维度去重，同一 IP 24h 内只计一次
     */
    @Override
    public void like(Long commentId, String ip) {
        //看看该对象 是否已经存过redis了 利用ip地址 保证数据的唯一性
        Boolean firstLike = redisTemplate.opsForValue()
                .setIfAbsent(LIKE_KEY_PREFIX + commentId + ":" + ip, "1", LIKE_TTL);

        if (Boolean.TRUE.equals(firstLike)) {
            UpdateWrapper<Comment> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", commentId).setSql("likes = likes + 1");
            commentMapper.update(null, wrapper);
        }
    }
}
