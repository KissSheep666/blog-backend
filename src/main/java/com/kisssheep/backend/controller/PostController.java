package com.kisssheep.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.dto.PageResult;
import com.kisssheep.backend.common.entity.Post;
import com.kisssheep.backend.common.vo.PostVo;
import com.kisssheep.backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    /**
     * 分页查询文章
     * @param page
     * @param size
     * @param tag
     * @return
     */
    @GetMapping
    public Result<PageResult<Post>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String tag
    ) {
        //具体的参数 第几页 一页几个
        Page<Post> pageParam = new Page<>(page, size);
        //获得回显而来的数据 将Page放入Service后获得的
        IPage<Post> result = postService.list(pageParam, tag);
        return Result.success(PageResult.from(result));
    }

    // ⚠️ /tags 必须在 /{slug} 之前，否则 /tags 会被 /{slug} 匹配
    @GetMapping("/tags")
    public Result<List<String>> getAllTags() {
        return Result.success(postService.getAllTags());
    }

    @GetMapping("/{slug}")
    public Result<PostVo> getInfo(@PathVariable("slug") String slug) {
        PostVo vo = postService.getInfo(slug);
        if (vo == null) {
            return Result.error("文章不存在");
        }
        return Result.success(vo);
    }

    @PostMapping("/{slug}/view")
    public Result<?> updateViewCount(@PathVariable("slug") String slug) {
        postService.updateViewCount(slug);
        return Result.success(null);
    }
}
