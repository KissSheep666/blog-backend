package com.kisssheep.backend.storage;

import com.kisssheep.backend.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@Service("localStorage")
public class LocalStorageServiceImpl implements FileStorageService {
    //利用Value注入数据 获得文件储存路径从配置类中
    @Value("${file.upload-path}")
    //一旦使用static 就成了静态变量(类一级) @Value是在容器启动后才创建的 所以会存在冲突
    private String uploadPath;
    @Override
    public String uploadFile(MultipartFile file) {
        //判断文件是否为空
        if (file.isEmpty()){
            throw new BadRequestException("文件为空");
        }
        try {
            //获得文件的原始名
            String originalFilename = file.getOriginalFilename();
            assert originalFilename != null;
            //获得后缀名
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            //生成唯一文件名
            String fileName = UUID.randomUUID().toString() + suffix;

            //File表示的是文件的路径 使用构造器可以
            //构建保存文件的完整路径对象
            File destDir = new File(uploadPath);
            if (!destDir.exists()){
                destDir.mkdirs();
            }

            File timeDir = new File(destDir, LocalDate.now().toString());
            if (!timeDir.exists()){
                timeDir.mkdirs();
            }
            File dest = new File(timeDir, fileName);
            //执行文件的保存
            file.transferTo(dest);
            return timeDir.getAbsolutePath() + "/" +fileName;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        File file = new File(uploadPath, fileName);
        if (file.exists()){
            file.delete();
        }else {
            throw new BadRequestException("文件不存在");
        }

    }
}
