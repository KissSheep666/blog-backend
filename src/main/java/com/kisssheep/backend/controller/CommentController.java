package com.kisssheep.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.dto.CommentDto;
import com.kisssheep.backend.common.dto.PageResult;
import com.kisssheep.backend.common.entity.Comment;
import com.kisssheep.backend.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器 — 路径分散在 /posts/ 和 /comments/ 下，不设类级别 @RequestMapping
 */
@RestController
public class CommentController {
    /**
     * 评论分区需要完善的功能-1,评论分页查询 2,提交评论(包含验证码的校验) 3,点赞评论 4,获取客户端真实 IP
     */

    @Autowired
    private CommentService commentService;


    /**
     * 分页查询 获得所有的评论
     * @param postSlug
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/posts/{slug}/comments")
   public Result<PageResult<Comment>> list(
           @PathVariable("slug") String postSlug,
           @RequestParam(defaultValue = "1") int page,
           @RequestParam(defaultValue = "20") int size
   ){
        Page<Comment> pageParam = new Page<>(page, size);
        //获得MBP返回的数
        IPage<Comment> iPage = commentService.listByPostSlug(pageParam, postSlug);
        //进行转化from
        return Result.success(PageResult.from(iPage));
   }

    /**
     * 提交评论
     * @return
     */
   @PostMapping("/posts/{slug}/comments")
  public Result<Comment> add(
          @PathVariable("slug") String postSlug,
          @RequestBody @Valid CommentDto dto,//使用Valid注解 开始实体类中的规则验证
          HttpServletRequest request//完整的请求 里面可以获得ip之类的
          ){
       String ip = getClientIp(request);
       //将完整的omment 进行返回
       Comment comment = commentService.add(postSlug, dto, ip);
       return Result.success(comment);
  }

    /**
     * 点赞评论 通过id找到Comment 给评论的likes字段 +1 同时添加ip过滤机制
     * @return
     */
    @PostMapping("/comments/{id}/like")
    //为什么使用id作为路径? 此功能不需要在url展示给用户 所以不用slug进行优化 所以使用id
  public Result<Void> like(
          @PathVariable("id") Long commentId,
          HttpServletRequest request
    ){
        String ip = getClientIp(request);
        commentService.like(commentId, ip);
       return Result.success(null);
  }

    /**
     * 获取客户端真实 IP — 优先取 X-Forwarded-For 头，兼容 Nginx 反代场景
     */
    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();  // 多级代理取第一个
        }
        return request.getRemoteAddr();
    }
}
