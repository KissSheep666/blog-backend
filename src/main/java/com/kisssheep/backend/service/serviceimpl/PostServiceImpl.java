package com.kisssheep.backend.service.serviceimpl;

import cn.hutool.http.HttpStatus;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kisssheep.backend.common.dto.PostDto;
import com.kisssheep.backend.common.entity.Post;
import com.kisssheep.backend.common.exception.BadRequestException;
import com.kisssheep.backend.common.util.SlugUtil;
import com.kisssheep.backend.common.vo.PostVo;
import com.kisssheep.backend.common.vo.StatsDataVo;
import com.kisssheep.backend.mapper.PostMapper;
import com.kisssheep.backend.service.PostService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Array;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {
    @Autowired
    private PostMapper postMapper;

    @Override
    public IPage<Post> list(Page<Post> page, String tag) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (tag != null) {
            //like是进行模糊查询
            wrapper.like(Post::getTags, tag);
        }
        wrapper.select(Post.class, info -> !info.getColumn().equals("content"));
        wrapper.orderByDesc(Post::getCreatedAt);
        //会自动将查询的数据 封装进IPage后 进行返回
        return postMapper.selectPage(page, wrapper);
    }

    /**
     * 获得文章详情
     * @param slug
     * @return
     */
    @Override
    public PostVo getInfo(String slug) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getSlug, slug);
        Post post = postMapper.selectOne(wrapper);
        if (post == null) {
            return null;
        }

        //封装到vo界面进行返回
        PostVo vo = new PostVo();
        //作为Bean的拷贝 完成相同字段的赋值
        BeanUtils.copyProperties(post, vo);

        //同时获取上一条 下一条 (其实我感觉可以优化的,不用这么麻烦,因为说实话点击下一篇之类的人不会很多)
        // prev: 上一条（更早的）
        LambdaQueryWrapper<Post> prevWrapper = new LambdaQueryWrapper<>();
        //wrapper.lt --小于 获得小 而且里的时间最近的那个实体类
        prevWrapper.lt(Post::getCreatedAt, post.getCreatedAt())
                .orderByDesc(Post::getCreatedAt)
                .last("LIMIT 1");
        //获得查询出来的实体类对象
        Post prev = postMapper.selectOne(prevWrapper);
        //将Map写入pre 直接可以获取相应的slug 和 title
        if (prev != null) {
            Map<String, String> prevMap = new HashMap<>();
            prevMap.put("slug", prev.getSlug());
            prevMap.put("title", prev.getTitle());
            vo.setPrev(prevMap);
        }

        // next: 下一条（更晚的）
        LambdaQueryWrapper<Post> nextWrapper = new LambdaQueryWrapper<>();
        nextWrapper.gt(Post::getCreatedAt, post.getCreatedAt())
                .orderByAsc(Post::getCreatedAt)
                .last("LIMIT 1");
        Post next = postMapper.selectOne(nextWrapper);
        if (next != null) {
            Map<String, String> nextMap = new HashMap<>();
            nextMap.put("slug", next.getSlug());
            nextMap.put("title", next.getTitle());
            vo.setNext(nextMap);
        }

        return vo;
    }

    @Override
    public List<String> getAllTags() {
        List<Post> posts = postMapper.selectList(null);
        Set<String> tagSet = new LinkedHashSet<>();
        for (Post post : posts) {
            if (post.getTags() != null) {
                for (String tag : post.getTags().split(",")) {
                    String trimmed = tag.trim();
                    if (!trimmed.isEmpty()) {
                        tagSet.add(trimmed);
                    }
                }
            }
        }
        return new ArrayList<>(tagSet);
    }

    @Override
    public void updateViewCount(String slug) {
        UpdateWrapper<Post> wrapper = new UpdateWrapper<>();
        wrapper.eq("slug", slug);
        wrapper.setSql("view_count = view_count + 1");
        postMapper.update(null, wrapper);
    }

    @Override
    public StatsDataVo getTotalStats() {
        StatsDataVo stats = postMapper.getTotalStats();
        if (stats == null) {
            stats = new StatsDataVo(0, 0L, 0L, 0);
        }
        stats.setTagCount(getAllTags().size());
        return stats;
    }

    @Override
    public Post postPosts(PostDto postDto) {
        String slug = SlugUtil.toSlug(postDto.getTitle());
        //查库校验slug唯一性 要保证路径唯一
//        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (selectPostBySlug(slug)){
            throw new BadRequestException("文章标题已存在", HttpStatus.HTTP_BAD_REQUEST);
        }
        //将传进来的Dto对象 变为 Entity对象
        checkTags(postDto.getTags());
        //对新的对象实现封装
        Post post = new Post();
        //获得summary,获得预览
        String summary = SlugUtil.removeHtmlTag(postDto.getContent());
        //默认使用Long进行存储
        post.setViewCount(0L);
        post.setWordCount(summary.length());
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        //截断 只保留前一百个字符
        post.setSummary(summary.length() > 100 ? summary.substring(0, 100) : summary);
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        //此时如果toString 会使使标签存成带中括号的情况
        String[] tags = postDto.getTags();
        //join可以自动将数组中的数据连起来 且最后不会带多余数据
        String tagStr = String.join(",", tags);
        post.setTags(tagStr);
        post.setSlug(slug);
        //将创建的数据库 并且将实体进行返回 回显给前端 避免二次查询
        return postMapper.insert(post) > 0 ? post : null;
    }

    /**
     * 更新文章
     * @param postDto
     * @return
     */
    @Override
    public Post updatePost(PostDto postDto) {
        //根据传来的全新数据完成post的更新
        Post post = new Post();
        //进行查询
        String slug = postDto.getSlug();

        if (!selectPostBySlug(slug)) {
            //数据库中没有
            throw new BadRequestException("文章不存在", HttpStatus.HTTP_NOT_FOUND);
        }
        checkTags(postDto.getTags());
        //完成数据的全部更新 -- 除了CreatTime外全部完成更新
        post.setSlug(slug);
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        String[] tags = postDto.getTags();
        //join可以自动将数组中的数据连起来 且最后不会带多余数据
        String tagStr = String.join(",", tags);
        post.setTags(tagStr);
        post.setUpdatedAt(LocalDateTime.now());
        post.setSummary(SlugUtil.removeHtmlTag(postDto.getContent()));
        post.setWordCount(post.getSummary().length());

        //获取id
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getSlug, slug);
        Post post1 = postMapper.selectOne(wrapper);
        post.setId(post1.getId());
        return postMapper.updateById(post) > 0 ? post : null;
    }


    /**
     * 根据slug 去判断文章是否存在
     */
    @Override
    public Boolean selectPostBySlug(String slug) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getSlug,slug);
        Post post = postMapper.selectOne(wrapper);
        return post == null ? false : true;
    }



    /**
     * 根据slug 完成slug的删除
     * @param slug
     */
    @Override
    public void deletePost(String slug) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        //第一个括号中 指定 sql 中的变量类型
        wrapper.eq(Post::getSlug, slug);
        //直接传入查询出来的对象
        int i = postMapper.delete(wrapper);
        if (i < 1){
            throw new BadRequestException("文章不存在,删除失败", HttpStatus.HTTP_NOT_FOUND);
        }
    }

    /**
     * 无论是修改 还是 新增文章都需要保证第一个标签是life 或者 tech
     */
    private void checkTags(String[] tags) {
        //对于String的比较 一定注意使用equals进行比较
        if (!tags[0].equals("life") && !tags[0].equals("tech")){
            throw new BadRequestException("文章标签错误", HttpStatus.HTTP_BAD_REQUEST);
        }
    }


}
