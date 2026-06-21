package com.kisssheep.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kisssheep.backend.common.entity.Post;
import com.kisssheep.backend.common.vo.StatsDataVo;
import org.apache.ibatis.annotations.Select;

//由于前面在启动类中已经添加了@mapperScan注解 不需要再加了

public interface PostMapper extends BaseMapper<Post> {
    /**
     * 获得站点统计的全部数据
     * @return
     */
    @Select("SELECT COUNT(*) AS postCount, " +
            "COALESCE(SUM(word_count), 0) AS totalWords, " +
            "COALESCE(SUM(view_count), 0) AS totalViews " +
            "FROM posts")
    StatsDataVo getTotalStats();

}
