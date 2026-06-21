package com.kisssheep.backend.controller;

import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.vo.StatsDataVo;
import com.kisssheep.backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    @Autowired
    private PostService postService;

    @GetMapping("/stats")
    public Result<StatsDataVo> getTotalStats() {
        return Result.success(postService.getTotalStats());
    }
}
