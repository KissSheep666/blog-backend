package com.kisssheep.backend.storage;

import cn.hutool.http.HttpStatus;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.VoidResult;
import com.kisssheep.backend.common.entity.StorageProperties;
import com.kisssheep.backend.common.exception.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service("ossStorage")
public class OssStorageServiceImpl implements FileStorageService {

    private final StorageProperties storageProperties;

    public OssStorageServiceImpl(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        //获得文件流
        try (InputStream inputStream = file.getInputStream()){
            //创建ossClient实例
            OSS ossClient = new OSSClientBuilder().build(
              storageProperties.getEndpoint()
              , storageProperties.getAccessKey()
              , storageProperties.getSecretKey()
            );

            //构建文件路径 建议使用日期分文件夹 --- 名称以及路径的构建
            // 例如：2026/05/20/uuid_filename.jpg
            String originalFilename = file.getOriginalFilename();
            //获得文件后缀
            String suffix;
            if (originalFilename != null) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }else {
                suffix = ".jpg";
            }
            String uuid = UUID.randomUUID().toString();
            //获得时间文件路径]
            String dataPath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            //进行拼接
            String filePath = dataPath + "/" + uuid + suffix;

            //完成上传 注意 要获取输入流的
            ossClient.putObject(storageProperties.getBucketName(), filePath, inputStream);

            //获得返回的URL 以便于 通过地址进行访问 同样利用规则完成拼接
            String url = "https://" + storageProperties.getBucketName() + "." + storageProperties.getEndpoint() + "/" + filePath;

            //关闭OSSClient
            ossClient.shutdown();
            return url;

        }catch (IOException e){
            throw new BadRequestException("文件上传失败", HttpStatus.HTTP_INTERNAL_ERROR);
        }
    }

    /**
     * 利用oss删除文件
     * @param fileName
     */
    @Override
    public void deleteFile(String fileName) {
        //构建OssClient实例 通过实例来完成操作
        try{
            OSS ossClient = new OSSClientBuilder().build(
                    storageProperties.getEndpoint(),
                    storageProperties.getAccessKey(),
                    storageProperties.getSecretKey()
            );
            ossClient.deleteObject(storageProperties.getBucketName(), fileName);
            ossClient.shutdown();
        }catch (Exception e){
            throw new BadRequestException("文件删除失败", HttpStatus.HTTP_INTERNAL_ERROR);
        }
    }
}
