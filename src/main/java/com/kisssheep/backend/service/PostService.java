package com.kisssheep.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.dto.PostDto;
import com.kisssheep.backend.common.entity.Post;
import com.kisssheep.backend.common.vo.PostVo;
import com.kisssheep.backend.common.vo.StatsDataVo;

import java.util.List;

public interface PostService {
    IPage<Post> list(Page<Post> page, String tag);

    PostVo getInfo(String slug);

    List<String> getAllTags();

    void updateViewCount(String slug);

    StatsDataVo getTotalStats();

    Post postPosts(PostDto postDto);

    Post updatePost(PostDto postDto);

    Boolean selectPostBySlug(String slug);

    void deletePost(String slug);
}
