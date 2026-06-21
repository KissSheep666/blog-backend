package com.kisssheep.backend.storage;

import com.kisssheep.backend.common.entity.StorageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 使用工厂类创建储存服务
 */
@Component//创建注解 将这个类放入bean容器中
public class FileStorageFactory {

    @Autowired
    private StorageProperties storageProperties;

    //使用Map 完成实现类和名称之间的映射
    @Autowired
    private Map<String, FileStorageService> storageServiceMap;

    //在调用工厂类的时候根据yaml配置类中的内容 返回不同的数据 根据Map<> 完成不同类的调用
    public FileStorageService getService(){
        String type = storageProperties.getType();
        if(type.equals("local")){
            return storageServiceMap.get("localStorage");
        }
        if (type.equals("oss")){
            return storageServiceMap.get("ossStorage");
        }

        throw new RuntimeException("暂不支持的存储类型：" + type);
    }
}
