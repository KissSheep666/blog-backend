package com.kisssheep.backend.controller;


import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.dto.LoginDto;
import com.kisssheep.backend.common.dto.PostDto;
import com.kisssheep.backend.common.entity.Post;
import com.kisssheep.backend.common.vo.LoginVo;
import com.kisssheep.backend.common.vo.PostVo;
import com.kisssheep.backend.service.AdminService;
import com.kisssheep.backend.service.PostService;
import com.kisssheep.backend.storage.FileStorageFactory;
import com.kisssheep.backend.storage.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin")
public class AdminController {


    //一般使用接口的 如果是有多个实现类的话 可以像下面这样操作
//    @Qualifier("adminServiceImpl") // 这里填入你想调用的实现类的类名（首字母小写）
    @Autowired
    private AdminService adminService;

    //要使用spring依赖注入 只有使用spring注入了才会自动扫描类里的内容 完成对象的完全创建
    @Autowired
    private FileStorageFactory fileStorageFactory;

    //如果有多个实现类的话 使用@Qualifiter进行实现
    @Autowired
    private PostService postService;

    /**
     * 管理员登录
     * @param loginDto
     * @return
     */
    @PostMapping("/login")
    //标注对象来源 请求体
    public Result<LoginVo> login(@RequestBody LoginDto loginDto){
        LoginVo login = adminService.login(loginDto);
        return Result.success(login);
    }



    ///要用Dto接参数 Entity存库的习惯 避免api攻击
    /**
     * 创建文章 --- 创建文章应该使用post
     * @param postDto
     * @return
     */

    @PostMapping("/posts")
    public Result<Post> getPost(
            @RequestBody PostDto postDto
            ){
        //调用postService完成上传
        //返回实体类 避免二次调用 其实传递slug也行 具体看业务需求
        Post post = postService.postPosts(postDto);
        if (post != null){
            return Result.success(post);
        }
        return Result.error("文章上传失败");
    }


    /**
     * 更新-编辑文章
     * 放在admin中 更好的实现权限的分配
     */
    @PutMapping("/posts/{slug}")
    public Result<Post> updatePost(@RequestBody PostDto postDto,
                                   @PathVariable String slug){
        //调用postService完成上传
        postDto.setSlug(slug);
        Post post = postService.updatePost(postDto);
        if (post != null){
            return Result.success(post);
        }
        return Result.error("文章上传失败");
    }

    /**
     * 删除文章 根据slug完成文章的删除
     */
    @DeleteMapping("/posts/{slug}")
    public Result<Void> DeletePost(@PathVariable String slug){
        postService.deletePost(slug);
        return Result.success(null);
    }



    /**
     * 图片的上传
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file){
        //从工厂类中获取上传服务(依据配置类而定)
        FileStorageService service = fileStorageFactory.getService();
        String url = service.uploadFile(file);
        return Result.success(Map.of("url", url));
    }
}
