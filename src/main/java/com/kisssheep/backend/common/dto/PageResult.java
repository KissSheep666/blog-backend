package com.kisssheep.backend.common.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T>{
    //必须要在上面对T进行指定
    //存放 数据
    private List<T> content;
    private long totalElements; // 总元素数
    private int totalPages;//总页面数
    private int page;//当前页码
    private int size;//每页大小

    //实现数据之间的转换 -- 根据新的标准进行转换 通过page对象 可以直接得到新的数据
    //在分页查询中 只需要传递Page 第几页 一页多少个 MyBatis-Plus会自动执行 并且将数据放在IPage<>中 这里多一层封装 统一通过PageResult进行转换
    public static <T> PageResult<T> from(IPage<T> page) {
        return new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                (int) page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize()
        );
    }
}
