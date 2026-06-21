package com.kisssheep.backend.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data//使用getter 避免被修改
@AllArgsConstructor
@NoArgsConstructor
//本质也是通过setter进行变量上的填充 使用final时 必须进行复制 初始化 因此和无参构造器产生冲突
//直接从配置文件中获取参数
@ConfigurationProperties(prefix = "storage")
@Component
public class StorageProperties {
    //如果名字不一样 可以使用@Value("${}")来精准配置参数
    private String type;
    private String endpoint;
    private String bucketName;
    private String accessKey;
    private String secretKey;


}
